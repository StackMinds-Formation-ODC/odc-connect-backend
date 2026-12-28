-- Codes OTP d'inscription : une ligne par numéro, supprimée à la création du compte.
CREATE TABLE codes_otp (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    telephone       VARCHAR(20) NOT NULL,
    code_hache      VARCHAR(255),
    date_envoi      TIMESTAMPTZ NOT NULL,
    date_expiration TIMESTAMPTZ NOT NULL,
    tentatives      INTEGER     NOT NULL,
    date_blocage    TIMESTAMPTZ,
    jeton_hache     VARCHAR(255),
    jeton_expiration TIMESTAMPTZ,
    CONSTRAINT uk_codes_otp_telephone UNIQUE (telephone)
);
