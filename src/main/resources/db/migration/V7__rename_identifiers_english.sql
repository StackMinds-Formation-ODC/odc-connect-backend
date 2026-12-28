-- Tout ce qui est code est en anglais : tables, colonnes, contraintes et valeurs d'énumération.
-- Renommages seuls, les données sont conservées. Annule les noms français de V3 à V6.

ALTER TABLE candidatures RENAME TO applications;
ALTER TABLE codes_otp RENAME TO otp_codes;
ALTER SEQUENCE candidatures_id_seq RENAME TO applications_id_seq;
ALTER SEQUENCE codes_otp_id_seq RENAME TO otp_codes_id_seq;

ALTER TABLE users RENAME COLUMN telephone TO phone;
ALTER TABLE users RENAME COLUMN courriel TO email;
ALTER TABLE users RENAME COLUMN mot_de_passe_hache TO password_hash;
ALTER TABLE users RENAME COLUMN statut TO status;
ALTER TABLE users RENAME COLUMN date_creation TO created_at;
ALTER TABLE users RENAME COLUMN date_validation TO validated_at;
ALTER TABLE users RENAME COLUMN commentaire_validation TO validation_comment;
ALTER TABLE users RENAME COLUMN valide_par TO validated_by;

ALTER TABLE participants RENAME COLUMN matricule_odc TO odc_registration_number;
ALTER TABLE participants RENAME COLUMN prenom TO first_name;
ALTER TABLE participants RENAME COLUMN nom TO last_name;
ALTER TABLE participants RENAME COLUMN biographie TO bio;
ALTER TABLE participants RENAME COLUMN url_cv_pdf TO cv_pdf_url;
ALTER TABLE participants RENAME COLUMN score_completion TO completion_score;
ALTER TABLE participants RENAME COLUMN id_vivier TO vivier_id;
ALTER TABLE participants RENAME COLUMN url_photo TO photo_url;
ALTER TABLE participants RENAME COLUMN metier TO job;
ALTER TABLE participants RENAME COLUMN centres_interet TO center_of_interest;
ALTER TABLE participants RENAME COLUMN ville TO city;
ALTER TABLE participants RENAME COLUMN telephone_whatsapp TO whatsapp_phone;
ALTER TABLE participants RENAME COLUMN url_github TO github_url;
ALTER TABLE participants RENAME COLUMN url_linkedin TO linkedin_url;

ALTER TABLE recruiters RENAME COLUMN nom_entreprise TO company_name;
ALTER TABLE recruiters RENAME COLUMN logo_entreprise TO company_logo;
ALTER TABLE recruiters RENAME COLUMN secteur TO sector;
ALTER TABLE recruiters RENAME COLUMN site_web TO website;
ALTER TABLE recruiters RENAME COLUMN est_approuve TO is_approved;

ALTER TABLE skills RENAME COLUMN nom TO name;
ALTER TABLE skills RENAME COLUMN categorie TO category;

ALTER TABLE roles RENAME COLUMN nom TO name;

ALTER TABLE permissions RENAME COLUMN ressource TO resource;

ALTER TABLE role_permissions RENAME COLUMN id_role TO role_id;
ALTER TABLE role_permissions RENAME COLUMN id_permission TO permission_id;
ALTER TABLE role_permissions RENAME COLUMN date_attribution TO granted_at;

ALTER TABLE user_roles RENAME COLUMN id_utilisateur TO user_id;
ALTER TABLE user_roles RENAME COLUMN id_role TO role_id;
ALTER TABLE user_roles RENAME COLUMN attribue_par TO assigned_by;
ALTER TABLE user_roles RENAME COLUMN date_attribution TO assigned_at;

ALTER TABLE offers RENAME COLUMN titre TO title;
ALTER TABLE offers RENAME COLUMN type_presence TO presence_type;
ALTER TABLE offers RENAME COLUMN ville TO city;
ALTER TABLE offers RENAME COLUMN date_limite TO deadline;
ALTER TABLE offers RENAME COLUMN statut TO status;
ALTER TABLE offers RENAME COLUMN date_creation TO created_at;
ALTER TABLE offers RENAME COLUMN date_moderation TO moderated_at;
ALTER TABLE offers RENAME COLUMN commentaire_moderation TO moderation_comment;
ALTER TABLE offers RENAME COLUMN id_recruteur TO recruiter_id;
ALTER TABLE offers RENAME COLUMN modere_par TO moderated_by;

ALTER TABLE offer_skills RENAME COLUMN id_offre TO offer_id;
ALTER TABLE offer_skills RENAME COLUMN id_competence TO skill_id;
ALTER TABLE offer_skills RENAME COLUMN est_obligatoire TO is_required;
ALTER TABLE offer_skills RENAME COLUMN niveau_minimal TO min_level;

ALTER TABLE participant_skills RENAME COLUMN id_participant TO participant_id;
ALTER TABLE participant_skills RENAME COLUMN id_competence TO skill_id;
ALTER TABLE participant_skills RENAME COLUMN niveau TO level;
ALTER TABLE participant_skills RENAME COLUMN annees_experience TO years_experience;

ALTER TABLE applications RENAME COLUMN id_participant TO participant_id;
ALTER TABLE applications RENAME COLUMN id_offre TO offer_id;
ALTER TABLE applications RENAME COLUMN date_candidature TO applied_at;
ALTER TABLE applications RENAME COLUMN statut TO status;
ALTER TABLE applications RENAME COLUMN lettre_motivation TO cover_letter;

ALTER TABLE vivier RENAME COLUMN telephone TO phone;

ALTER TABLE otp_codes RENAME COLUMN telephone TO phone;
ALTER TABLE otp_codes RENAME COLUMN code_hache TO code_hash;
ALTER TABLE otp_codes RENAME COLUMN date_envoi TO sent_at;
ALTER TABLE otp_codes RENAME COLUMN date_expiration TO expires_at;
ALTER TABLE otp_codes RENAME COLUMN tentatives TO attempts;
ALTER TABLE otp_codes RENAME COLUMN date_blocage TO locked_until;
ALTER TABLE otp_codes RENAME COLUMN jeton_hache TO token_hash;
ALTER TABLE otp_codes RENAME COLUMN jeton_expiration TO token_expires_at;

ALTER TABLE experience RENAME COLUMN id_participant TO participant_id;
ALTER TABLE experience RENAME COLUMN titre TO title;
ALTER TABLE experience RENAME COLUMN organisme TO organization;
ALTER TABLE experience RENAME COLUMN lieu TO location;
ALTER TABLE experience RENAME COLUMN date_debut TO start_date;
ALTER TABLE experience RENAME COLUMN date_fin TO end_date;

ALTER TABLE formation RENAME COLUMN id_participant TO participant_id;
ALTER TABLE formation RENAME COLUMN diplome TO degree;
ALTER TABLE formation RENAME COLUMN etablissement TO school;
ALTER TABLE formation RENAME COLUMN annee_debut TO start_year;
ALTER TABLE formation RENAME COLUMN annee_fin TO end_year;

ALTER TABLE project RENAME COLUMN id_participant TO participant_id;
ALTER TABLE project RENAME COLUMN nom TO name;

ALTER TABLE langage_spoke RENAME COLUMN id_participant TO participant_id;
ALTER TABLE langage_spoke RENAME COLUMN nom TO name;
ALTER TABLE langage_spoke RENAME COLUMN niveau TO level;

ALTER TABLE users RENAME CONSTRAINT ck_users_telephone TO ck_users_phone_format;
ALTER TABLE participants RENAME CONSTRAINT uk_participants_matricule_odc TO uk_participants_odc_registration_number;
ALTER TABLE participants RENAME CONSTRAINT uk_participants_id_vivier TO uk_participants_vivier_id;
ALTER TABLE otp_codes RENAME CONSTRAINT codes_otp_pkey TO otp_codes_pkey;
ALTER TABLE otp_codes RENAME CONSTRAINT uk_codes_otp_telephone TO uk_otp_codes_phone;
ALTER TABLE applications RENAME CONSTRAINT candidatures_pkey TO applications_pkey;
ALTER TABLE applications RENAME CONSTRAINT uk_candidatures_participant_offer TO uk_applications_participant_offer;
ALTER TABLE applications RENAME CONSTRAINT ck_candidatures_status TO ck_applications_status;
ALTER TABLE applications RENAME CONSTRAINT fk_candidatures_offers TO fk_applications_offers;
ALTER TABLE applications RENAME CONSTRAINT fk_candidatures_participants TO fk_applications_participants;
ALTER TABLE vivier RENAME CONSTRAINT uk_vivier_telephone TO uk_vivier_phone;
ALTER TABLE langage_spoke RENAME CONSTRAINT ck_langage_spoke_niveau TO ck_langage_spoke_level;

ALTER INDEX idx_candidatures_offer_id RENAME TO idx_applications_offer_id;
ALTER INDEX idx_experience_id_participant RENAME TO idx_experience_participant_id;
ALTER INDEX idx_formation_id_participant RENAME TO idx_formation_participant_id;
ALTER INDEX idx_project_id_participant RENAME TO idx_project_participant_id;
ALTER INDEX idx_langage_spoke_id_participant RENAME TO idx_langage_spoke_participant_id;

-- Types d'offre.
ALTER TABLE offers DROP CONSTRAINT ck_offers_type;
UPDATE offers SET type = CASE type
    WHEN 'CDI' THEN 'PERMANENT' WHEN 'CDD' THEN 'FIXED_TERM' WHEN 'STAGE' THEN 'INTERNSHIP' ELSE type END;
ALTER TABLE offers ADD CONSTRAINT ck_offers_type
    CHECK (type IN ('PERMANENT', 'FIXED_TERM', 'INTERNSHIP', 'FREELANCE'));
