-- Seed de démo (dev et test) : les 7 entreprises partenaires (comptes recruteurs validés). Aucune dépendance.
-- Contacts fictifs : numéros hors vivier, adresses en example.invalid. Mot de passe commun de dev : partenaire123
-- Rejoué à chaque démarrage : ${flyway:timestamp}

WITH demo (phone, email, company_name) AS (VALUES
    ('20000001', 'contact@stackmind.example.invalid', 'stackMind'),
    ('20000002', 'contact@aiobi.example.invalid', 'Aiobi'),
    ('20000003', 'contact@orange-digital-center.example.invalid', 'Orange Digital Center'),
    ('20000004', 'contact@dounyaspaces.example.invalid', 'DounyaSpaces'),
    ('20000005', 'contact@switch-maker.example.invalid', 'Switch Maker'),
    ('20000006', 'contact@archidux-solution.example.invalid', 'Archidux Solution'),
    ('20000007', 'contact@citadelle.example.invalid', 'Citadelle')
),
created AS (
    INSERT INTO users (phone, email, password_hash, status, created_at, validated_at)
    SELECT phone, email, '$2a$10$kwdHmi9feZrlxYtqF0IMXuGHAvZfNno29S41OTJYY6OO5aHW5xi72', 'APPROVED',
           TIMESTAMP '2026-09-01 09:00:00', TIMESTAMP '2026-09-01 09:00:00'
    FROM demo
    ON CONFLICT DO NOTHING
    RETURNING id, email
)
INSERT INTO recruiters (id, company_name, is_approved)
SELECT n.id, d.company_name, TRUE
FROM created n
JOIN demo d ON d.email = n.email;
