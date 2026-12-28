# 0014 — Envoi des SMS par IKODDI

Date : 2026-12-28 · Statut : **adoptée**, envoi réel pas encore essayé. Demandé par l'utilisateur.

## Décisions

1. `odc.sms.provider` choisit l'implémentation de `SmsSender` : `local` (défaut, inchangé) ou `ikoddi`.
2. `IkoddiSmsSender` appelle `POST {base-url}/groups/{groupId}/sms` avec l'en-tête `x-api-key`. Champs du SDK officiel
   (`sentTo`, `message`, `from`, `smsBroadCast`, `countryNumberCode`, `countryStringCode`), numéros avec indicatif sans `+`.
3. Clé et identifiant d'organisation par variables d'environnement (`ODC_SMS_IKODDI_APIKEY`, `ODC_SMS_IKODDI_GROUPID`),
   obligatoires au démarrage si le fournisseur est `ikoddi`.
4. Échec ou absence de réponse (5 s à la connexion, 10 s en lecture) : 503, le code est annulé et le délai de renvoi
   n'est pas consommé. Le statut et la cause du refus sont journalisés, suites de chiffres masquées.
5. L'application continue de générer et vérifier les codes ; le service OTP d'IKODDI n'est pas utilisé.
6. AQILAS écarté : aucun envoi sans une première recharge de 5 000 F.

## Limites

- Format tiré du guide public et du SDK `ikoddi-client-sdk` 1.1.5 ; pas essayé avec une vraie clé.
- Seul le statut HTTP est contrôlé. La livraison n'est pas suivie.
- Un SMS parti dont la réponse se perd est compté comme un échec : le code reçu sera refusé, il faut en redemander un.
- IKODDI ne publie ni durée de conservation ni lieu de traitement des messages (à vérifier pour la CIL).
- Toujours aucune limite d'envoi par adresse IP, alors que chaque SMS est payant au-delà du solde offert.

Lève la première limite de la décision 0007.
