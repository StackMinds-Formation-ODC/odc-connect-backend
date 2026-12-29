-- Le matricule ODC n'est plus une donnée de l'application ; sa contrainte d'unicité part avec la colonne.
ALTER TABLE participants DROP COLUMN odc_registration_number;
