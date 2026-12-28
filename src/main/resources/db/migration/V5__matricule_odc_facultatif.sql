-- Le participant ne saisit pas son matricule à l'inscription : ODC le renseigne ensuite.
ALTER TABLE participants ALTER COLUMN matricule_odc DROP NOT NULL;
