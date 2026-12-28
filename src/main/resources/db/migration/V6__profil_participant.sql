-- Profil complet du participant. Tous les nouveaux attributs sont facultatifs.
ALTER TABLE participants
    ADD COLUMN url_photo          VARCHAR(500),
    ADD COLUMN metier             VARCHAR(150),
    ADD COLUMN centres_interet    VARCHAR(500),
    ADD COLUMN ville              VARCHAR(100),
    ADD COLUMN telephone_whatsapp VARCHAR(20),
    ADD COLUMN url_github         VARCHAR(255),
    ADD COLUMN url_linkedin       VARCHAR(255);

CREATE TABLE experience (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_participant BIGINT       NOT NULL,
    type           VARCHAR(20)  NOT NULL,
    titre          VARCHAR(150) NOT NULL,
    organisme      VARCHAR(150),
    lieu           VARCHAR(150),
    date_debut     DATE         NOT NULL,
    date_fin       DATE,
    description    VARCHAR(2000),
    CONSTRAINT ck_experience_type CHECK (type IN ('JOB', 'INTERNSHIP', 'CERTIFICATION', 'EVENT', 'COMMITMENT')),
    CONSTRAINT fk_experience_participants FOREIGN KEY (id_participant) REFERENCES participants (id) ON DELETE CASCADE
);

CREATE TABLE formation (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_participant BIGINT       NOT NULL,
    diplome        VARCHAR(150) NOT NULL,
    etablissement  VARCHAR(150) NOT NULL,
    annee_debut    INTEGER      NOT NULL,
    annee_fin      INTEGER,
    description    VARCHAR(2000),
    CONSTRAINT fk_formation_participants FOREIGN KEY (id_participant) REFERENCES participants (id) ON DELETE CASCADE
);

CREATE TABLE project (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_participant BIGINT       NOT NULL,
    nom            VARCHAR(150) NOT NULL,
    technologies   VARCHAR(255),
    description    VARCHAR(2000),
    url            VARCHAR(500),
    CONSTRAINT fk_project_participants FOREIGN KEY (id_participant) REFERENCES participants (id) ON DELETE CASCADE
);

CREATE TABLE langage_spoke (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_participant BIGINT      NOT NULL,
    nom            VARCHAR(50) NOT NULL,
    niveau         VARCHAR(20) NOT NULL,
    CONSTRAINT ck_langage_spoke_niveau CHECK (niveau IN ('NATIVE', 'FLUENT', 'INTERMEDIATE', 'BEGINNER')),
    CONSTRAINT fk_langage_spoke_participants FOREIGN KEY (id_participant) REFERENCES participants (id) ON DELETE CASCADE
);

CREATE INDEX idx_experience_id_participant ON experience (id_participant);
CREATE INDEX idx_formation_id_participant ON formation (id_participant);
CREATE INDEX idx_project_id_participant ON project (id_participant);
CREATE INDEX idx_langage_spoke_id_participant ON langage_spoke (id_participant);
