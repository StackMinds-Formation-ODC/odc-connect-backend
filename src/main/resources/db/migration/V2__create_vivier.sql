-- Vivier : numéros autorisés à s'inscrire comme participant. Relation 1-1 avec participants.
CREATE TABLE vivier (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    telephone VARCHAR(20) NOT NULL,
    CONSTRAINT uk_vivier_telephone UNIQUE (telephone)
);

-- Nullable pour les comptes antérieurs au vivier ; l'obligation est vérifiée à l'inscription.
ALTER TABLE participants ADD COLUMN id_vivier BIGINT;
ALTER TABLE participants ADD CONSTRAINT uk_participants_id_vivier UNIQUE (id_vivier);
ALTER TABLE participants
    ADD CONSTRAINT fk_participants_vivier FOREIGN KEY (id_vivier) REFERENCES vivier (id);
