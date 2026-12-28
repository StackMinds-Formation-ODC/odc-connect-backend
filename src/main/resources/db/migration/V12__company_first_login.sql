-- Comptes entreprise créés par l'administration : mot de passe par défaut à changer à la première connexion.
ALTER TABLE users ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE;

-- Le nom de l'entreprise sert d'identifiant de connexion : il doit être unique, sans tenir compte de la casse.
CREATE UNIQUE INDEX uk_recruiters_company_name ON recruiters (lower(company_name));
