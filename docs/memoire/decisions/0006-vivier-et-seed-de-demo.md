# 0006 — Table `vivier`, numéros de téléphone et colonnes en français

Date : 2026-12-27 · Statut : **adoptée** (point 4 et noms de colonnes remplacés par la décision 0009)

## Décisions

1. Table `vivier` (`id`, `telephone` unique, numéro local à 8 chiffres), reliée en 1-1 à `participants.id_vivier`.
2. **Seul un numéro du vivier permet de s'inscrire comme participant** (ou d'en changer) : sinon HTTP 422.
   `id_vivier` reste nullable en base pour les comptes antérieurs.
3. Un numéro = un compte, tous types confondus. L'indicatif 226 est retiré avant enregistrement et connexion.
4. **Les noms de colonnes sont en français** (demande de l'équipe, migration `V3`). Champs Java, JSON et noms de tables
   restent inchangés ; chaque champ d'entité déclare son `@Column(name = ...)`. Ceci contredit la règle « SQL en anglais »
   des `CLAUDE.md` et de `docs/instruction/nomenclature-java.md`, à mettre à jour.
5. Les 1000 numéros de `telephones_1000.json` sont un seed **dev/test** (`db/seed/dev/R__010_seed_vivier.sql`), rejoué à
   chaque démarrage grâce à `${flyway:timestamp}`.

## Limites

- **En prod le vivier est vide : aucun participant ne peut s'inscrire** tant qu'il n'est pas alimenté.
- Le SQL du seed est une copie du JSON ; il ajoute mais ne supprime jamais.
