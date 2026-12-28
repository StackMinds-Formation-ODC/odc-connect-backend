-- Le score de complétion porte désormais sur toutes les informations du profil (13 champs et 5 listes) :
-- recalcul des comptes existants. La même règle est appliquée par ParticipantModel pour la suite.
UPDATE participants p
SET completion_score = (
        num_nonnulls(
            NULLIF(TRIM(p.first_name), ''), NULLIF(TRIM(p.last_name), ''),
            NULLIF(TRIM(u.phone), ''), NULLIF(TRIM(u.email), ''),
            NULLIF(TRIM(p.photo_url), ''), NULLIF(TRIM(p.job), ''),
            NULLIF(TRIM(p.bio), ''), NULLIF(TRIM(p.city), ''),
            NULLIF(TRIM(p.center_of_interest), ''), NULLIF(TRIM(p.whatsapp_phone), ''),
            NULLIF(TRIM(p.github_url), ''), NULLIF(TRIM(p.linkedin_url), ''),
            NULLIF(TRIM(p.cv_pdf_url), ''))
        + EXISTS (SELECT 1 FROM participant_skills s WHERE s.participant_id = p.id)::int
        + EXISTS (SELECT 1 FROM experience e WHERE e.participant_id = p.id)::int
        + EXISTS (SELECT 1 FROM formation f WHERE f.participant_id = p.id)::int
        + EXISTS (SELECT 1 FROM project j WHERE j.participant_id = p.id)::int
        + EXISTS (SELECT 1 FROM langage_spoke l WHERE l.participant_id = p.id)::int
    ) * 100 / 18
FROM users u
WHERE u.id = p.id;
