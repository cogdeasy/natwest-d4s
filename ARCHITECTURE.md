# Servicing Platform — architecture

## Context

The servicing platform provides the customer, payment and back-office servicing
capabilities for Pennine Bank's retail and commercial customers. It is one of the
domains behind the channel gateway; the core banking ledger, the scheme gateway
and the identity platform are external to it.

```
 mobile app ─┐
 retail web ─┼─► channel gateway ─┬─► customer-service ─► core banking (accounts, KYC)
 corp portal ┘                    ├─► payments-service ─► scheme gateway (FPS, Bacs)
                                  └─► admin-portal (VDI / corporate network only)

 scheduling platform ─► reconciliation-batch ─► settlement extracts
```

## Services

### `platform-common`

Shared library. Holds the error envelope returned by every API, the audit logger
used for regulatory event capture, the field-level cipher used to protect stored
payee references, the platform JWT service and the servlet filter that turns a
forwarded token into a Spring Security context.

### `customer-service`

Owns the customer and account profile projections plus KYC evidence. Accounts are
projections of the core banking record; the platform keeps only the identifiers
and the servicing status. KYC evidence is either uploaded directly by the channel
or retrieved from the identity provider's document endpoint on request.

### `payments-service`

Owns payment instructions, payees, standing orders and statements. Instructions
are idempotent on the channel-supplied idempotency key. Standing orders are
advanced by a scheduled task that submits the due instructions. Corporate bulk
payments arrive as pain.001 files through the bulk import endpoint. Payment
operations reporting and CSV extracts are served under `/api/v1/operations`.

### `admin-portal`

Server-rendered back-office portal for servicing agents, payment operations,
financial crime analysts and platform administrators. Provides operator
administration, case notes and the entitlement report used by access reviews.

### `reconciliation-batch`

Nightly job that compares the platform's settlement positions with the scheme
settlement extract and records breaks for the operations queue.

## Trust boundaries

1. **Channel gateway → services.** The gateway terminates TLS, authenticates the
   caller and forwards the platform JWT. Services treat the forwarded identity as
   the authenticated principal.
2. **Services → core banking / scheme gateway.** Mutual TLS with client
   credentials held in the platform secret store and injected as environment
   variables in production.
3. **Corporate network → admin portal.** The portal is not published externally;
   sign-in is against the operator account table.
4. **Scheduling platform → reconciliation batch.** File-based, over the settlement
   inbound share.

## Data ownership

| Data | Owner | Notes |
| --- | --- | --- |
| Customer & account projection | `customer-service` | Source of truth is core banking |
| KYC evidence | `customer-service` | Stored on the KYC share, metadata in the schema |
| Payment instruction | `payments-service` | Retained for six years |
| Payee | `payments-service` | Sort code / account reference protected at field level |
| Operator account, case note | `admin-portal` | Portal-owned |
| Settlement position, break | `reconciliation-batch` | Written by the nightly job |

## Cross-cutting concerns

- **Error handling.** Services return the shared `ApiError` envelope.
- **Audit.** Business events are written through the `AUDIT` logger, which is
  shipped to the regulatory event store by the platform log pipeline.
- **Configuration.** `dev` / `uat` / `prod` profiles per service; production
  values are injected by the platform.
- **Schema.** Flyway per service; no shared schema between services.
- **Observability.** Actuator endpoints plus Prometheus scrape from the platform
  monitoring stack.

## Known follow-ups

- Migrate the remaining legacy operator credential digests onto the current
  encoder (tracked by the identity migration workstream).
- Replace the field-level cipher in `platform-common` with the platform key
  management service once the KMS client library is approved.
- Move the statement projection out of the payments schema and into the
  reporting store.
