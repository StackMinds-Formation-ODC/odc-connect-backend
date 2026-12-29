-- Un compte résilié reste en base mais libère son numéro, son e-mail et, pour une entreprise, son nom.
ALTER TABLE users ADD COLUMN closed_at TIMESTAMP;
ALTER TABLE recruiters ADD COLUMN is_closed BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE users SET closed_at = COALESCE(validated_at, NOW())
    WHERE validation_comment = 'Compte résilié par son titulaire';
UPDATE recruiters SET is_closed = TRUE
    WHERE id IN (SELECT id FROM users WHERE closed_at IS NOT NULL);

-- L'unicité ne vaut qu'entre comptes non résiliés.
ALTER TABLE users DROP CONSTRAINT uk_users_phone;
ALTER TABLE users DROP CONSTRAINT uk_users_email;
CREATE UNIQUE INDEX uk_users_phone ON users (phone) WHERE closed_at IS NULL;
CREATE UNIQUE INDEX uk_users_email ON users (email) WHERE closed_at IS NULL;
DROP INDEX uk_recruiters_company_name;
CREATE UNIQUE INDEX uk_recruiters_company_name ON recruiters (lower(company_name)) WHERE NOT is_closed;
