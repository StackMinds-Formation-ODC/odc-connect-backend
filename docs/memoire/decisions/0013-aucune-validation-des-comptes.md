# 0013 — ODC ne valide pas les créations de compte

Date : 2026-12-28. Demandé par l'utilisateur.

- Un compte participant est `APPROVED` dès sa création. Il n'y a ni validation, ni refus, ni mise en attente.
- L'administrateur dispose de deux actions : voir le détail, révoquer l'accès (`SUSPENDED`). Un accès révoqué
  peut être rétabli (`APPROVED`).
- `PATCH /api/admins/users/{userId}/status` n'accepte que `APPROVED` et `SUSPENDED`.
- `PENDING` et `REJECTED` restent dans `AccountStatusEnum` et dans la contrainte SQL, sans être utilisés.
- `V14__approve_pending_participants.sql` rend actifs les comptes restés en attente ou refusés.

Remplace, pour les comptes, le refus motivé décrit dans les décisions antérieures. La modération des offres ne change pas.
