# 0010 — Comptes entreprise créés par l'administration

Date : 2026-12-28.

## Décision

- `POST /api/recruiters` est réservé aux administrateurs (l'inscription publique est fermée).
- Le compte est créé validé, avec le mot de passe par défaut `password123` et, si l'e-mail est vide,
  `nomdelentreprise@gmail.com`. Le nom d'entreprise est unique (sans tenir compte de la casse).
- Connexion par nom d'entreprise ou e-mail, sur une page distincte (`/entreprise/connexion`).
- Tant que `users.must_change_password` est vrai (`V12`), le jeton porte le rôle `PASSWORD_CHANGE` au lieu de
  `RECRUITER` : seule `POST /api/auth/password` est utile.
- Seed `R__030` : les contacts `contact@….example.invalid` / `partenaire123` sont convertis une fois au nouveau format.

## Limite connue

Tant qu'une entreprise ne s'est pas connectée, quiconque connaît son nom peut le faire à sa place. Avant une mise en
production : mot de passe temporaire aléatoire par compte, communiqué par l'administrateur.
