# 0018 — Import Excel dans le vivier

Date : 2026-12-29 · Statut : **adoptée**. Demande de l'utilisateur : ajouter des numéros au vivier depuis le
tableau de bord, par un fichier Excel au format défini. Le format ci-dessous est un choix de réalisation.

## Format

Classeur `.xlsx`, première feuille, `Téléphone` en A1, un numéro par ligne dans la colonne A. 8 chiffres après retrait
de l'indicatif 226, des espaces, points et tirets. 10 000 numéros et 5 Mo au plus. Une cellule numérique à 7 chiffres
reçoit le zéro initial qu'Excel a retiré.

## Règles

- Les numéros nouveaux sont ajoutés à la suite, dans l'ordre du fichier. Rien n'est modifié ni supprimé.
- Les doublons sont ignorés ; les lignes invalides sont signalées, les autres importées.
- Fichier illisible ou A1 différent : tout est refusé.

`GET /api/vivier/template` et `POST /api/vivier/import` (administrateur), `VivierImportService`, Apache POI.
