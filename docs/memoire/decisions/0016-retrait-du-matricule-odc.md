# 0016 — Retrait du matricule ODC

Date : 2026-12-28 · Statut : **adoptée**. Demande de l'utilisateur : aucune entité ne porte de matricule ODC.

- La migration `V17` supprime `participants.odc_registration_number` et sa contrainte d'unicité. Les valeurs
  enregistrées sont perdues.
- L'API ne l'accepte plus et ne le renvoie plus ; le front ne l'affiche plus.
- Le participant reste identifié par son numéro, relié au vivier (décisions 0006 et 0007).

Remplace ce que les décisions 0007 et 0009 disent du matricule.
