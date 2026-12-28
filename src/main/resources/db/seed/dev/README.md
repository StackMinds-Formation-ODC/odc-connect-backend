# Données de démo (dev et test uniquement)

Ce dossier n'est déclaré que dans `application-dev.yaml` (`spring.flyway.locations`) : rien ici ne s'exécute en prod.
Règles complètes : `docs/instruction/seeder-gestion.md`.

- Nom : `R__<NNN>_seed_<nom>.sql`, numéros par pas de 10.
- Toujours idempotent (`ON CONFLICT DO NOTHING`).
- `R__020_seed_participants.sql` : 25 comptes `participant01@example.invalid` à `participant25@example.invalid`,
  mot de passe `participant123`. Un compte de démo supprimé ou renommé est recréé au démarrage suivant.
- `R__030_seed_partenaires.sql` : 7 entreprises partenaires (recruteurs validés), `contact@<entreprise>.example.invalid`,
  mot de passe `partenaire123`.
- `R__010_seed_vivier.sql` contient `${flyway:timestamp}` : il est rejoué à chaque démarrage, pas seulement quand il change.
  Il ne supprime rien : un numéro retiré du fichier reste en base.
