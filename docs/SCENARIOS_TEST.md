# Scénarios de démonstration

Variables : `A="-u admin:admin123"` et `GW=http://localhost:8080`.

## 0. Jeu de données
```bash
curl $A -H 'Content-Type: application/json' -X POST $GW/stocks     -d '{"libelleStock":"Stock principal","qte":50,"qteMin":10}'
curl $A -H 'Content-Type: application/json' -X POST $GW/categories -d '{"codeCategorie":"INFO","libelleCategorie":"Informatique"}'
curl $A -H 'Content-Type: application/json' -X POST $GW/products   -d '{"codeProduit":"P001","libelleProduit":"Clavier","prix":25.5,"categorieProduit":{"idCategorieProduit":1}}'
curl $A -H 'Content-Type: application/json' -X POST $GW/suppliers  -d '{"code":"F001","libelle":"Tunisie Info","categorieFournisseur":"CONVENTIONNE"}'
curl $A -H 'Content-Type: application/json' -X POST $GW/invoices   -d '{"idFournisseur":1,"detailsFacture":[{"idProduit":1,"qteCommandee":4,"pourcentageRemise":10}]}'
```
Attendu pour la facture : `montantFacture = 4 × 25,5 − 10 % = 91.800`, `montantRemise = 10.200`.

## 1. Sécurité de la Gateway
```bash
curl -i $GW/stocks                       # 401
curl -i -u user:user123 $GW/stocks       # 200
curl -i -u user:user123 -X POST $GW/stocks -H 'Content-Type: application/json' -d '{}'   # 403
```

## 2. Résilience (product-service) – ouvrir en parallèle Grafana (dashboard *Achat*) et `…/actuator/circuitbreakers`
> Les scénarios 1 à 4 partagent l'instance `stockService` : après plusieurs échecs, le circuit s'ouvre 10 s et **tous** renvoient le fallback
> (`CallNotPermittedException`). Attendez 10–15 s entre deux scénarios.

| # | Action | Résultat attendu |
|---|---|---|
| 1 Disponibilité | arrêter stock-service ; `curl $A $GW/products/resilience/availability/1` | ≈ 1 s (3 essais × 500 ms), `{"degraded":true,"reason":"…"}` ; log `Fallback stock(1)` ; après ~5 échecs : `CallNotPermittedException` immédiat (circuit **OPEN**) ; redémarrer le service → après 10 s état **HALF_OPEN** puis **CLOSED** |
| 2 Temps de réponse | `curl $A $GW/products/resilience/slow` | ≈ 15–16 s (3 × timeout 5 s + pauses), fallback `SocketTimeoutException` (ou `RetryableException`) ; appels comptés « slow » |
| 3 Réponse incorrecte | `curl $A $GW/products/resilience/corrupt` | fallback `InvalidResponseException` (qte = −999 refusée) |
| 4 Erreur réseau | `curl $A $GW/products/resilience/network/1` | fallback `RetryableException`/`UnknownHostException` (URL `stock-servic3-typo`) |
| 5 Dépendance externe | `docker stop mysql` ; `curl $A $GW/products/resilience/database` | ≈ 10 s (Hikari 3 s × 3), `{"source":"fallback",…}` au lieu d'une erreur 500 ; `docker start mysql` |
| Rate Limiter | stock-service **démarré** : `for i in $(seq 1 12); do curl -s $A $GW/products/resilience/availability/1 & done; wait` | les 5 premiers `degraded:false`, les suivants `degraded:true` avec `RequestNotPermitted` |
| Statut | `curl localhost:8082/actuator/health` ; `…/actuator/retries` ; `…/actuator/ratelimiters` | états des instances Resilience4j |

Les exceptions exactes dépendent de l'OS/JDK : montrez surtout le **comportement** (fallback, ouverture du circuit, reprise).

## 3. Équilibrage de charge
```bash
java -jar stock-service/target/stock-service-1.0.0.jar --server.port=8091   # 2e instance
# (Docker : docker compose --profile apps up -d --scale stock-service=2)
curl $A "$GW/products/resilience/load-balancing?calls=6"
```
Attendu : la liste alterne entre deux ports (`8081`, `8091`) ; Eureka affiche `STOCK-SERVICE` avec 2 instances.
Arrêtez une instance : les appels suivants vont tous vers l'autre.

## 4. CQRS / Axon
```bash
curl $A -H 'Content-Type: application/json' -X POST $GW/payments -d '{"idFacture":1,"montantPaye":50,"montantRestant":41.8}'   # 201 {"reglementId":"…"}
curl $A $GW/payments                                   # modèle de lecture (MySQL)
curl $A "$GW/payments/revenue?startDate=2026-01-01&endDate=2026-12-31"          # 50
curl $A "$GW/invoices/recovery-rate?startDate=2026-01-01&endDate=2026-12-31"    # 54.47  (50 / 91.8)
curl $A -X POST "$GW/payments/<ID>/cancel?reason=erreur"
curl $A -H 'Content-Type: application/json' -X POST $GW/payments -d '{"idFacture":1,"montantPaye":-5,"montantRestant":0}'   # 400
```
À montrer : Axon Server http://localhost:8024 → *Search* : événements `ReglementCreatedEvent` puis `ReglementCancelledEvent` ;
*Processors* : `reglement-projection` (tracking) ; MySQL : `payment_db.reglement_view`, `token_entry`.
**Replay** : dans *Processors*, *Reset* sur `reglement-projection` → la table `reglement_view` est vidée (`@ResetHandler`) puis reconstruite depuis les événements (event sourcing).

## 5. Traçabilité (Zipkin)
Après la création de facture : http://localhost:9411 → *Run Query* → une trace `api-gateway → invoice-service → supplier-service / product-service`.

## 6. Métriques
* http://localhost:9090/targets : toutes les cibles **UP**.
* Requêtes : `resilience4j_circuitbreaker_state{state="open"}`, `rate(http_server_requests_seconds_count[1m])`.
* Grafana (admin/admin) → *Achat – Vue d'ensemble microservices*.

## 7. Tests automatisés
```bash
mvn clean verify                       # tous les tests + couverture (target/site/jacoco/index.html par module)
mvn -pl payment-service test           # un seul module
```
