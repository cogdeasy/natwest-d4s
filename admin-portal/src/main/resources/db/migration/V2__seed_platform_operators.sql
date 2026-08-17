-- Bootstrap operators for the servicing platform team. Credentials are rotated
-- by the service desk on first sign-in.
INSERT INTO operator_account (username, display_name, password_hash, role, cost_centre, enabled, created_at)
VALUES ('svc.platform', 'Servicing Platform Team', 'd033e22ae348aeb5660fc2140aec35850c4da997', 'PLATFORM_ADMIN', 'CC-4410', TRUE, CURRENT_TIMESTAMP);

INSERT INTO operator_account (username, display_name, password_hash, role, cost_centre, enabled, created_at)
VALUES ('ops.batch', 'Payment Operations', 'ab4d8d2a5f480a137067da17100271cd176607a1', 'OPERATIONS', 'CC-4415', TRUE, CURRENT_TIMESTAMP);
