# Servicing Platform

Retail and commercial customer servicing platform for Pennine Bank. The platform
sits behind the channel gateway and serves the mobile app, the retail web
channel, the corporate portal and the back-office servicing desktop.

Owning team: Servicing Platform (`servicing-platform@penninebank.example`,
Slack `#servicing-platform`). Change approvals go through the Payments &
Servicing CAB.

## Modules

| Module | Port | Purpose |
| --- | --- | --- |
| `platform-common` | – | Shared DTOs, error envelope, audit logging, crypto helpers, JWT filter |
| `customer-service` | 8081 | Customer and account profile servicing, KYC evidence capture |
| `payments-service` | 8082 | Domestic payments, standing orders, payees, statements, bulk file ingest |
| `admin-portal` | 8083 | Back-office servicing portal, operator administration, governance reporting |
| `reconciliation-batch` | – | Nightly scheme settlement reconciliation |

## Building

Requires JDK 17 and Maven 3.6+.

```bash
mvn -q -DskipTests package
mvn test
```

## Running locally

Each service starts with the `dev` profile against an in-memory database, which
is the fastest way to exercise an endpoint:

```bash
mvn -pl customer-service spring-boot:run -Dspring-boot.run.profiles=dev
mvn -pl payments-service spring-boot:run -Dspring-boot.run.profiles=dev
mvn -pl admin-portal    spring-boot:run -Dspring-boot.run.profiles=dev
```

For a full local estate with MySQL:

```bash
mvn -q -DskipTests package
docker compose up --build
```

The portal is then available on <http://localhost:8083/portal> and the OpenAPI
documents on `http://localhost:808{1,2}/swagger-ui.html`.

## Profiles

| Profile | Use |
| --- | --- |
| `dev` | Local development, in-memory database, H2 console enabled |
| `uat` | Shared UAT estate, points at `uat-db.svc.penninebank.internal` |
| `prod` | Production; all connection details and keys are injected by the platform |

## Authentication

The channel gateway authenticates the caller and forwards a platform JWT that
carries the subject and the entitlement roles. Downstream services read the
claims from that token to build the security context — see
`platform-common/src/main/java/com/penninebank/common/security`.

The servicing portal has its own form-based sign-in against the operator account
table, because it is only reachable from the corporate network and the servicing
VDI estate.

## Database migrations

Every service owns its own schema and its own Flyway history under
`src/main/resources/db/migration`. Migrations are applied on start-up; the UAT
and production schemas are pre-created by the database team.

## Runbook

### Payment stuck in `ACCEPTED`

1. Find the instruction: `GET /api/v1/payments/{paymentRef}`.
2. Check the scheme gateway status page for the value date.
3. If the scheme has no record, raise a break in the reconciliation queue and
   contact Payment Operations.

### Bulk payment file rejected

The corporate channel uploads pain.001 files to
`POST /api/v1/payments/bulk-import`. Rejections are almost always a trailer
count mismatch or an unsupported currency; the response carries the parse
failure reason.

### Nightly reconciliation did not run

The scheduling platform delivers `reconciliation-manifest.yml` into the inbound
directory. If the manifest is absent the job logs and exits — check the upstream
delivery job before escalating.

### Operator locked out of the portal

Service desk raises a password reset through
`OperatorAccountService.resetPassword`; the reset upgrades the stored credential
to the current encoder.

## Reporting

The operator entitlement extract used by the quarterly access review is
available from the portal governance page and as CSV from
`/portal/reports/entitlements.csv`. Payment operations reporting lives under
`/api/v1/operations` in `payments-service`.
