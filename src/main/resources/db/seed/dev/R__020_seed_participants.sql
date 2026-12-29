-- Seed de démo (dev et test) : 25 participants fictifs. Dépend de R__010_seed_vivier.sql.
-- Mot de passe commun, réservé au développement : participant123
-- Rejoué à chaque démarrage : ${flyway:timestamp}

WITH demo (phone, email, first_name, last_name, status, created_at, validated_at,
           comment, bio, cv_url, score) AS (VALUES
    ('54765756', 'participant01@example.invalid', 'Awa', 'Ouédraogo', 'APPROVED', TIMESTAMP '2026-09-04 09:00:00', TIMESTAMP '2026-09-04 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant01.pdf', 33),
    ('77176123', 'participant02@example.invalid', 'Issouf', 'Sawadogo', 'APPROVED', TIMESTAMP '2026-09-07 09:00:00', TIMESTAMP '2026-09-07 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant02.pdf', 33),
    ('54177219', 'participant03@example.invalid', 'Mariam', 'Kaboré', 'APPROVED', TIMESTAMP '2026-09-10 09:00:00', TIMESTAMP '2026-09-10 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 27),
    ('77018880', 'participant04@example.invalid', 'Adama', 'Traoré', 'APPROVED', TIMESTAMP '2026-09-13 09:00:00', TIMESTAMP '2026-09-13 09:00:00' + INTERVAL '2 days', NULL::varchar, NULL, 'https://example.invalid/cv/participant04.pdf', 27),
    ('07522422', 'participant05@example.invalid', 'Fatimata', 'Compaoré', 'APPROVED', TIMESTAMP '2026-09-16 09:00:00', TIMESTAMP '2026-09-16 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant05.pdf', 33),
    ('76014828', 'participant06@example.invalid', 'Boukary', 'Zongo', 'APPROVED', TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-19 09:00:00' + INTERVAL '2 days', NULL::varchar, NULL, NULL, 22),
    ('06914215', 'participant07@example.invalid', 'Aïcha', 'Sanou', 'APPROVED', TIMESTAMP '2026-09-22 09:00:00', TIMESTAMP '2026-09-22 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant07.pdf', 33),
    ('76130984', 'participant08@example.invalid', 'Wendkuni', 'Ilboudo', 'APPROVED', TIMESTAMP '2026-09-25 09:00:00', TIMESTAMP '2026-09-25 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 27),
    ('77854676', 'participant09@example.invalid', 'Salif', 'Barro', 'APPROVED', TIMESTAMP '2026-09-28 09:00:00', TIMESTAMP '2026-09-28 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant09.pdf', 33),
    ('76414132', 'participant10@example.invalid', 'Rasmata', 'Nikiéma', 'APPROVED', TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-03 09:00:00' + INTERVAL '2 days', NULL::varchar, NULL, 'https://example.invalid/cv/participant10.pdf', 27),
    ('56478035', 'participant11@example.invalid', 'Hervé', 'Somé', 'APPROVED', TIMESTAMP '2026-10-06 09:00:00', TIMESTAMP '2026-10-06 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant11.pdf', 33),
    ('54618875', 'participant12@example.invalid', 'Clémence', 'Bationo', 'APPROVED', TIMESTAMP '2026-10-09 09:00:00', TIMESTAMP '2026-10-09 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 27),
    ('56701705', 'participant13@example.invalid', 'Ousmane', 'Diallo', 'APPROVED', TIMESTAMP '2026-10-12 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant13.pdf', 33),
    ('54837475', 'participant14@example.invalid', 'Nafissatou', 'Tapsoba', 'APPROVED', TIMESTAMP '2026-10-15 09:00:00', NULL::timestamp, NULL::varchar, NULL, NULL, 22),
    ('65624544', 'participant15@example.invalid', 'Théodore', 'Yaméogo', 'APPROVED', TIMESTAMP '2026-10-18 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 27),
    ('76243266', 'participant16@example.invalid', 'Pélagie', 'Bamogo', 'APPROVED', TIMESTAMP '2026-10-21 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant16.pdf', 33),
    ('76528713', 'participant17@example.invalid', 'Lassina', 'Coulibaly', 'APPROVED', TIMESTAMP '2026-10-24 09:00:00', NULL::timestamp, NULL::varchar, NULL, 'https://example.invalid/cv/participant17.pdf', 27),
    ('07711612', 'participant18@example.invalid', 'Djénéba', 'Konaté', 'APPROVED', TIMESTAMP '2026-10-27 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant18.pdf', 33),
    ('55173426', 'participant19@example.invalid', 'Cédric', 'Kinda', 'APPROVED', TIMESTAMP '2026-11-02 09:00:00', NULL::timestamp, NULL::varchar, NULL, NULL, 22),
    ('65584575', 'participant20@example.invalid', 'Bintou', 'Sankara', 'APPROVED', TIMESTAMP '2026-11-05 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 27),
    ('05072740', 'participant21@example.invalid', 'Moumouni', 'Kiendrébéogo', 'APPROVED', TIMESTAMP '2026-11-08 09:00:00', NULL::timestamp, NULL::varchar, NULL, NULL, 22),
    ('06239873', 'participant22@example.invalid', 'Estelle', 'Dabiré', 'APPROVED', TIMESTAMP '2026-11-11 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 27),
    ('77375619', 'participant23@example.invalid', 'Yacouba', 'Ouattara', 'APPROVED', TIMESTAMP '2026-11-14 09:00:00', NULL::timestamp, NULL::varchar, NULL, 'https://example.invalid/cv/participant23.pdf', 27),
    ('65924417', 'participant24@example.invalid', 'Sandrine', 'Zerbo', 'SUSPENDED', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-17 09:00:00' + INTERVAL '2 days', 'Compte suspendu (donnée de démo)', 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant24.pdf', 33),
    ('06652767', 'participant25@example.invalid', 'Abdoul-Razak', 'Maïga', 'SUSPENDED', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-20 09:00:00' + INTERVAL '2 days', 'Compte suspendu (donnée de démo)', 'Apprenant ODC, profil de démonstration.', NULL, 27)
),
created AS (
    INSERT INTO users (phone, email, password_hash, status, created_at, validated_at,
                       validation_comment)
    SELECT phone, email, '$2a$10$5dVwmTzATKvVh4FK8oY5veeLr5D/jh6jJt7AaIggxmGrsdErcI4Eu', status,
           created_at, validated_at, comment
    FROM demo
    ON CONFLICT DO NOTHING
    RETURNING id, email
)
INSERT INTO participants (id, first_name, last_name, bio, cv_pdf_url, completion_score, vivier_id)
SELECT n.id, d.first_name, d.last_name, d.bio, d.cv_url, d.score, v.id
FROM created n
JOIN demo d ON d.email = n.email
LEFT JOIN vivier v ON v.phone = d.phone;
