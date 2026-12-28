# Point d'avancement — 20 décembre 2026

## Objet

Structuration des entités JPA `AdminModel`, `CandidatureModel`, `OfferModel` et `OfferSkillModel`.

## Travaux réalisés

### `AdminModel`

- Conservation de l'héritage `AdminModel extends UserModel`.
- Ajout de la jointure de clé primaire `@PrimaryKeyJoinColumn(name = "id")`.
- Utilisation d'un constructeur JPA protégé conformément aux conventions du projet.

### `CandidatureModel`

- Conservation de l'association obligatoire avec `ParticipantModel`.
- Conservation de l'association obligatoire avec `OfferModel`.
- Ajout d'une contrainte d'unicité sur le couple `participant_id` / `offer_id`.
- Ajout d'un constructeur métier pour créer une candidature avec un participant, une offre et une lettre de motivation.
- Ajout d'une mutation métier `changeStatus`.
- Protection des valeurs obligatoires avec `Objects.requireNonNull`.
- Alignement Java/SQL :
  - `appliedAt` -> `applied_at`
  - `coverLetter` -> `cover_letter`

### `OfferModel`

- Structuration du constructeur métier avec titre, description, type, présence, ville, date limite et recruteur.
- Utilisation de relations lazy pour le recruteur et l'administrateur ayant modéré l'offre.
- Ajout des relations avec les compétences d'offre et les candidatures.
- Ajout d'une collection de compétences modifiable uniquement par l'entité.
- Retour des collections via des vues non modifiables.
- Ajout des méthodes :
  - `addSkill`
  - `removeSkill`
  - `moderate`
  - `isExpired`
  - `expireAtMidnight`
- Alignement Java/SQL :
  - `presenceType` -> `presence_type`
  - `createdAt` -> `created_at`
  - `moderatedAt` -> `moderated_at`
  - `moderationComment` -> `moderation_comment`
  - `moderatedBy` -> `moderated_by`

### `OfferSkillModel`

- Structuration de l'association obligatoire vers `OfferModel`.
- Structuration de l'association obligatoire vers `SkillModel`.
- Ajout d'un constructeur métier.
- Ajout d'une méthode `changeRequirement`.
- Alignement Java/SQL :
  - `required` -> `is_required`
  - `minLevel` -> `min_level`

### Hiérarchie utilisateur

- Ajout de `@Inheritance(strategy = InheritanceType.JOINED)` sur `UserModel`.
- Cette stratégie correspond aux sous-types `AdminModel`, `ParticipantModel` et `RecruiterModel`, qui utilisent une clé primaire partagée.

### Documentation mémoire

- Mise à jour de [ETAT.md](./../ETAT.md) pour indiquer que les entités JPA initiales existent désormais.
- Ajout de ce journal pour tracer les changements effectués.

## Validation

Une compilation Maven avec `mvn -DskipTests compile` a été lancée.

Le compilateur Java n'a signalé aucune erreur spécifique à l'implémentation de `CandidatureModel`, `OfferModel` ou `OfferSkillModel`.

La compilation échoue néanmoins sur des problèmes indépendants déjà présents dans le dépôt :

- un fichier nommé `UserModel copy.java` contient une seconde déclaration publique de `UserModel`;
- plusieurs appels à `ErrorResponse.builder()` sans builder disponible;
- des getters Lombok absents sur certaines entités/relations d'autres parties du modèle;
- le dépôt ne contient aucune migration Flyway alors que plusieurs entités JPA existent déjà.

## Points bloquants restants

1. Supprimer ou renommer `UserModel copy.java`.
2. Corriger `ErrorResponse` pour fournir les éléments attendus par `GlobalExceptionHandler`.
3. Rétablir les annotations Lombok nécessaires dans les entités concernées.
4. Créer les migrations Flyway correspondant à toutes les entités JPA.
5. Vérifier que les noms de colonnes, longueurs, enums, nullabilité et contraintes sont alignés avec les futures migrations.
6. Relancer `mvn -DskipTests compile`, puis les tests appropriés.
