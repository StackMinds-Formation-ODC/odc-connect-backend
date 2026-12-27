-- Seed de démo (dev et test) : 25 participants fictifs. Dépend de R__010_seed_vivier.sql.
-- Mot de passe commun, réservé au développement : participant123
-- Rejoué à chaque démarrage : ${flyway:timestamp}

WITH demo (telephone, courriel, matricule, prenom, nom, statut, date_creation, date_validation,
           commentaire, biographie, url_cv, score) AS (VALUES
    ('54765756', 'participant01@example.invalid', 'ODC-DEMO-01', 'Awa', 'Ouédraogo', 'APPROVED', TIMESTAMP '2026-09-04 09:00:00', TIMESTAMP '2026-09-04 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant01.pdf', 80),
    ('77176123', 'participant02@example.invalid', 'ODC-DEMO-02', 'Issouf', 'Sawadogo', 'APPROVED', TIMESTAMP '2026-09-07 09:00:00', TIMESTAMP '2026-09-07 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant02.pdf', 80),
    ('54177219', 'participant03@example.invalid', 'ODC-DEMO-03', 'Mariam', 'Kaboré', 'APPROVED', TIMESTAMP '2026-09-10 09:00:00', TIMESTAMP '2026-09-10 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 60),
    ('77018880', 'participant04@example.invalid', 'ODC-DEMO-04', 'Adama', 'Traoré', 'APPROVED', TIMESTAMP '2026-09-13 09:00:00', TIMESTAMP '2026-09-13 09:00:00' + INTERVAL '2 days', NULL::varchar, NULL, 'https://example.invalid/cv/participant04.pdf', 60),
    ('07522422', 'participant05@example.invalid', 'ODC-DEMO-05', 'Fatimata', 'Compaoré', 'APPROVED', TIMESTAMP '2026-09-16 09:00:00', TIMESTAMP '2026-09-16 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant05.pdf', 80),
    ('76014828', 'participant06@example.invalid', 'ODC-DEMO-06', 'Boukary', 'Zongo', 'APPROVED', TIMESTAMP '2026-09-19 09:00:00', TIMESTAMP '2026-09-19 09:00:00' + INTERVAL '2 days', NULL::varchar, NULL, NULL, 40),
    ('06914215', 'participant07@example.invalid', 'ODC-DEMO-07', 'Aïcha', 'Sanou', 'APPROVED', TIMESTAMP '2026-09-22 09:00:00', TIMESTAMP '2026-09-22 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant07.pdf', 80),
    ('76130984', 'participant08@example.invalid', 'ODC-DEMO-08', 'Wendkuni', 'Ilboudo', 'APPROVED', TIMESTAMP '2026-09-25 09:00:00', TIMESTAMP '2026-09-25 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 60),
    ('77854676', 'participant09@example.invalid', 'ODC-DEMO-09', 'Salif', 'Barro', 'APPROVED', TIMESTAMP '2026-09-28 09:00:00', TIMESTAMP '2026-09-28 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant09.pdf', 80),
    ('76414132', 'participant10@example.invalid', 'ODC-DEMO-10', 'Rasmata', 'Nikiéma', 'APPROVED', TIMESTAMP '2026-10-03 09:00:00', TIMESTAMP '2026-10-03 09:00:00' + INTERVAL '2 days', NULL::varchar, NULL, 'https://example.invalid/cv/participant10.pdf', 60),
    ('56478035', 'participant11@example.invalid', 'ODC-DEMO-11', 'Hervé', 'Somé', 'APPROVED', TIMESTAMP '2026-10-06 09:00:00', TIMESTAMP '2026-10-06 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant11.pdf', 80),
    ('54618875', 'participant12@example.invalid', 'ODC-DEMO-12', 'Clémence', 'Bationo', 'APPROVED', TIMESTAMP '2026-10-09 09:00:00', TIMESTAMP '2026-10-09 09:00:00' + INTERVAL '2 days', NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 60),
    ('56701705', 'participant13@example.invalid', 'ODC-DEMO-13', 'Ousmane', 'Diallo', 'PENDING', TIMESTAMP '2026-10-12 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant13.pdf', 80),
    ('54837475', 'participant14@example.invalid', 'ODC-DEMO-14', 'Nafissatou', 'Tapsoba', 'PENDING', TIMESTAMP '2026-10-15 09:00:00', NULL::timestamp, NULL::varchar, NULL, NULL, 40),
    ('65624544', 'participant15@example.invalid', 'ODC-DEMO-15', 'Théodore', 'Yaméogo', 'PENDING', TIMESTAMP '2026-10-18 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 60),
    ('76243266', 'participant16@example.invalid', 'ODC-DEMO-16', 'Pélagie', 'Bamogo', 'PENDING', TIMESTAMP '2026-10-21 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant16.pdf', 80),
    ('76528713', 'participant17@example.invalid', 'ODC-DEMO-17', 'Lassina', 'Coulibaly', 'PENDING', TIMESTAMP '2026-10-24 09:00:00', NULL::timestamp, NULL::varchar, NULL, 'https://example.invalid/cv/participant17.pdf', 60),
    ('07711612', 'participant18@example.invalid', 'ODC-DEMO-18', 'Djénéba', 'Konaté', 'PENDING', TIMESTAMP '2026-10-27 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant18.pdf', 80),
    ('55173426', 'participant19@example.invalid', 'ODC-DEMO-19', 'Cédric', 'Kinda', 'PENDING', TIMESTAMP '2026-11-02 09:00:00', NULL::timestamp, NULL::varchar, NULL, NULL, 40),
    ('65584575', 'participant20@example.invalid', 'ODC-DEMO-20', 'Bintou', 'Sankara', 'PENDING', TIMESTAMP '2026-11-05 09:00:00', NULL::timestamp, NULL::varchar, 'Apprenant ODC, profil de démonstration.', NULL, 60),
    ('05072740', 'participant21@example.invalid', 'ODC-DEMO-21', 'Moumouni', 'Kiendrébéogo', 'REJECTED', TIMESTAMP '2026-11-08 09:00:00', TIMESTAMP '2026-11-08 09:00:00' + INTERVAL '2 days', 'Dossier incomplet', NULL, NULL, 40),
    ('06239873', 'participant22@example.invalid', 'ODC-DEMO-22', 'Estelle', 'Dabiré', 'REJECTED', TIMESTAMP '2026-11-11 09:00:00', TIMESTAMP '2026-11-11 09:00:00' + INTERVAL '2 days', 'Dossier incomplet', 'Apprenant ODC, profil de démonstration.', NULL, 60),
    ('77375619', 'participant23@example.invalid', 'ODC-DEMO-23', 'Yacouba', 'Ouattara', 'REJECTED', TIMESTAMP '2026-11-14 09:00:00', TIMESTAMP '2026-11-14 09:00:00' + INTERVAL '2 days', 'Dossier incomplet', NULL, 'https://example.invalid/cv/participant23.pdf', 60),
    ('65924417', 'participant24@example.invalid', 'ODC-DEMO-24', 'Sandrine', 'Zerbo', 'SUSPENDED', TIMESTAMP '2026-11-17 09:00:00', TIMESTAMP '2026-11-17 09:00:00' + INTERVAL '2 days', 'Compte suspendu (donnée de démo)', 'Apprenant ODC, profil de démonstration.', 'https://example.invalid/cv/participant24.pdf', 80),
    ('06652767', 'participant25@example.invalid', 'ODC-DEMO-25', 'Abdoul-Razak', 'Maïga', 'SUSPENDED', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-20 09:00:00' + INTERVAL '2 days', 'Compte suspendu (donnée de démo)', 'Apprenant ODC, profil de démonstration.', NULL, 60)
),
nouveaux AS (
    INSERT INTO users (telephone, courriel, mot_de_passe_hache, statut, date_creation, date_validation,
                       commentaire_validation)
    SELECT telephone, courriel, '$2a$10$5dVwmTzATKvVh4FK8oY5veeLr5D/jh6jJt7AaIggxmGrsdErcI4Eu', statut,
           date_creation, date_validation, commentaire
    FROM demo
    ON CONFLICT DO NOTHING
    RETURNING id, courriel
)
INSERT INTO participants (id, matricule_odc, prenom, nom, biographie, url_cv_pdf, score_completion, id_vivier)
SELECT n.id, d.matricule, d.prenom, d.nom, d.biographie, d.url_cv, d.score, v.id
FROM nouveaux n
JOIN demo d ON d.courriel = n.courriel
LEFT JOIN vivier v ON v.telephone = d.telephone;
