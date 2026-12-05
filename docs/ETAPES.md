# Étapes d'implémentation (dans l'ordre)

Chaque étape indique **quoi faire**, **où c'est dans le code** et **comment vérifier**. Les numéros `ACH-n` correspondent au backlog JIRA (`jira/backlog.csv`).

## Phase 0 – Préparation (ACH-1..3)
1. Installer les outils ([INSTALLATION.md](INSTALLATION.md)).
2. Créer le dépôt Git et les branches `main` / `develop` : `./scripts/git-init.sh <url-du-dépôt>`.
3. Créer le projet JIRA (clé `ACH`), importer `jira/backlog.csv` ([GIT_JIRA.md](GIT_JIRA.md)).
4. Démarrer l'infrastructure : `docker compose up -d`.

## Phase 1 – Squelette Maven multi-module (ACH-4)
Un `pom.xml` parent (`packaging=pom`) hérite de `spring-boot-starter-parent 2.7.18`, importe les BOM **Spring Cloud 2021.0.9** et **Axon 4.9.3**,
et déclare les 8 modules + JaCoCo + plugin Sonar. Vérif : `mvn -q validate`.

> Pourquoi ces versions ? Spring Cloud 2021.0.x ⇔ Spring Boot 2.6/2.7. Le monolithe était en Boot 2.5.3 ; la montée en 2.7 est nécessaire pour Spring Cloud LoadBalancer, Sleuth/Zipkin et Axon récents.

## Phase 2 – Infrastructure Spring Cloud
### 2.1 Config Server (ACH-5) – `config-server`
* Dépendance `spring-cloud-config-server`, annotation `@EnableConfigServer`, profil `native`.
* Fichiers servis : `src/main/resources/config/{application,stock-service,product-service,...}.yml` (**application.yml = config partagée** : Eureka, actuator, Zipkin).
* Chaque client déclare seulement : `spring.application.name` + `spring.config.import=configserver:http://localhost:8888`.
* Vérif : `curl http://localhost:8888/product-service/default` renvoie le YAML (resilience4j, datasource…).
* Évolution : passer à un dépôt Git (bloc commenté dans `application.yml` du config-server).

### 2.2 Eureka Server (ACH-6) – `discovery-server`
* `@EnableEurekaServer`, `register-with-eureka=false`, `fetch-registry=false`.
* Les clients ont `spring-cloud-starter-netflix-eureka-client` ; l'URL vient de la config partagée.
* Vérif : http://localhost:8761.

### 2.3 API Gateway (ACH-7) – `api-gateway`
* Spring Cloud Gateway (WebFlux) : routes `lb://<service>` dans `config/api-gateway.yml` (`Path=/products/**` …).
* **Sécurité** (`SecurityConfig`) : HTTP Basic, rôle USER = GET, ADMIN = tout, Swagger/health publics, CORS.
* Swagger agrégé : `springdoc-openapi-webflux-ui` + routes `/<service>/v3/api-docs` réécrites vers `/v3/api-docs`.
* Vérif : `curl -u admin:admin123 http://localhost:8080/stocks`.

## Phase 3 – Microservices métier (ACH-8..12)
Même recette pour chaque service : entités JPA → repository → service (interface + impl) → contrôleur REST → exception handler → config YAML → tests.

| Service | Contenu clé |
|---|---|
| `stock-service` (ACH-8) | CRUD, `/stocks/status`, `StockAlertScheduler` (`@Scheduled`), `ChaosController` |
| `supplier-service` (ACH-9) | Fournisseur + DetailFournisseur (OneToOne) + SecteurActivite (ManyToMany) |
| `product-service` (ACH-10) | CRUD produit/catégorie, `idStock` (référence logique) |
| `invoice-service` (ACH-11) | Calcul des remises, opérateurs, taux de recouvrement |
| Règle commune | **une base par service** (`stock_db`, `product_db`…), aucune jointure entre services |

**Communication synchrone (ACH-13)** : interfaces `@FeignClient(name="stock-service")` (nom résolu par Eureka) –
`StockClient` (product), `ProductClient/SupplierClient/PaymentClient` (invoice). `@EnableFeignClients` dans `FeignConfig`.

## Phase 4 – Résilience (ACH-14..17) – `product-service`
1. Dépendances : `resilience4j-spring-boot2` + `spring-boot-starter-aop` + actuator.
2. `config/product-service.yml` : **Retry** (3 tentatives, 500 ms), **RateLimiter** (5/s), **CircuitBreaker** (fenêtre 10, seuil 50 %, 10 s ouvert, 3 appels en demi-ouvert).
3. `ResilientStockGateway` : annotations `@Retry @CircuitBreaker @RateLimiter` + **méthodes fallback** (`stockFallback`, `chaosFallback`).
4. Les 5 défaillances de l'énoncé → 5 scénarios (`ResilienceDemoController`) – voir [SCENARIOS_TEST.md](SCENARIOS_TEST.md).
5. Timeouts Feign : `readTimeout: 5000` (latence > 5 s = échec).

## Phase 5 – Load balancing (ACH-18)
Spring Cloud LoadBalancer (successeur de Ribbon) est fourni par `spring-cloud-starter-loadbalancer` ; Feign et la Gateway l'utilisent via `lb://`/nom de service.
Lancer 2 instances de `stock-service` (`--server.port=8091`) puis `/products/resilience/load-balancing` : le port alterne (round-robin).

## Phase 6 – CQRS + Axon (ACH-19..24) – `payment-service`
1. Axon Server dans Docker (`docker compose up -d axon-server`) ; `axon.axonserver.servers=localhost:8124`.
2. **Commandes** (`CreateReglementCommand`, `CancelReglementCommand`) avec `@TargetAggregateIdentifier`.
3. **Événements** (`ReglementCreatedEvent`, `ReglementCancelledEvent`).
4. **Aggregate** `ReglementAggregate` : `@CommandHandler` (règles métier) + `@EventSourcingHandler` (état).
5. **Modèle de lecture** MySQL `ReglementView` + **Projecteur** `ReglementProjection` : `@EventHandler` (met à jour) et **`@QueryHandler`** (répond).
6. **API REST** : `ReglementCommandController` (POST) et `ReglementQueryController` (GET) via `CommandGateway` / `QueryGateway`.
7. Tests : `ReglementAggregateTest` (fixture Axon given/when/then), `ReglementProjectionTest`.
8. Preuve : http://localhost:8024 → *Events* montre les événements ; MySQL `payment_db.reglement_view` la projection ; `token_entry` la position du processeur.

## Phase 7 – Observabilité (ACH-25..27)
* **Zipkin/Sleuth** : `spring-cloud-starter-sleuth` + `spring-cloud-sleuth-zipkin`, `probability: 1.0` (config partagée) → http://localhost:9411.
* **Micrometer + Prometheus** : `micrometer-registry-prometheus`, endpoint `/actuator/prometheus` ; `monitoring/prometheus.yml`.
* **Grafana** : datasource et dashboard *provisionnés* (`monitoring/grafana`) → http://localhost:3000 → dossier *Achat Microservices*.

## Phase 8 – Excellence (ACH-28..32)
* **Frontend** (`frontend/`) : SPA HTML/JS (connexion Basic, CRUD, règlements CQRS, démos de résilience), servie par nginx qui proxifie `/api` vers la Gateway.
* **SonarQube + JaCoCo** : [SONAR.md](SONAR.md). **CI** : `.github/workflows/ci.yml`. **Docker** : `Dockerfile` générique + `docker-compose.yml`.
* **Git/JIRA** : [GIT_JIRA.md](GIT_JIRA.md). **Postman** : `postman/`.

## Phase 9 – Livraison (ACH-33)
`mvn clean verify` vert → analyse Sonar (quality gate OK) → `docker compose --profile apps up -d --build` → démonstration
(scénarios) → tag `v1.0.0` sur `main`.
