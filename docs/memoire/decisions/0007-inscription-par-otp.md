# 0007 — Inscription d'un participant par code OTP

Date : 2026-12-27 · Statut : **adoptée**

## Décisions

1. Parcours en **deux pages au plus** depuis l'accueil (demande de l'équipe) : `/inscription` (numéro puis code) et
   `/inscription/profil`.
2. API : `POST /api/registrations/otp`, `…/otp/verification`, puis `POST /api/registrations` avec la preuve de
   vérification. `POST /api/participants` est désormais réservé à l'administrateur.
3. Code à 6 chiffres valable 5 min (RG01 du cahier des charges) ; 3 essais puis blocage 15 min ; renvoi après 60 s ; preuve valable 30 min, à usage
   unique. Seuls des hachés sont stockés (table `codes_otp`, migration `V4`).
4. Envoi derrière l'interface `SmsSender`. `LocalSmsSender` journalise en dev ; `odc.otp.expose-code` renvoie aussi le
   code à l'écran (dev seulement).

## Limites

- **Aucun fournisseur SMS : en prod l'inscription répond 503** tant qu'une implémentation de `SmsSender` n'est pas branchée.
- Pas de limite d'envoi par adresse IP. La réponse révèle si un numéro est dans le vivier (voulu par le parcours).
- La récupération de mot de passe reste simulée dans le navigateur.

Complément du 27/12/2026 : le matricule ODC n'est pas demandé à l'inscription (demande du
responsable du projet). `participants.matricule_odc` devient facultative (migration V5) ; aucun
matricule n'est généré. Qui le renseigne, et quand, reste à définir.

Complément du 27/12/2026 : un compte participant est `APPROVED` dès sa création (demande du
responsable du projet), sans validation par un administrateur. Le contrôle repose sur le vivier et
l'OTP. Les recruteurs restent soumis à validation. Un administrateur peut toujours suspendre.
Le diagramme `documentations/odc_connect_plantuml/03_sequence_authentification_otp.puml` montre
encore l'ancien statut `PENDING`.
