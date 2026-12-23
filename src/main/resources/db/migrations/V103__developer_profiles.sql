-- Rename V103 to fit your Flyway sequence.
-- A user with a row here is a developer; everyone else is an end user (customer).
-- Needs users.subject to be UNIQUE (it is: constraint uq_users_subject from the users hardening migration).
CREATE TABLE developer_profiles (
    subject           uuid         PRIMARY KEY REFERENCES users (subject) ON DELETE CASCADE,
    organization_name varchar(150) NOT NULL,
    status            varchar(20)  NOT NULL,
    terms_accepted_at timestamptz  NOT NULL,
    created_at        timestamptz  NOT NULL,
    status_changed_at timestamptz
);

CREATE INDEX idx_developer_profiles_status ON developer_profiles (status);

-- Existing app owners keep working: enroll them as APPROVED developers.
-- (owner_id of the first-party console client is the text 'system', which matches no user, so it is skipped.)
INSERT INTO developer_profiles (subject, organization_name, status, terms_accepted_at, created_at)
SELECT u.subject, u.username, 'APPROVED', now(), now()
FROM users u
WHERE u.subject::text IN (SELECT owner_id FROM client_metadata);
