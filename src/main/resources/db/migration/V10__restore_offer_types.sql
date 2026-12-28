-- Rétablit les types d'offre d'origine (V1), renommés par V7.

ALTER TABLE offers DROP CONSTRAINT ck_offers_type;
UPDATE offers SET type = CASE type
    WHEN 'PERMANENT' THEN 'CDI' WHEN 'FIXED_TERM' THEN 'CDD' WHEN 'INTERNSHIP' THEN 'STAGE' ELSE type END;
ALTER TABLE offers ADD CONSTRAINT ck_offers_type
    CHECK (type IN ('CDD', 'CDI', 'STAGE', 'FREELANCE'));
