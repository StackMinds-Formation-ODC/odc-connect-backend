-- ODC ne valide pas les inscriptions : un compte participant est actif dès sa création.
-- Les comptes restés en attente ou refusés sous l'ancienne règle deviennent actifs.
UPDATE users
SET status = 'APPROVED',
    validation_comment = NULL
WHERE status IN ('PENDING', 'REJECTED')
  AND id IN (SELECT id FROM participants);
