-- Schéma initial d'ODC Connect (héritage JOINED : users + une table par type de compte).

CREATE TABLE users (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    phone              VARCHAR(20)  NOT NULL,
    email              VARCHAR(254) NOT NULL,
    password_hash      VARCHAR(255) NOT NULL,
    status             VARCHAR(20)  NOT NULL,
    created_at         TIMESTAMP(6) NOT NULL,
    validated_at       TIMESTAMP(6),
    validation_comment VARCHAR(500),
    validated_by       BIGINT,
    CONSTRAINT uk_users_phone UNIQUE (phone),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED'))
);

CREATE TABLE admins (
    id BIGINT PRIMARY KEY,
    CONSTRAINT fk_admins_users FOREIGN KEY (id) REFERENCES users (id)
);

ALTER TABLE users
    ADD CONSTRAINT fk_users_validated_by FOREIGN KEY (validated_by) REFERENCES admins (id) ON DELETE SET NULL;

CREATE TABLE participants (
    id               BIGINT PRIMARY KEY,
    matricule_odc    VARCHAR(50)  NOT NULL,
    first_name       VARCHAR(100) NOT NULL,
    last_name        VARCHAR(100) NOT NULL,
    bio              VARCHAR(2000),
    cv_pdf_url       VARCHAR(500),
    completion_score INTEGER      NOT NULL,
    CONSTRAINT uk_participants_matricule_odc UNIQUE (matricule_odc),
    CONSTRAINT fk_participants_users FOREIGN KEY (id) REFERENCES users (id)
);

CREATE TABLE recruiters (
    id           BIGINT PRIMARY KEY,
    company_name VARCHAR(150) NOT NULL,
    company_logo VARCHAR(500),
    sector       VARCHAR(100),
    website      VARCHAR(255),
    is_approved  BOOLEAN      NOT NULL,
    CONSTRAINT fk_recruiters_users FOREIGN KEY (id) REFERENCES users (id)
);

CREATE TABLE skills (
    id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    CONSTRAINT uk_skills_name UNIQUE (name)
);

CREATE TABLE roles (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT uk_roles_name UNIQUE (name)
);

CREATE TABLE permissions (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    resource    VARCHAR(50)  NOT NULL,
    action      VARCHAR(50)  NOT NULL,
    CONSTRAINT uk_permissions_code UNIQUE (code)
);

CREATE TABLE role_permissions (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    role_id       BIGINT       NOT NULL,
    permission_id BIGINT       NOT NULL,
    granted_at    TIMESTAMP(6) NOT NULL,
    CONSTRAINT uk_role_permissions_role_permission UNIQUE (role_id, permission_id),
    CONSTRAINT fk_role_permissions_roles FOREIGN KEY (role_id) REFERENCES roles (id),
    CONSTRAINT fk_role_permissions_permissions FOREIGN KEY (permission_id) REFERENCES permissions (id)
);
CREATE INDEX idx_role_permissions_permission_id ON role_permissions (permission_id);

CREATE TABLE user_roles (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    role_id     BIGINT       NOT NULL,
    assigned_by BIGINT,
    assigned_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT uk_user_roles_user_role UNIQUE (user_id, role_id),
    CONSTRAINT fk_user_roles_users FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_roles_roles FOREIGN KEY (role_id) REFERENCES roles (id),
    CONSTRAINT fk_user_roles_admins FOREIGN KEY (assigned_by) REFERENCES admins (id) ON DELETE SET NULL
);
CREATE INDEX idx_user_roles_role_id ON user_roles (role_id);

CREATE TABLE offers (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title              VARCHAR(200)  NOT NULL,
    description        VARCHAR(5000) NOT NULL,
    type               VARCHAR(20)   NOT NULL,
    presence_type      VARCHAR(20)   NOT NULL,
    city               VARCHAR(100),
    deadline           DATE          NOT NULL,
    status             VARCHAR(30)   NOT NULL,
    created_at         TIMESTAMP(6)  NOT NULL,
    moderated_at       TIMESTAMP(6),
    moderation_comment VARCHAR(500),
    recruiter_id       BIGINT        NOT NULL,
    moderated_by       BIGINT,
    CONSTRAINT ck_offers_type CHECK (type IN ('CDI', 'CDD', 'STAGE', 'FREELANCE')),
    CONSTRAINT ck_offers_presence_type CHECK (presence_type IN ('IN_PERSON', 'REMOTE_WORK', 'PART_TIME')),
    CONSTRAINT ck_offers_status CHECK (status IN ('PENDING_MODERATION', 'PUBLISHED', 'REJECTED', 'EXPIRED')),
    CONSTRAINT fk_offers_recruiters FOREIGN KEY (recruiter_id) REFERENCES recruiters (id),
    CONSTRAINT fk_offers_admins FOREIGN KEY (moderated_by) REFERENCES admins (id) ON DELETE SET NULL
);
CREATE INDEX idx_offers_recruiter_id ON offers (recruiter_id);
CREATE INDEX idx_offers_status ON offers (status);

CREATE TABLE offer_skills (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    offer_id    BIGINT  NOT NULL,
    skill_id    BIGINT  NOT NULL,
    is_required BOOLEAN NOT NULL,
    min_level   INTEGER,
    CONSTRAINT uk_offer_skills_offer_skill UNIQUE (offer_id, skill_id),
    CONSTRAINT fk_offer_skills_offers FOREIGN KEY (offer_id) REFERENCES offers (id),
    CONSTRAINT fk_offer_skills_skills FOREIGN KEY (skill_id) REFERENCES skills (id)
);
CREATE INDEX idx_offer_skills_skill_id ON offer_skills (skill_id);

CREATE TABLE participant_skills (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    participant_id   BIGINT  NOT NULL,
    skill_id         BIGINT  NOT NULL,
    level            INTEGER NOT NULL,
    years_experience INTEGER NOT NULL,
    CONSTRAINT uk_participant_skills_participant_skill UNIQUE (participant_id, skill_id),
    CONSTRAINT fk_participant_skills_participants FOREIGN KEY (participant_id) REFERENCES participants (id),
    CONSTRAINT fk_participant_skills_skills FOREIGN KEY (skill_id) REFERENCES skills (id)
);
CREATE INDEX idx_participant_skills_skill_id ON participant_skills (skill_id);

CREATE TABLE candidatures (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    participant_id BIGINT       NOT NULL,
    offer_id       BIGINT       NOT NULL,
    applied_at     TIMESTAMP(6) NOT NULL,
    status         VARCHAR(20)  NOT NULL,
    cover_letter   VARCHAR(5000),
    CONSTRAINT uk_candidatures_participant_offer UNIQUE (participant_id, offer_id),
    CONSTRAINT ck_candidatures_status CHECK (status IN ('SENT', 'VIEWED', 'SHORTLISTED', 'APPROVED', 'REJECTED')),
    CONSTRAINT fk_candidatures_participants FOREIGN KEY (participant_id) REFERENCES participants (id),
    CONSTRAINT fk_candidatures_offers FOREIGN KEY (offer_id) REFERENCES offers (id)
);
CREATE INDEX idx_candidatures_offer_id ON candidatures (offer_id);
