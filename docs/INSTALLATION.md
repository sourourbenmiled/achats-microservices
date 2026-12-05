# Installations à faire

## 1. Logiciels obligatoires

| Outil | Version | Pourquoi | Vérification |
|---|---|---|---|
| **JDK** | 17 (Temurin / OpenJDK) | compilation et exécution (`java.version=17`) | `java -version` |
| **Maven** | 3.9+ | build multi-module | `mvn -v` (doit afficher Java 17) |
| **Docker Desktop** (Compose v2) | récent | MySQL, Axon Server, Zipkin, Prometheus, Grafana, SonarQube | `docker compose version` |
| **Git** | 2.40+ | gestion de versions | `git --version` |
| **IDE** | IntelliJ IDEA ou Spring Tool Suite | développement | **activer Lombok** : *Settings → Build → Compiler → Annotation Processors → Enable* |
| **Postman** | récent | tests API (importer `postman/achat-microservices.postman_collection.json`) | – |

Optionnels : Python 3 (servir le frontend en local), `curl`/`jq`, un navigateur récent.
Node.js n'est **pas** nécessaire : le frontend est en HTML/JS sans build.

Le MySQL local (XAMPP/WAMP) n'est pas requis : MySQL tourne dans Docker. Si vous préférez votre MySQL local, arrêtez
le conteneur `mysql`, gardez `MYSQL_PASSWORD` vide (défaut de la config) : les bases sont créées automatiquement
(`createDatabaseIfNotExist=true`).

## 2. Ports utilisés (à libérer)

`3306` MySQL · `8080` Gateway · `8081` stock · `8082` product · `8083` supplier · `8084` invoice · `8085` payment ·
`8761` Eureka · `8888` Config · `8024/8124` Axon · `9411` Zipkin · `9090` Prometheus · `3000` Grafana · `9000` Sonar · `8088` frontend (Docker) · `4200` frontend (local).

## 3. Mise en route

```bash
docker compose up -d            # attendre ~1 min (SonarQube est lent au premier démarrage)
docker compose ps               # mysql doit être "healthy"
mvn clean verify                # compile + tests + rapport JaCoCo
./scripts/start-local.sh        # démarre les 8 applications (logs dans ./logs)
```

Vérification : http://localhost:8761 doit lister `API-GATEWAY, STOCK-SERVICE, PRODUCT-SERVICE, SUPPLIER-SERVICE, INVOICE-SERVICE, PAYMENT-SERVICE`.

Sous Windows : lancez chaque module depuis l'IDE (ordre : `config-server`, `discovery-server`, microservices, `api-gateway`)
ou utilisez Git Bash / WSL pour `start-local.sh`.

Prometheus avec services hors Docker : `PROM_CONFIG=./monitoring/prometheus-local.yml docker compose up -d prometheus`
(sous PowerShell : `$env:PROM_CONFIG="./monitoring/prometheus-local.yml"`).

## 4. Dépannage (premier build)

| Symptôme | Cause probable | Solution |
|---|---|---|
| `cannot find symbol ... getXxx()` / `builder()` | Lombok non actif dans l'IDE | activer *Annotation Processing* ; `mvn clean verify` fonctionne sans réglage |
| `Could not locate PropertySource` / échec au démarrage d'un service | Config Server pas démarré | lancer `config-server` en premier (port 8888) |
| `Communications link failure` | MySQL non prêt / mauvais mot de passe | `docker compose ps` ; local : `MYSQL_PASSWORD=` (vide) ; Docker : `root` |
| `Access denied for user 'root'` avec MySQL local | mot de passe non vide | `export MYSQL_PASSWORD=votre_mdp` avant de lancer |
| `no such image axoniq/axonserver:4.6.11` | tag retiré | utiliser un tag existant (`axoniq/axonserver:latest`) dans `docker-compose.yml` |
| `UNAVAILABLE: io exception` dans payment-service | Axon Server non joignable | `docker compose up -d axon-server`, vérifier http://localhost:8024 |
| Swagger : services absents de la liste | service pas encore enregistré dans Eureka | attendre 30 s, rafraîchir |
| `401` sur toutes les requêtes | pas d'authentification | Postman : onglet *Authorization → Basic Auth* (`admin/admin123`) |
| Port déjà utilisé | autre processus | `lsof -i :8080` (ou `netstat -ano`) puis arrêter le processus |
| Échec `mvn` : dépendances introuvables | réseau/proxy | vérifier l'accès à repo.maven.apache.org |

Si une erreur de compilation subsiste (le code n'a pas pu être compilé lors de sa génération), copiez le message
exact : il s'agit en général d'un import ou d'une signature à ajuster dans un seul fichier.
