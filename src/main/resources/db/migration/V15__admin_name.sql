-- Nom de l'administrateur, affiché dans l'administration et modifiable par lui-même.
ALTER TABLE admins
    ADD COLUMN first_name VARCHAR(100),
    ADD COLUMN last_name  VARCHAR(100);
