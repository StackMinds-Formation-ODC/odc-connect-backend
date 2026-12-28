-- Seed de démo (dev et test) : les 7 entreprises partenaires et les 5 entreprises fictives des offres
-- de démonstration (comptes recruteurs validés). Aucune dépendance.
-- E-mail de démo : nom de l'entreprise @gmail.com. Numéros hors vivier.
-- Mot de passe par défaut : password123, à changer à la première connexion.
-- Rejoué à chaque démarrage : ${flyway:timestamp}

CREATE TEMPORARY TABLE demo_companies (phone VARCHAR(20), email VARCHAR(254), company_name VARCHAR(150))
    ON COMMIT DROP;

INSERT INTO demo_companies (phone, email, company_name) VALUES
    ('20000001', 'stackmind@gmail.com', 'stackMind'),
    ('20000002', 'aiobi@gmail.com', 'Aiobi'),
    ('20000003', 'orangedigitalcenter@gmail.com', 'Orange Digital Center'),
    ('20000004', 'dounyaspaces@gmail.com', 'DounyaSpaces'),
    ('20000005', 'switchmaker@gmail.com', 'Switch Maker'),
    ('20000006', 'archiduxsolution@gmail.com', 'Archidux Solution'),
    ('20000007', 'citadelle@gmail.com', 'Citadelle'),
    ('20000008', 'techburkina@gmail.com', 'Tech Burkina'),
    ('20000009', 'creativestudio@gmail.com', 'Creative Studio'),
    ('20000010', 'digitalafrica@gmail.com', 'Digital Africa'),
    ('20000011', 'innovationbf@gmail.com', 'Innovation BF'),
    ('20000012', 'entreprisehorizon@gmail.com', 'Entreprise Horizon');

-- Bases existantes : les anciens contacts contact@….example.invalid passent au nouveau format, une seule fois.
-- Un compte déjà converti n'est plus touché : le mot de passe choisi par l'entreprise est conservé.
UPDATE users u
SET email = d.email,
    password_hash = '$2a$10$EGBYRL1XXZZg4xgkL4i/hOrcWarKr8zeWwUeXI8qnACWl.wssLkUW',
    must_change_password = TRUE
FROM demo_companies d
WHERE u.phone = d.phone
  AND u.email LIKE 'contact@%.example.invalid';

WITH created AS (
    INSERT INTO users (phone, email, password_hash, status, created_at, validated_at, must_change_password)
    SELECT phone, email, '$2a$10$EGBYRL1XXZZg4xgkL4i/hOrcWarKr8zeWwUeXI8qnACWl.wssLkUW', 'APPROVED',
           TIMESTAMP '2026-09-01 09:00:00', TIMESTAMP '2026-09-01 09:00:00', TRUE
    FROM demo_companies
    ON CONFLICT DO NOTHING
    RETURNING id, email
)
INSERT INTO recruiters (id, company_name, is_approved)
SELECT n.id, d.company_name, TRUE
FROM created n
JOIN demo_companies d ON d.email = n.email;
