# 0008 — Profil complet du participant

Date : 2026-12-27 · Statut : **adoptée** (noms d'entités choisis par le responsable du projet)

## Décisions

1. Tables `experience`, `formation`, `project`, `langage_spoke` (noms au singulier, demandés tels quels).
   Attributs Java et JSON en anglais, colonnes en français (décision 0006). Migration `V6`.
2. Nouveaux attributs facultatifs de `participants` : `photo_url`, `job`, `center_of_interest` (texte libre),
   `city`, `whatsapp_phone`, `github_url`, `linkedin_url`.
3. Le participant ne modifie que son profil : routes `/api/participants/me/...`, identifiant lu dans le jeton.
   Le numéro de connexion, prouvé par OTP, n'est pas modifiable.
4. Compétences : une compétence absente du catalogue y est ajoutée ; niveaux 1 à 3 ; 15 au maximum.
5. Photo et CV sur disque (`ODC_FILES_DIRECTORY`, volume Docker `uploads`), noms choisis par le serveur,
   format vérifié sur le contenu, 5 Mo au maximum.

## Limites

- Le score de complétion reste calculé sur prénom, nom, présentation, CV et compétences : il peut afficher
  100 % sans expérience ni photo.
- Aucun écran ne permet encore à un recruteur ou à un administrateur de consulter ces informations.
- Le volume `uploads` doit être sauvegardé avec la base.
