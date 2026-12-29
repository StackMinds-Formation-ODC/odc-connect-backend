# 0017 — Résiliation d'un compte et annulation d'une candidature

Date : 2026-12-29 · Statut : **adoptée**. Demandes de l'utilisateur.

## Résiliation

- Un participant ou une entreprise résilie son compte (`POST /api/participants/me/closure`,
  `POST /api/recruiters/me/closure`), mot de passe à l'appui. Rien n'est supprimé.
- C'est une révocation : statut `SUSPENDED`, motif « Compte résilié par son titulaire », `users.closed_at` rempli
  (`V18`).
- Le numéro, l'e-mail et le nom d'entreprise redeviennent disponibles : l'unicité ne vaut qu'entre comptes non
  résiliés. Un participant se réinscrit lui-même ; une entreprise est recréée par un administrateur. Le nouveau compte
  repart de zéro et reprend l'entrée du vivier.
- L'administrateur peut rétablir l'ancien compte, sauf si un autre a repris son numéro, son e-mail ou son nom (409).
- Conséquence acceptée : un candidat refusé peut résilier, se réinscrire et postuler de nouveau.
- Un jeton déjà émis ailleurs reste valable jusqu'à son expiration (1 h), comme après une révocation par ODC.

## Annulation d'une candidature

- `DELETE /api/participants/me/applications/{id}`, jusqu'à la date limite de l'offre comprise.
- La candidature est **supprimée** (entretien compris) : le participant peut postuler de nouveau.
- Une candidature refusée ne s'annule pas, sinon on pourrait repostuler après un refus.

## Case de confidentialité

- Case obligatoire à la création du compte (les deux pages d'inscription du participant, premier changement de mot de
  passe de l'entreprise) et tant que le profil se complète : profil du participant sous 100 %, profil d'entreprise sans
  secteur ou sans site web.
- Vérifiée par le front seulement ; l'acceptation n'est pas enregistrée en base.
