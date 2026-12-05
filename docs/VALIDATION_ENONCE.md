# Validation point par point de l'énoncé (DS Architecture des composants – GL5)

Légende : ✅ implémenté et décrit · 🧪 preuve = commande/URL à montrer au correcteur.

## 1. Déployer une architecture microservices avec Spring Cloud
| Exigence | Statut | Où dans le code | 🧪 Preuve |
|---|---|---|---|
| Config Server : gestion centralisée des configurations | ✅ | `config-server/` (`@EnableConfigServer`), `src/main/resources/config/*.yml` | `curl localhost:8888/product-service/default` |
| Eureka Server : découverte et enregistrement dynamique | ✅ | `discovery-server/` (`@EnableEurekaServer`) ; clients : `eureka.client.service-url` (config partagée) | http://localhost:8761 liste les 6 clients |
| Microservices : services métiers autonomes et modulaires | ✅ | `stock-`, `product-`, `supplier-`, `invoice-`, `payment-service` | chaque service démarre seul, a sa BDD et son port |
| API Gateway : routage et sécurité | ✅ | `api-gateway/` : routes `config/api-gateway.yml`, `SecurityConfig` (Basic, rôles) | `curl localhost:8080/stocks` → 401 ; avec `-u admin:admin123` → 200 ; `-u user:user123 -X POST` → 403 |

## 2. Outils et technologies
| Exigence | Statut | Où / preuve |
|---|---|---|
| Spring Boot, Spring Cloud, Eureka | ✅ | POM parent (Boot 2.7.18, Cloud 2021.0.9) |
| MySQL | ✅ | `docker-compose.yml` + `docker/mysql/init.sql` ; une base par service |
| Postman | ✅ | `postman/achat-microservices.postman_collection.json` (6 dossiers) |
| Swagger | ✅ | `springdoc` dans chaque service (`OpenApiConfig`) + agrégation Gateway : http://localhost:8080/swagger-ui.html |
| Zipkin (traçabilité) | ✅ | Sleuth + `spring-cloud-sleuth-zipkin` ; http://localhost:9411 → *Run Query* après un appel `POST /invoices` (trace gateway → invoice → supplier → product) |
| Micrometer (métriques) | ✅ | `micrometer-registry-prometheus` ; `curl localhost:8082/actuator/prometheus` |

## 3. Communication entre microservices
| Exigence | Statut | Où / preuve |
|---|---|---|
| Synchrone REST via RestTemplate ou **@FeignClient** | ✅ | `product-service/.../clients/StockClient`, `invoice-service/.../clients/*Client` ; `PUT /products/1/stock/1` appelle stock-service |
| **Base de données indépendante** par microservice | ✅ | `stock_db`, `product_db`, `supplier_db`, `invoice_db`, `payment_db` ; **aucune** FK inter-services (IDs logiques) |

## 4. Résilience et surveillance
| Exigence | Statut | Où / preuve |
|---|---|---|
| Resilience4j dans **product-service.yml** | ✅ | `config-server/src/main/resources/config/product-service.yml` |
| Retry : 3 fois, pause 500 ms | ✅ | `resilience4j.retry.configs.default` (`maxAttempts: 3`, `waitDuration: 500ms`) |
| Rate Limiter : 5 requêtes/s | ✅ | `resilience4j.ratelimiter` (`limitForPeriod: 5`, `limitRefreshPeriod: 1s`) |
| Circuit Breaker : coupe en cas d'échecs persistants | ✅ | `resilience4j.circuitbreaker` (fenêtre 10, 50 %, open 10 s, half-open 3) ; `GET /actuator/circuitbreakers` |
| **Méthode Fallback** | ✅ | `ResilientStockGateway.stockFallback / chaosFallback`, `ResilientDatabaseProbe.countFallback` |
| Surveillance Micrometer + **Prometheus** | ✅ | `/actuator/prometheus`, `monitoring/prometheus.yml` → http://localhost:9090/targets |
| Visualisation **Grafana** | ✅ | `monitoring/grafana/` (datasource + dashboard auto-chargés) → http://localhost:3000 |

### Types de défaillances à gérer
| Défaillance | Scénario (endpoint) | Mécanisme |
|---|---|---|
| 1. Disponibilité (service inactif) | `/products/resilience/availability/{id}` après arrêt de stock-service | Retry → CircuitBreaker → fallback `degraded=true` |
| 2. Temps de réponse > 5 s | `/products/resilience/slow` (stock `/stocks/chaos/slow` dort 6 s) | `feign.readTimeout=5000` + `slowCallDurationThreshold: 5s` + fallback |
| 3. Réponses incorrectes | `/products/resilience/corrupt` | `validate()` → `InvalidResponseException` → fallback |
| 4. Erreurs réseau (URL mal configurée) | `/products/resilience/network/{id}` (`BadUrlStockClient`, hôte inexistant) | `UnknownHostException` → fallback |
| 5. Dépendance externe (BDD inaccessible) | `/products/resilience/database` après `docker stop mysql` | Hikari timeout 3 s → fallback (`ResilientDatabaseProbe`) |

## 5. Équilibrage de charge (Ribbon / OpenFeign / **Spring Cloud LoadBalancer**)
| Exigence | Statut | Où / preuve |
|---|---|---|
| Intégrer l'un des trois | ✅ | OpenFeign + Spring Cloud LoadBalancer (Ribbon est abandonné depuis Spring Cloud 2020) |
| Tester l'équilibrage entre instances | ✅ | 2 instances de stock-service ; `/products/resilience/load-balancing?calls=6` → ports alternés ; Eureka montre 2 instances |

## 6. CQRS et Axon avec MySQL
| Exigence | Statut | Où / preuve |
|---|---|---|
| Comprendre/appliquer CQRS | ✅ | séparation `ReglementCommandController` (POST) / `ReglementQueryController` (GET) ; modèles d'écriture (événements) et de lecture (MySQL) distincts |
| Axon : commandes, événements, agrégats | ✅ | `commands/`, `events/`, `aggregate/ReglementAggregate` |
| **Axon Server dans un conteneur Docker** | ✅ | service `axon-server` du `docker-compose.yml` (8024/8124) |
| 1. Configurer Axon et MySQL | ✅ | `payment-service.yml` (`axon.axonserver.servers`, datasource), `@EntityScan` (token store JPA), `AxonConfig` |
| 2. Commandes, Événements, Modèles | ✅ | packages `commands`, `events`, `readmodel` |
| 3. Aggregate pour la logique métier | ✅ | `ReglementAggregate` (`@CommandHandler`, `@EventSourcingHandler`) |
| 4. Projecteur avec **@QueryHandler** | ✅ | `projection/ReglementProjection` (`@EventHandler`, `@QueryHandler`, `@ResetHandler`) |
| 5. API REST commandes et requêtes | ✅ | `POST /payments`, `POST /payments/{id}/cancel` ; `GET /payments`, `/{id}`, `/invoice/{id}`, `/revenue` |
| 6. Tester et valider | ✅ | `ReglementAggregateTest`, `ReglementProjectionTest` ; scénario CQRS dans [SCENARIOS_TEST.md](SCENARIOS_TEST.md) |

## 7. Points supplémentaires / excellence
| Exigence | Statut | Où |
|---|---|---|
| FrontEnd | ✅ | `frontend/` (SPA, nginx, proxy `/api`) |
| Sonar | ✅ | `docker-compose.yml` (SonarQube), POM (JaCoCo + sonar-maven-plugin), `docs/SONAR.md` |
| Maîtrise du code et des concepts du cours | ✅ | code commenté + [CONCEPTS_COURS.md](CONCEPTS_COURS.md) (questions d'oral) |
| Git / JIRA | ✅ | [GIT_JIRA.md](GIT_JIRA.md), `jira/backlog.csv`, hook `commit-msg`, modèle de PR, CI GitHub Actions |
| Grille d'évaluation (Classroom) | ⚠ | non fournie : adaptez cette matrice à la grille de votre équipe |

## Limites et choix à connaître (à annoncer au correcteur)
* Le taux de recouvrement additionne les règlements non annulés ; il ne retire pas ceux d'une facture annulée (pas de jointure inter-services).
* Cohérence **à terme** côté lecture CQRS : un `GET` immédiatement après un `POST` peut précéder la projection (quelques ms).
* Pas de transaction distribuée/saga entre services (hors périmètre de l'énoncé).
* Une seule instance MySQL, **plusieurs bases** : en production, un serveur par service.
* Les secrets (mots de passe) sont en clair dans les fichiers de démo : à externaliser (variables d'environnement, Vault).
* Le code n'a pas été compilé lors de sa génération (voir README).
