# 0015 — Versionnage de l'application

Date : 2026-12-28 · Statut : **adoptée**. Règle donnée par l'utilisateur.

Tout ce qui est fait à cette date, statistiques comprises, forme la version **1.0.0**. L'application a un seul numéro `X.Y.Z`, pour le back et le front.

| Changement | Exemple | Fichiers à modifier |
|---|---|---|
| Fonctionnalité ajoutée ou retirée | 1.0.0 → 2.0.0 | `pom.xml` (back) et `package.json` (front) |
| Modification qui touche le back | 1.0.0 → 1.1.0 | `pom.xml` (back) et `package.json` (front) |
| Modification du front seul | 1.0.0 → 1.0.1 | `package.json` (front) seulement |

## Précisions

Déduites de la règle, à corriger si elles ne conviennent pas.

- La règle la plus forte l'emporte : une fonctionnalité ajoutée dans le front seul donne une version majeure.
- Les chiffres à droite repartent à zéro : 1.0.3 → 1.1.0, puis 1.4.2 → 2.0.0.
- La version de l'application est celle du `package.json` du front. Le back reste en `X.Y.0`.
- Une correction suit les mêmes lignes : front seul → `Z`, sinon `Y`.

Le front se met à jour avec `npm version <numéro> --no-git-tag-version`, qui corrige aussi `package-lock.json`.
