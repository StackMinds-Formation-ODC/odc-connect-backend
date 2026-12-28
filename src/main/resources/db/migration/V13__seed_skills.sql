-- Référentiel des compétences proposées aux entreprises dans le formulaire d'offre.
-- Une compétence déjà saisie sans catégorie reçoit la sienne ; aucune n'est créée en double.
WITH catalogue (name, category) AS (
    VALUES
        ('HTML/CSS', 'Développement'),
        ('JavaScript', 'Développement'),
        ('TypeScript', 'Développement'),
        ('Angular', 'Développement'),
        ('React', 'Développement'),
        ('Java', 'Développement'),
        ('Spring Boot', 'Développement'),
        ('PHP', 'Développement'),
        ('Python', 'Développement'),
        ('Node.js', 'Développement'),
        ('Flutter', 'Développement'),
        ('SQL', 'Développement'),
        ('Git', 'Développement'),
        ('Analyse de données', 'Data et IA'),
        ('Power BI', 'Data et IA'),
        ('Excel', 'Data et IA'),
        ('Machine learning', 'Data et IA'),
        ('Réseaux', 'Réseaux, cloud et sécurité'),
        ('Linux', 'Réseaux, cloud et sécurité'),
        ('Cybersécurité', 'Réseaux, cloud et sécurité'),
        ('Cloud', 'Réseaux, cloud et sécurité'),
        ('Docker', 'Réseaux, cloud et sécurité'),
        ('UI/UX design', 'Design et multimédia'),
        ('Figma', 'Design et multimédia'),
        ('Infographie', 'Design et multimédia'),
        ('Montage vidéo', 'Design et multimédia'),
        ('Marketing digital', 'Marketing et communication'),
        ('Community management', 'Marketing et communication'),
        ('Rédaction web', 'Marketing et communication'),
        ('Gestion de projet', 'Gestion et savoir-être'),
        ('Méthodes agiles', 'Gestion et savoir-être'),
        ('Communication', 'Gestion et savoir-être'),
        ('Travail en équipe', 'Gestion et savoir-être'),
        ('Anglais', 'Gestion et savoir-être')
), categorised AS (
    UPDATE skills s
    SET category = c.category
    FROM catalogue c
    WHERE lower(s.name) = lower(c.name) AND s.category IS NULL
)
INSERT INTO skills (name, category)
SELECT c.name, c.category
FROM catalogue c
WHERE NOT EXISTS (SELECT 1 FROM skills s WHERE lower(s.name) = lower(c.name));
