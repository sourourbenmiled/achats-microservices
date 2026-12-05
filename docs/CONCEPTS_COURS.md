# Maîtriser le code et les concepts (préparation à l'oral)

Pour chaque notion : **la réponse courte**, puis **où la montrer dans le code**.

## Architecture
**Monolithe vs microservices ?** Monolithe = un seul déployable, une base ; simple mais couplé. Microservices = services autonomes, déployables et scalables séparément, une base chacun ; coût : réseau, cohérence, observabilité.
→ Montrer `achat` (1 `pom`, 1 base `achatdb`) vs 5 modules / 5 bases.

**Pourquoi une base par service ?** Autonomie et découplage (schéma libre, pas de jointure cachée). Conséquence : plus de `@ManyToOne` entre services, on garde un **identifiant** (`Produit.idStock`, `Facture.idFournisseur`) et on appelle l'autre service (Feign).

**Config Server ?** Externalise la configuration (un seul endroit, par service/profil, rechargeable). Le client lit `spring.config.import=configserver:…`. → `config-server/.../config/*.yml`, `application.yml` = partagé.

**Eureka ?** Registre de services : chaque instance s'enregistre (nom logique + IP/port) et envoie des *heartbeats* ; les clients résolvent un **nom** (`stock-service`) en instances. Self-preservation désactivée en dev pour retirer vite les instances mortes.

**API Gateway ?** Point d'entrée unique : routage (`Path=`, `lb://`), sécurité, CORS, agrégation Swagger. Évite d'exposer chaque service. Basée sur WebFlux (réactif/non bloquant).
→ `api-gateway.yml`, `SecurityConfig` (401 sans identifiants, 403 sans le bon rôle).

**Authentification vs autorisation ?** Authentification = qui es-tu (Basic) ; autorisation = que peux-tu faire (`hasRole`). Pour de la production : JWT/OAuth2 (Keycloak).

## Communication
**Synchrone vs asynchrone ?** Synchrone (REST/Feign) : réponse immédiate mais couplage temporel (si l'autre est down, on échoue → résilience). Asynchrone (messages/événements) : découplé ; c'est l'esprit d'Axon.

**RestTemplate vs OpenFeign ?** Feign = client **déclaratif** (une interface + annotations Spring MVC) ; moins de code, intégré à Eureka/LoadBalancer.
→ `StockClient` : `@FeignClient(name="stock-service")` + `@GetMapping("/stocks/{id}")`.

**Ribbon vs Spring Cloud LoadBalancer ?** Ribbon (Netflix) est en maintenance et retiré depuis Spring Cloud 2020 ; LoadBalancer le remplace (round-robin par défaut, côté **client**). Équilibrage côté client = le client choisit l'instance parmi la liste Eureka.
→ démo : 2 instances, `/products/resilience/load-balancing`.

## Résilience (Resilience4j)
**Pourquoi ?** Dans un système distribué, les pannes sont normales : on veut éviter les pannes en cascade et dégrader proprement.

| Pattern | Rôle | Config (product-service.yml) |
|---|---|---|
| **Retry** | réessaie un appel transitoire | 3 tentatives, 500 ms |
| **Rate Limiter** | protège contre le sur-appel | 5 req/s, `timeoutDuration: 0` (rejet immédiat) |
| **Circuit Breaker** | coupe les appels vers un service malade | fenêtre 10, ≥ 50 % d'échecs → OPEN 10 s → HALF_OPEN (3 essais) → CLOSED |
| **Fallback** | réponse de secours | `stockFallback(Long, Throwable)` |
| (Time Limiter / Bulkhead) | limite la durée / isole les ressources | non utilisés ici : timeout Feign 5 s à la place |

**États du circuit ?** CLOSED (normal, on compte) → OPEN (rejet immédiat `CallNotPermittedException`) → HALF_OPEN (quelques appels test) → CLOSED si succès, OPEN sinon.

**Ordre des annotations ?** Retry( CircuitBreaker( RateLimiter( TimeLimiter( Bulkhead( appel ))))). Le fallback est placé sur `@Retry` (la plus externe) pour ne s'exécuter qu'après les nouvelles tentatives ; sinon il « avalerait » l'échec et le Retry ne verrait jamais d'erreur.

**Pourquoi ignorer `FeignException.NotFound` ?** Une 404 est une réponse **métier** valide, pas une panne : elle ne doit ni être réessayée ni ouvrir le circuit (`ignoreExceptions`).

**Les 5 défaillances :** disponibilité (service arrêté), temps de réponse (timeout 5 s), réponse incorrecte (validation), réseau (URL erronée), dépendance externe (BDD). → `ResilientStockGateway`, `ResilientDatabaseProbe`, `ChaosController`.

**Piège classique :** annotations Resilience4j = AOP (proxy Spring) → un appel `this.methode()` dans la même classe **n'est pas intercepté**. D'où des composants séparés (`ResilientStockGateway`).

## Observabilité
**3 piliers :** métriques (Micrometer → Prometheus → Grafana), traces (Sleuth → Zipkin), logs (le pattern contient `[service,traceId,spanId]`).
**Micrometer ?** façade de métriques (comme SLF4J pour les logs) ; le registre Prometheus expose `/actuator/prometheus`. Prometheus **tire** (pull) les métriques à intervalle régulier.
**Trace / span ?** Une trace = parcours complet d'une requête (même `traceId`) ; un span = une étape (un service). Sleuth propage les en-têtes (`b3`) entre services.
**Quelques métriques :** `http_server_requests_seconds_*`, `jvm_memory_used_bytes`, `resilience4j_circuitbreaker_state`.

## CQRS & Event Sourcing (Axon)
**CQRS ?** Séparer le modèle d'**écriture** (commandes) du modèle de **lecture** (requêtes) : on optimise et on scale chacun séparément. Coût : cohérence à terme.
**Event Sourcing ?** On ne stocke pas l'état courant mais la **suite d'événements** ; l'état = rejeu des événements. Avantages : audit complet, replay, nouvelles projections.

| Élément Axon | Rôle | Code |
|---|---|---|
| Command | intention (peut être refusée) | `CreateReglementCommand` |
| `@TargetAggregateIdentifier` | route la commande vers le bon aggregate | champ `reglementId` |
| Aggregate | cohérence/règles métier | `ReglementAggregate` |
| `@CommandHandler` | décide et publie un événement via `AggregateLifecycle.apply` | constructeur + `handle(Cancel…)` |
| Event | fait passé, immuable | `ReglementCreatedEvent` |
| `@EventSourcingHandler` | applique l'événement à l'état | `on(...)` |
| `@EventHandler` | projection : met à jour le modèle de lecture | `ReglementProjection.on` |
| Query / `@QueryHandler` | lecture | `FindAllReglementsQuery` / `handle` |
| Gateways | `CommandGateway.send`, `QueryGateway.query` | contrôleurs REST |
| Axon Server | event store + routage commandes/événements/requêtes | conteneur Docker |
| Tracking processor + token | position de lecture des événements (en MySQL) | table `token_entry` |

**Flux :** `POST` → `CommandGateway` → aggregate valide → événement stocké dans Axon Server → projecteur met à jour `reglement_view` (MySQL) → `GET` → `QueryGateway` → `@QueryHandler`.
**Pourquoi l'aggregate a un constructeur vide ?** Axon le crée puis rejoue les événements pour reconstruire son état.
**Cohérence à terme ?** Le `GET` juste après le `POST` peut ne pas encore voir la ligne (processeur asynchrone) → c'est le prix de CQRS.
**Replay/Reset ?** Réinitialiser le token du processeur : `@ResetHandler` vide la projection, tous les événements sont rejoués → reconstruction (ou nouvelle projection) sans toucher aux événements.
**Pourquoi Jackson et pas XStream ?** XStream (défaut) est fragile avec Java 17 (accès réflexif) ; JSON est lisible dans la console Axon (`AxonConfig`).

## Code Spring/JPA à savoir expliquer
* **Injection par constructeur** (immutabilité, tests faciles) plutôt que `@Autowired` sur champ.
* `@Transactional` ; `open-in-view: false` (on évite de lire la base pendant le rendu JSON) → `FetchType.EAGER` assumé sur `secteurActivites`.
* `@Entity`, `@OneToOne(cascade=ALL)`, `@ManyToMany` ; **Bean Validation** (`@Valid`, `@NotBlank`) → 400 ; `@RestControllerAdvice` → 404/503 propres.
* `@PrePersist/@PreUpdate` pour les dates ; `BigDecimal` pour l'argent (jamais `float`).
* `@Scheduled(cron=…)` : méthode sans paramètre ni retour (`StockAlertScheduler`).
* **Profils & variables d'environnement** : `${MYSQL_HOST:localhost}` → même config en local et dans Docker.
* **Actuator** : `/actuator/health` (utilisé par Docker), `/actuator/prometheus`, `/actuator/circuitbreakers`.

## DevOps / qualité
* **Dockerfile multi-stage** : image de build (Maven) puis image d'exécution (JRE) légère.
* **docker-compose + profils** : `up -d` = infra seule ; `--profile apps` = tout ; `healthcheck` + `depends_on: service_healthy` = ordre de démarrage.
* **JaCoCo** mesure la couverture ; **SonarQube** agrège (bugs, vulnérabilités, code smells, dette, quality gate).
* **CI** : à chaque push → build, tests, Sonar ; sur `main`/`develop` → images Docker.
* **Tests** : unitaires Mockito (services), fixture Axon (aggregate, given/when/then), MockMvc possible pour les contrôleurs. Pyramide : beaucoup d'unitaires, peu de bout-en-bout.

## Questions pièges (avec réponse)
1. *Que se passe-t-il si Eureka tombe ?* Les clients gardent leur **cache** local du registre : les appels continuent, mais les nouvelles instances ne sont plus découvertes.
2. *Que se passe-t-il si le Config Server est down au démarrage d'un service ?* Le service échoue (import non optionnel) ; en production on met le Config Server en haute disponibilité, ou `optional:` + valeurs par défaut.
3. *Le Retry est-il toujours une bonne idée ?* Non : seulement pour des opérations **idempotentes** (un POST de paiement réessayé pourrait être exécuté deux fois).
4. *Pourquoi le Rate Limiter rejette avec `timeoutDuration: 0` ?* Pour échouer vite et déclencher le fallback plutôt que d'attendre un permis.
5. *Peut-on faire une transaction ACID entre deux services ?* Non ; on utilise des **sagas** (enchaînement d'événements + compensations) – Axon les supporte.
6. *Pourquoi `lb://stock-service` et pas `localhost:8081` ?* Pour que Gateway/Feign utilisent Eureka + LoadBalancer (multi-instances, pannes).
7. *Où est la sécurité ?* À la Gateway (périmètre) ; les services internes ne sont pas exposés directement en production (réseau Docker).
