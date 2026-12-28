-- Noms de colonnes en français, numéros de téléphone sans indicatif 226.

ALTER TABLE users RENAME COLUMN phone TO telephone;
ALTER TABLE users RENAME COLUMN email TO courriel;
ALTER TABLE users RENAME COLUMN password_hash TO mot_de_passe_hache;
ALTER TABLE users RENAME COLUMN status TO statut;
ALTER TABLE users RENAME COLUMN created_at TO date_creation;
ALTER TABLE users RENAME COLUMN validated_at TO date_validation;
ALTER TABLE users RENAME COLUMN validation_comment TO commentaire_validation;
ALTER TABLE users RENAME COLUMN validated_by TO valide_par;
ALTER TABLE participants RENAME COLUMN first_name TO prenom;
ALTER TABLE participants RENAME COLUMN last_name TO nom;
ALTER TABLE participants RENAME COLUMN bio TO biographie;
ALTER TABLE participants RENAME COLUMN cv_pdf_url TO url_cv_pdf;
ALTER TABLE participants RENAME COLUMN completion_score TO score_completion;
ALTER TABLE recruiters RENAME COLUMN company_name TO nom_entreprise;
ALTER TABLE recruiters RENAME COLUMN company_logo TO logo_entreprise;
ALTER TABLE recruiters RENAME COLUMN sector TO secteur;
ALTER TABLE recruiters RENAME COLUMN website TO site_web;
ALTER TABLE recruiters RENAME COLUMN is_approved TO est_approuve;
ALTER TABLE skills RENAME COLUMN name TO nom;
ALTER TABLE skills RENAME COLUMN category TO categorie;
ALTER TABLE roles RENAME COLUMN name TO nom;
ALTER TABLE permissions RENAME COLUMN resource TO ressource;
ALTER TABLE role_permissions RENAME COLUMN role_id TO id_role;
ALTER TABLE role_permissions RENAME COLUMN permission_id TO id_permission;
ALTER TABLE role_permissions RENAME COLUMN granted_at TO date_attribution;
ALTER TABLE user_roles RENAME COLUMN user_id TO id_utilisateur;
ALTER TABLE user_roles RENAME COLUMN role_id TO id_role;
ALTER TABLE user_roles RENAME COLUMN assigned_by TO attribue_par;
ALTER TABLE user_roles RENAME COLUMN assigned_at TO date_attribution;
ALTER TABLE offers RENAME COLUMN title TO titre;
ALTER TABLE offers RENAME COLUMN presence_type TO type_presence;
ALTER TABLE offers RENAME COLUMN city TO ville;
ALTER TABLE offers RENAME COLUMN deadline TO date_limite;
ALTER TABLE offers RENAME COLUMN status TO statut;
ALTER TABLE offers RENAME COLUMN created_at TO date_creation;
ALTER TABLE offers RENAME COLUMN moderated_at TO date_moderation;
ALTER TABLE offers RENAME COLUMN moderation_comment TO commentaire_moderation;
ALTER TABLE offers RENAME COLUMN recruiter_id TO id_recruteur;
ALTER TABLE offers RENAME COLUMN moderated_by TO modere_par;
ALTER TABLE offer_skills RENAME COLUMN offer_id TO id_offre;
ALTER TABLE offer_skills RENAME COLUMN skill_id TO id_competence;
ALTER TABLE offer_skills RENAME COLUMN is_required TO est_obligatoire;
ALTER TABLE offer_skills RENAME COLUMN min_level TO niveau_minimal;
ALTER TABLE participant_skills RENAME COLUMN participant_id TO id_participant;
ALTER TABLE participant_skills RENAME COLUMN skill_id TO id_competence;
ALTER TABLE participant_skills RENAME COLUMN level TO niveau;
ALTER TABLE participant_skills RENAME COLUMN years_experience TO annees_experience;
ALTER TABLE candidatures RENAME COLUMN participant_id TO id_participant;
ALTER TABLE candidatures RENAME COLUMN offer_id TO id_offre;
ALTER TABLE candidatures RENAME COLUMN applied_at TO date_candidature;
ALTER TABLE candidatures RENAME COLUMN status TO statut;
ALTER TABLE candidatures RENAME COLUMN cover_letter TO lettre_motivation;

-- Échoue volontairement si deux comptes ont le même numéro écrit différemment.
UPDATE users
SET telephone = regexp_replace(telephone, '^(\+|00)?226([0-9]{8})$', '\2');

ALTER TABLE users
    ADD CONSTRAINT ck_users_telephone CHECK (telephone !~ '^(\+|00)?226[0-9]{8}$');
