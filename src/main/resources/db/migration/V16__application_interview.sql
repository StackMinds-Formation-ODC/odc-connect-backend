-- Convocation à un entretien, fixée par l'entreprise et lue par le candidat.
ALTER TABLE applications
    ADD COLUMN interview_at       TIMESTAMP(6),
    ADD COLUMN interview_location VARCHAR(255),
    ADD COLUMN interview_message  VARCHAR(2000),
    ADD CONSTRAINT ck_applications_interview CHECK ((interview_at IS NULL) = (interview_location IS NULL));
