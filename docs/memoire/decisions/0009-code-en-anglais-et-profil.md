# 0009 — Code en anglais, centres d'intérêt à choix, complétion sur tout le profil

Date : 2026-12-27 · Statut : **adoptée** (demandes du responsable du projet)

## Décisions

1. **Tout ce qui est code est en anglais**, base comprise ; **le français est réservé à ce qui s'affiche dans le
   navigateur** (textes, messages d'erreur, adresses des pages du front). Les données saisies restent telles quelles.
   Annule le point 4 de la décision 0006 et revient à la règle des `CLAUDE.md`. Migration `V7` (renommages seuls).
2. Conséquences sur l'API : `matriculeOdc` → `odcRegistrationNumber`, `/api/candidatures` → `/api/applications`,
   `/me/langages` → `/me/languages`, types d'offre : les valeurs d'origine `CDD`, `CDI`, `STAGE`, `FREELANCE` sont conservées
   (le renommage fait par `V7` est annulé par `V10`, à la demande du responsable du projet, le 2026-12-28).
3. `vivier`, `formation` et `langage_spoke` sont conservés : noms donnés par le responsable du projet.
4. Commentaires Java et SQL en français, comme le demandent les `CLAUDE.md`.
5. Centres d'intérêt : 15 choix (`InterestEnum`), 3 au maximum. La colonne `center_of_interest` garde les codes
   séparés par des virgules, avec une contrainte en base (migration `V9`).
6. Complétion : 13 champs et 5 listes à parts égales ; une liste compte dès sa première entrée
   (`ProfileCompletionService`, recalcul des comptes existants par `V8`).

## Limites

- Les postes restés sur l'ancien schéma sont migrés au démarrage, mais leurs requêtes SQL écrites à la main avec les
  noms français ne fonctionnent plus.
- Sans GitHub, LinkedIn ou WhatsApp, un profil ne peut pas atteindre 100 %.
