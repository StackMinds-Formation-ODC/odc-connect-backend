# État du dépôt `odc-connect-backend`

Mis à jour le 2026-11-17 (analyse initiale du code reçu).

## Mise à jour du 2026-12-27

Le code métier existe (les sections plus bas, du 2026-11-17, sont périmées). Ajouté ce jour : migration `V1__create_schema.sql`,
connexion par jeton et rôles (décision 0005), premier administrateur, CORS, statut de compte `REJECTED` avec motif. Le
tableau de bord administrateur du front lit et valide les participants via l'API. Un participant validé se connecte via
l'API et lit son profil (`GET /api/participants/me`), en lecture seule. Reste en démonstration côté front : inscription,
OTP, offres et candidatures. Les écrans Entreprises, Offres et Candidatures n'existent pas.

Ajouté aussi : table `vivier` (migration `V2`) et seed de démo `db/seed/dev/R__010_seed_vivier.sql` (1000 numéros,
rejoué à chaque démarrage en dev). Inscription participant réservée au vivier, un numéro par compte (indicatif 226 retiré),
colonnes renommées en français (`V3`). En prod le vivier est vide. Voir décision 0006.

Seed `R__020_seed_participants.sql` : 25 participants fictifs avec compte (mot de passe de dev `participant123`). Écart
assumé avec `seeder-gestion.md` § 5 (« pas de comptes en base »), périmé depuis la décision 0005.
Seed `R__030_seed_partenaires.sql` : les 7 entreprises partenaires, en comptes recruteurs validés (contacts fictifs).

Inscription participant branchée sur l'API avec code OTP (décision 0007) : ce n'est plus une démonstration. Restent
simulés côté front : récupération de mot de passe, offres et candidatures.

**Profil participant** (décision 0008) : le participant complète son profil (informations, photo, CV,
compétences, expériences, formations, projets, langues) via `/api/participants/me/...`.

**Code en anglais** (décision 0009, migrations `V7` à `V9`) : tables et colonnes renommées en anglais, ce qui périme
les noms français cités plus haut. Français réservé à l'affichage.

## Mise à jour du 2026-12-28

Types d'offre revenus à `CDD`, `CDI`, `STAGE`, `FREELANCE` (`V10`). **Affiche d'offre** : colonne `offers.poster_url`
(`V11`), `PUT`/`GET`/`DELETE /api/offers/{id}/poster` (JPG, PNG, WEBP, 5 Mo), réservées aux administrateurs comme le
reste de `/api/offers`. Changer l'affiche renvoie l'offre en modération. Sans affiche, le front montre
`images/offers/default.svg`.
Seed `R__030` : 5 entreprises fictives ajoutées aux 7 partenaires. **Les offres freelance sont réservées à Orange
Digital Center** (`OfferService`, reconnu par le nom de l'entreprise).

**Comptes entreprise** (décision 0010, `V12`) : créés par l'admin (écran « Entreprises »), mot de passe par défaut à
changer à la première connexion, page `/entreprise/connexion`.

**Espace entreprise** (décision 0011) : une seule page, `/entreprise`. Validation des offres sur `/admin/offres` ;
les participants voient les offres publiées via l'API.

**Candidatures** (décision 0012) : un participant au profil rempli à 50 % postule, suit ses candidatures ; l'entreprise
consulte le profil de ses seuls candidats et répond, sur la page `/entreprise/candidatures/:id` (CV affiché dans la page). Elle filtre les présélectionnés et les convoque à un entretien.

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

**Référentiel des compétences** (`V13`) : 34 compétences classées par catégorie. Le formulaire d'offre les propose en
cases à cocher ; les compétences sans catégorie (saisie libre des participants) n'y apparaissent pas.

## Mise à jour du 2026-12-28 : comptes sans validation

L’administration ne valide plus les inscriptions : actions « Détail » et « Révoquer » (ou « Rétablir »), plus de colonne
statut. Schéma en V14. Voir la décision 0013.

Liste des participants paginée côté serveur : `GET /api/participants?page=0&size=20&search=` renvoie
`{content, page, size, totalElements, totalPages}` (taille plafonnée à 100, tri par inscription), et les compteurs viennent
de `GET /api/participants/stats`. Les deux sont réservés à l'administrateur.
L'administration a une page Candidatures (`/admin/candidatures`, consultation seule), servie par
`GET /api/applications?page=&size=&search=&status=` (mêmes règles de pagination).

**Listes paginées** (2026-12-28) : toutes les routes qui renvoient une liste répondent par pages de 20,
`{content, page, size, totalElements, totalPages}` (`?page=&size=`, plafond 100, tri imposé par le serveur, voir
`service/Paging`). Ce n'est plus un tableau JSON. Les filtres et recherches se font côté serveur. Compteurs :
`GET /api/recruiters/me/offers/stats` et `GET /api/participants/me/applications/stats`. Les listes imbriquées dans un
DTO (profil d'un candidat) restent complètes.

**Retrait d'une offre** (2026-12-28) : `POST /api/offers/{id}/unpublish` (administrateur) remet une offre publiée et non
expirée en attente de validation. `OfferExpiryService` passe en `EXPIRED` les offres publiées dont la date limite est
dépassée, à minuit et au démarrage ; la date limite est incluse.

**Compte administrateur** (2026-12-28, `V15`) : `admins.first_name` et `admins.last_name`. `GET`/`PUT /api/admins/me`
(nom, e-mail, téléphone) ; le mot de passe passe par `POST /api/auth/password`. `AdminBootstrap` ne crée le premier
administrateur que si la base n'en a aucun, pour ne pas recréer le compte de départ quand son e-mail a changé.

**Envoi des SMS** (2026-12-28, décision 0014) : `IkoddiSmsSender`, actif avec `odc.sms.provider=ikoddi`, une clé
d'API et l'identifiant d'organisation. Sans cela, rien ne change. Testé contre un serveur simulé seulement : aucun SMS
réel n'a été envoyé par l'application.

**Statistiques et À propos** (2026-12-28) : `GET /api/statistics` (administrateur) renvoie les comptages du vivier, des
inscriptions, des offres, des candidatures et des compétences (`StatisticsService`). Pages `/admin/statistiques` et
`/admin/a-propos` ; les graphiques sont des composants maison (`pie-chart`, `line-chart`, `radar-chart`, `bar-list`),
sans bibliothèque. Le bilan s'exporte en CSV (`utils/statistics-report.ts`) ou en PDF par l'impression du navigateur.

**Version** (2026-12-28, décision 0015) : `GET /api/version` (administrateur) renvoie la version du `pom.xml` ; la page
« À propos » l'affiche avec celle du `package.json` du front. Version courante : 3.2.0.

**Vivier sur le tableau de bord** (2026-12-28) : carte « Numéros du vivier » (inscrits, pas encore), lue dans
`GET /api/statistics`.

**Matricule ODC retiré** (2026-12-28, décision 0016, `V17`).

**Version 2.0.0** (2026-12-29) : mention de confidentialité sous les formulaires du participant et de l'entreprise,
pages `/participant/contact` et `/entreprise/contact`, résiliation de compte et annulation de candidature
(décision 0017).

**Import du vivier** (2026-12-29, décision 0018) : bouton « Importer Excel » sur le tableau de bord. Version 3.0.0.

**Version 3.1.0** (2026-12-29, décision 0017) : on peut se réinscrire avec le numéro d'un compte résilié (`V18`) ; la
mention de confidentialité devient une case obligatoire, limitée à la création du compte et au profil incomplet.

**Version 3.1.1** (2026-12-29) : liens « À propos » et « Contact » retirés du haut de la page d'accueil ; les
sections restent sur la page.

**Version 3.1.2** (2026-12-29) : photo retirée de l'en-tête de l'espace participant ; elle reste dans le menu latéral.

**Version 3.2.0** (2026-12-29) : le code OTP d'inscription est valable 5 min au lieu de 10 (RG01 du cahier des
charges). Pas encore déployé en production.
