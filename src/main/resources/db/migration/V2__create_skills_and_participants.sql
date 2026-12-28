-- Référentiel des compétences, profils participants (sous-table de users, héritage JOINED)
-- et association participant <-> compétence.
-- Prérequis : la table users doit avoir été créée par une migration antérieure (V1).

CREATE TABLE skills (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id   UUID         NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(100) NOT NULL,
    category    VARCHAR(100),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_skills_public_id UNIQUE (public_id),
    CONSTRAINT uk_skills_name      UNIQUE (name)
);

CREATE TABLE participants (
    id                BIGINT        PRIMARY KEY,
    matricule_odc     VARCHAR(50)   NOT NULL,
    first_name        VARCHAR(100)  NOT NULL,
    last_name         VARCHAR(100)  NOT NULL,
    bio               VARCHAR(2000),
    cv_pdf_url        VARCHAR(500),
    completion_score  INTEGER       NOT NULL DEFAULT 0,
    CONSTRAINT fk_participants_user               FOREIGN KEY (id) REFERENCES users (id),
    CONSTRAINT uk_participants_matricule_odc      UNIQUE (matricule_odc),
    CONSTRAINT ck_participants_completion_score   CHECK (completion_score BETWEEN 0 AND 100)
);

CREATE TABLE participant_skills (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id         UUID         NOT NULL DEFAULT gen_random_uuid(),
    participant_id    BIGINT       NOT NULL,
    skill_id          BIGINT       NOT NULL,
    level             INTEGER      NOT NULL,
    years_experience  INTEGER      NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_participant_skills_public_id         UNIQUE (public_id),
    CONSTRAINT uk_participant_skills_participant_skill UNIQUE (participant_id, skill_id),
    CONSTRAINT fk_participant_skills_participant       FOREIGN KEY (participant_id) REFERENCES participants (id),
    CONSTRAINT fk_participant_skills_skill             FOREIGN KEY (skill_id) REFERENCES skills (id),
    CONSTRAINT ck_participant_skills_level             CHECK (level BETWEEN 1 AND 5),
    CONSTRAINT ck_participant_skills_years_experience  CHECK (years_experience >= 0)
);

-- participant_id est déjà couvert par l'index de uk_participant_skills_participant_skill (colonne de tête).
CREATE INDEX idx_participant_skills_skill_id ON participant_skills (skill_id);
