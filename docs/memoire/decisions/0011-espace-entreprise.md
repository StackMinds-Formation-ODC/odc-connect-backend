# 0011 — Espace entreprise et validation des offres

Date : 2026-12-28.

## Décidé

- L'entreprise modifie e-mail, téléphone, secteur, site web et logo. **Pas son nom** : il sert d'identifiant de
  connexion, et les offres freelance sont reconnues au nom « Orange Digital Center ».
- Elle dépose, modifie et supprime ses offres (`/api/recruiters/me/offers`). Au moins une compétence est exigée, sans
  quoi l'offre ne peut pas être publiée. Toute modification renvoie l'offre en validation. Une offre qui a des
  candidatures ne se supprime pas.
- L'administrateur publie ou refuse (avec motif) sur `/admin/offres`.
- Les participants connectés lisent les offres publiées et non expirées (`/api/offers/published`). Les offres de
  démonstration ne restent que pour le compte de démonstration.
- **Les entreprises ne voient pas les profils des participants** (ni liste, ni coordonnées, ni CV). Un premier
  accès a été retiré le jour même, à la demande du porteur du projet. *(Modifié par la décision 0012 : elles voient
  le profil de leurs seuls candidats.)*
- L'espace entreprise tient sur une seule page (`/entreprise`) : offres, profil, logo, mot de passe.

## Limites connues

- Le mot de passe par défaut (décision 0010) permet à un tiers de prendre un compte entreprise jamais utilisé et de
  déposer des offres en son nom (elles restent soumises à validation). Avant la production : mot de passe temporaire
  aléatoire.
- Pas de candidature depuis l'interface : le bouton « Postuler » reste sans action.
- Pas de job d'expiration : une offre dépassée reste `PUBLISHED` en base et est filtrée à la lecture.
