# 0012 — Candidatures

Date : 2026-12-28. Modifie en partie la décision 0011.

## Décidé

- **Une entreprise voit le profil des seuls candidats à ses offres** (coordonnées, photo, CV, listes du profil,
  lettre de motivation). Pas de CVthèque, bien qu'elle figure dans le diagramme des cas d'utilisation.
- Postuler exige un compte validé, une offre publiée et non expirée d'une entreprise active, et un profil rempli à
  **50 % au moins** (sinon 403). Une seule candidature par offre (409). Lettre de motivation facultative.
- Routes : `/api/participants/me/applications` (liste, envoi) et `/api/recruiters/me/applications` (liste, profil,
  statut, photo, CV). L'identifiant vient du jeton ; la candidature d'une autre entreprise répond 404.
- Ouvrir un profil passe la candidature de « Envoyée » à « Consultée ». L'entreprise la présélectionne, l'accepte ou
  la refuse, et peut corriger sa décision.
- La fiche d'un candidat a sa propre page, `/entreprise/candidatures/:id`, où le CV s'affiche sans téléchargement.
- L'entreprise filtre les candidatures présélectionnées (`?status=SHORTLISTED`).
- Elle convoque un candidat à un entretien (date à venir, lieu, message facultatif) : `PUT` et `DELETE`
  `/api/recruiters/me/applications/{id}/interview`, colonnes `interview_*` (V16). Convoquer présélectionne (un candidat
  accepté le reste) ; refuser annule l'entretien ; un candidat refusé ne peut pas être convoqué. Le participant lit la
  convocation dans « Mes candidatures », sans e-mail ni SMS.
- Le profil d'un participant suspendu n'est plus communiqué. Supprimer un participant supprime ses candidatures.
- Le participant relit sa candidature et l'offre visée (`/api/participants/me/applications/{id}` et `/poster`), même
  expirée. Une offre repartie en modération, refusée ou d'une entreprise inactive n'est pas montrée (`offer` absente).

## Limites connues

- Pas de retrait d'une candidature par le participant.
- Aucune notification : chacun découvre les nouveautés en ouvrant son espace.
- ~~L'administrateur n'a pas d'écran des candidatures.~~ Ajouté le 2026-12-28 (`/admin/candidatures`), en consultation
  seule : liste paginée par `GET /api/applications?page=&size=&search=&status=`. Les décisions restent à l'entreprise.
