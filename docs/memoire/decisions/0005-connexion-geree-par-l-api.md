# 0005 — Connexion gérée par l'API (remplace 0002)

Date : 2026-12-27 · Statut : **adoptée**

## Contexte

La décision 0002 prévoyait un fournisseur OAuth2 externe, alors que les entités stockent des mots de passe (BCrypt), que le
front propose une connexion par e-mail ou téléphone et qu'aucun fournisseur n'est déployé.

## Décisions

1. `POST /api/auth/login` délivre un JWT HS256 (`JWT_SECRET`, 32 caractères minimum, durée 1 h). L'API reste un resource
   server qui valide ce jeton (signature, expiration, émetteur `odc-connect`).
2. Claim `roles` déduit du type de compte : `ADMIN`, `RECRUITER`, `PARTICIPANT`. Les tables RBAC ne sont pas encore utilisées.
3. Seul un compte `APPROVED` se connecte.
4. Accès : connexion et inscription (`POST /api/participants`, `POST /api/recruiters`) publiques ; `GET /api/skills/**`
   authentifié ; `GET /api/participants/me` réservé à `PARTICIPANT` ; tout le reste réservé à `ADMIN` tant que les règles de propriété ne sont pas écrites.
5. L'identité de l'administrateur vient du jeton, jamais de l'URL.
6. Premier administrateur créé au démarrage depuis `odc.admin.*` (défauts en dev seulement, variables obligatoires en prod).

## Limites connues

- Suspension ou suppression d'un compte : le jeton déjà émis reste valable jusqu'à son expiration.
- Aucune limite de tentatives de connexion côté serveur.
