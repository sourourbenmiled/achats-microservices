# Qualité du code : SonarQube + JaCoCo

## Lancer SonarQube
```bash
docker compose up -d sonarqube        # http://localhost:9000  (premier démarrage : 1 à 2 min)
```
1. Connexion `admin / admin` → changer le mot de passe.
2. *My Account → Security → Generate Tokens* (type *User token*) → copier le jeton.

## Analyser
```bash
mvn clean verify sonar:sonar -Dsonar.token=<JETON>
# SonarQube < 10 : utiliser -Dsonar.login=<JETON>
```
Le POM parent fournit : `sonar.projectKey=achat-microservices`, l'URL `http://localhost:9000`, le rapport JaCoCo
(`target/site/jacoco/jacoco.xml` par module) et les exclusions de couverture (entités, DTO, commandes/événements, config, `*Application`).

## Ce qui est déjà soigné dans le code (règles Sonar courantes)
* Injection **par constructeur** (pas de `@Autowired` sur champ) ; pas de `System.out` (logger SLF4J).
* Pas d'entité exposée sans validation (`@Valid`, contraintes Bean Validation) ; exceptions métier dédiées (pas de `null` renvoyé).
* Montants en `BigDecimal` ; `Optional.orElseThrow` au lieu de `get()` ; pas de `catch` vide.
* Tests unitaires Mockito + fixture Axon pour alimenter la couverture.

## Quality gate à viser
Bugs = 0 · Vulnérabilités = 0 · Security hotspots revus · Couverture du nouveau code ≥ 80 % · Duplication < 3 % · Maintainability **A**.
Si la couverture globale est basse : ajouter des tests sur les contrôleurs (`MockMvcBuilders.standaloneSetup`) et sur `ResilientStockGateway`.

## À connaître pour l'oral
* *Code smell* vs *bug* vs *vulnérabilité* vs *security hotspot* ; dette technique (temps de correction estimé).
* Quality Gate = conditions de réussite sur le **nouveau** code ; JaCoCo mesure, Sonar affiche.
* Les secrets en clair des fichiers de démo seraient signalés (hotspot) : à externaliser en production.
