# État du dépôt `odc-connect-backend`

Mis à jour le 2026-11-17 (analyse initiale du code reçu).

## Résumé

Le dépôt est un **squelette Spring Boot** généré (Initializr) avec l'infrastructure en place (Docker, profils, sécurité JWT,
Flyway, Testcontainers) mais **aucun code métier** : pas d'entité, de contrôleur, de service ni de migration.
L'architecture cible (couches `config / controller / dto / exception / mapper / model / repository / security / service`)
est documentée dans `docs/instruction/` mais **les dossiers n'existent pas encore** dans `src/main/java`.

## Deux états du dépôt rencontrés (2026-11-17)

- **Clone brut** (`ODC_connect.zip`, 2026-11-13) : package `com.stackMinds.odc_connect`, `pom.xml` minimal (`spring-boot-starter` +
  `starter-test`), `application.properties`, aucun Docker/Flyway/sécurité, pas de `.gitignore`, historique git `main`/`master` ("init").
- **État complété** (`odc-connect-backend.zip` + patch d'infrastructure) : package `com.stackminds.odc_connect`, `pom.xml` complet,
  Docker, profils, `SecurityConfig`. **C'est cet état que décrivent les sections ci-dessous.**

## Stack (vérifiée dans `pom.xml` de l'état complété)

- Java 21 · Spring Boot **4.1.2** (parent) · Maven, groupe `com.stackminds`, artefact `odc-connect`, version `0.0.1-SNAPSHOT`.
- Starters : `webmvc`, `data-jpa`, `flyway` (+ `flyway-database-postgresql`), `security`, `security-oauth2-resource-server`,
  `validation`, `actuator`, `mail` ; `devtools` (runtime, optionnel), `postgresql` (runtime), `lombok` (optionnel).
- Tests : starters `*-test` correspondants, `spring-boot-testcontainers`, `testcontainers-junit-jupiter`,
  `testcontainers-postgresql`.
- Lombok déclaré comme processeur d'annotations **explicitement** dans `maven-compiler-plugin` (compile et testCompile).

## Code existant

| Fichier | Rôle |
|---|---|
| `OdcConnectApplication` | `@SpringBootApplication`, point d'entrée |
| `config/SecurityConfig` | Chaîne de filtres : CSRF désactivé, sessions `STATELESS`, `/actuator/health/**` et `/actuator/info` publics, `anyRequest().authenticated()`, `oauth2ResourceServer().jwt()` avec réglages par défaut |
| `test/.../TestcontainersConfiguration` | Conteneur `postgres:17` en `@ServiceConnection` |
| `test/.../TestOdcConnectApplication` | Lancement de l'app avec le conteneur de test |
| `test/.../OdcConnectApplicationTests` | `contextLoads` (`@SpringBootTest` + Testcontainers) — **seul test**, exige Docker, pas encore taggé `integration` |

## Configuration

- `application.yaml` : nom `odc-connect`, `open-in-view: false`, `ddl-auto: validate` (schéma = Flyway), `jwk-set-uri` =
  `${JWT_JWK_SET_URI:http://localhost:8081/realms/odc/protocol/openid-connect/certs}`, arrêt `graceful`, Actuator
  `health,info` avec probes.
- `application-dev.yaml` : datasource `localhost:5432/odc`, user `odc`, mot de passe `${DB_PASSWORD:change-me}`, `show-sql`,
  health détaillé, logs `com.stackminds` en DEBUG.
- `application-prod.yaml` : tout par variables d'environnement, `JWT_JWK_SET_URI` **sans défaut** (échec volontaire si absent),
  `show-sql: false`, health sans détails, logs INFO.
- `.env.example` : `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_JWK_SET_URI`.

## Docker

- `docker-compose.yml` : service `db` (postgres:17, port lié à `127.0.0.1:5432`, volume `pgdata`, healthcheck) pour les
  profils `dev` et `prod` ; `app` (profil `dev`, `Dockerfile.dev`, `mvn spring-boot:run`, `./src` monté en volume, cache
  `m2`) ; `app-prod` (profil `prod`, `Dockerfile`, exige `JWT_JWK_SET_URI`). Port `8080`.
- `Dockerfile` : build Maven 3.9.9 / Temurin 21, image d'exécution `eclipse-temurin:21-jre`, utilisateur non-root `app`
  (uid 1001), `HEALTHCHECK` sur `/actuator/health`, `-XX:MaxRAMPercentage=75`.

## Absent (à créer au fil des fonctionnalités)

- Dossiers `controller/ dto/ exception/ mapper/ model/ repository/ security/ service/` ; `GlobalExceptionHandler` / `ErrorCode`.
- `src/main/resources/db/migration/` (donc aucun schéma) ; `db/seed/dev/`.
- CORS ; `@EnableMethodSecurity` ; conversion des rôles du JWT ; configuration `spring.mail.*` ; documentation OpenAPI.
- Outils de qualité (Spotless/Checkstyle, Sonar, ArchUnit), CI (`.github/` absent).
- `.mvn/wrapper/` absent de l'archive reçue → `./mvnw` ne démarre pas tel quel (voir `PIEGES.md`).

## Docs

`docs/instruction/` (5 fichiers), `CLAUDE.md` racine, et **11 `CLAUDE.md` de couche** (model, repository, dto, mapper, service,
controller, exception, security, config, tests, `db/`) adaptés depuis `app-service` (NestJS, architecture hexagonale) vers
Spring Boot en couches. Décisions 0001 à 0004 et journal du 2026-11-17 : voir `decisions/` et `journal/`.

## Prochaines étapes suggérées

1. Restaurer `.mvn/wrapper/` et vérifier `./mvnw -v`.
2. Créer les dossiers de couches et `exception/` (`BusinessException`, `ErrorCode`, `GlobalExceptionHandler`).
3. Ajouter `security/JwtAuthConverter` (rôles de l'IdP) et décider du format des rôles (voir `PIEGES.md`).
4. Première fonctionnalité de bout en bout (migration → model → … → tests) pour valider la checklist.
5. Tagger `OdcConnectApplicationTests` `@Tag("integration")`.

## Mise à jour 2026-12-20 — entités `model/` (branche `Latifatou`)

- Le chef d'équipe a poussé un premier jet de toutes les entités (`*Model`, commit `398a049`). Suffixe `Model` = choix d'équipe.
- `SkillModel`, `ParticipantModel`, `ParticipantSkillModel` mis aux normes de `model/CLAUDE.md` : champs `camelCase` +
  `@Column(name = "snake_case")`, plus de `@Setter`, constructeurs + méthodes métier (`addSkill`, `removeSkill`,
  `updateProfile`, `changeCv`, `changeProficiency`, `rename`…), `publicId` UUID et `equals/hashCode` dessus (Skill,
  ParticipantSkill), `Instant` pour les dates, collection exposée en lecture seule. Niveau de compétence borné à 1..5 (hypothèse).
  `ParticipantModel.candidatures` (`@OneToMany` inverse) retiré : préférer une requête du repository de candidatures.
- Première migration : `db/migration/V2__create_skills_and_participants.sql` (skills, participants, participant_skills).
  **Suppose une `V1` qui crée `users`** (pas encore écrite).
- Les autres entités (User, Recruiter, Admin, Offer, Candidature, Role, Permission…) restent au format du premier jet
  (setters, champs `snake_case` en Java, `LocalDateTime`, pas de migration).

## Mise à jour 2026-12-27 — couches Participant et Skill (branche `Latifatou`)

- Style d'équipe suivi (comme Recruiter) : DTO en classes Lombok, `id` exposé, `ResourceNotFoundException` /
  `DuplicateResourceException`.
- `/api/skills` : CRUD du référentiel (nom unique sans tenir compte de la casse ; suppression refusée si un participant l'utilise).
- `/api/participants` : inscription (e-mail, téléphone et matricule uniques, mot de passe BCrypt), liste, détail, mise à
  jour du profil, suppression ; `PUT|DELETE /api/participants/{id}/skills/{skillId}` (ajout ou mise à jour, max 15).
- `UserModel copy.java` supprimé (copie identique de `UserModel.java`) : **le projet compile de nouveau** (`mvn compile`).
- Test unitaire `ParticipantServiceTest` (4 tests, OK). Aucun test d'intégration : Docker indisponible et pas de migration `V1` (users).
- Pas encore branchable depuis le front : toutes les routes exigent un JWT (aucun IdP), pas de CORS, pas de migration `users`.
