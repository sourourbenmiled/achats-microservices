# Achat – Architecture Microservices avec Spring Cloud

Migration du monolithe **achat** (Spring Boot 2.5 / MySQL) vers une architecture microservices :
**Config Server · Eureka · API Gateway · 5 microservices métier · Resilience4j · CQRS/Axon · Zipkin · Micrometer/Prometheus/Grafana · Swagger · SonarQube · Frontend**.

> **À lire d'abord – état de vérification.** Ce code a été écrit sans accès à Maven Central : il n'a donc **pas été compilé ni exécuté**
> dans l'environnement de génération. Ont été vérifiés : syntaxe Java (javac), XML des POM, YAML (sans clé dupliquée), JSON (Grafana, Postman),
> et le frontend (testé dans Chromium contre une fausse API). Le premier `mvn clean verify` chez vous est l'étape de validation :
> voir la section *Dépannage* de [docs/INSTALLATION.md](docs/INSTALLATION.md).

## Architecture

```
                         ┌──────────────┐        ┌──────────────────┐
   Navigateur ─────────► │   Frontend   │ ─/api─►│   API Gateway    │ :8080  (sécurité Basic, routage lb://, Swagger agrégé)
   Postman / curl ─────► │ nginx :8088  │        └───────┬──────────┘
                         └──────────────┘                │ lb:// (Eureka + Spring Cloud LoadBalancer)
        ┌──────────────┬───────────────┬─────────────────┼───────────────┬─────────────────┐
        ▼              ▼               ▼                 ▼               ▼
  stock-service  product-service  supplier-service  invoice-service  payment-service
     :8081          :8082            :8083             :8084            :8085
   stock_db       product_db       supplier_db       invoice_db       payment_db   ← 1 base MySQL par service
                    │  Feign + Resilience4j            │ Feign             │ CQRS + Event Sourcing (Axon)
                    └──► stock-service                 ├──► product, supplier, payment (taux de recouvrement)
                                                       └──────────────────────────────────────────────┐
                                                                                         Axon Server :8124 / 8024

  Config Server :8888 (config centralisée)   Eureka :8761 (registre)   Zipkin :9411 (traces)
  Prometheus :9090 ◄── /actuator/prometheus (Micrometer)  ──►  Grafana :3000      SonarQube :9000
```

| Monolithe `achat` | Devient | Remarque |
|---|---|---|
| Stock | **stock-service** | alertes planifiées (`@Scheduled`), endpoints de chaos |
| Produit, CategorieProduit | **product-service** | appelle stock-service (Feign), Resilience4j |
| Fournisseur, DetailFournisseur, SecteurActivite | **supplier-service** | |
| Facture, DetailFacture, Operateur | **invoice-service** | appelle product, supplier, payment (Feign) |
| Reglement | **payment-service** | **CQRS / Axon** |

Les relations JPA entre services sont remplacées par des **identifiants** (`idStock`, `idFournisseur`, `idProduit`, `idFacture`).

## Démarrage rapide

```bash
# 1) Infrastructure (MySQL, Axon Server, Zipkin, Prometheus, Grafana, SonarQube)
docker compose up -d

# 2) Build + tests
mvn clean verify

# 3) Microservices (ordre : config → eureka → services → gateway)
./scripts/start-local.sh            # ou lancer chaque module depuis l'IDE dans cet ordre

# 4) Frontend
cd frontend && python3 -m http.server 4200      # http://localhost:4200  (admin / admin123)
```

Tout dans Docker : `docker compose --profile apps up -d --build` (frontend sur http://localhost:8088).

| URL | Rôle |
|---|---|
| http://localhost:8080/swagger-ui.html | Swagger UI agrégé (liste déroulante : un service par entrée) |
| http://localhost:8761 | Eureka |
| http://localhost:8888/product-service/default | Config Server (config servie à product-service) |
| http://localhost:9411 | Zipkin |
| http://localhost:9090 / http://localhost:3000 | Prometheus / Grafana (admin/admin) |
| http://localhost:8024 | Axon Server (événements, processeurs) |
| http://localhost:9000 | SonarQube (admin/admin) |

Comptes Gateway : `admin / admin123` (tout) · `user / user123` (GET uniquement).

## Documentation

| Fichier | Contenu |
|---|---|
| [docs/INSTALLATION.md](docs/INSTALLATION.md) | Logiciels à installer, vérifications, dépannage |
| [docs/ETAPES.md](docs/ETAPES.md) | Étapes d'implémentation dans l'ordre (de zéro à la démo) |
| [docs/VALIDATION_ENONCE.md](docs/VALIDATION_ENONCE.md) | Chaque point de l'énoncé → fichier de code → comment le prouver |
| [docs/SCENARIOS_TEST.md](docs/SCENARIOS_TEST.md) | Scénarios de démo : résilience, load balancing, CQRS, Zipkin, Grafana |
| [docs/SONAR.md](docs/SONAR.md) | Qualité : SonarQube, JaCoCo, quality gate |
| [docs/GIT_JIRA.md](docs/GIT_JIRA.md) | Stratégie Git, workflow JIRA, backlog importable (`jira/backlog.csv`) |
| [docs/CONCEPTS_COURS.md](docs/CONCEPTS_COURS.md) | Questions/réponses pour maîtriser le code et les concepts à l'oral |

## Choix de module (cahier des charges d'équipe)

L'énoncé demande à chaque étudiant de choisir un module consistant. Cette base contient **tous** les modules ; répartition conseillée :
**(A)** stock + product + Resilience4j + load balancing · **(B)** payment-service CQRS/Axon · **(C)** supplier + invoice + Gateway/Config/Eureka · **(D)** DevOps : Docker, monitoring, Sonar, CI, frontend.
