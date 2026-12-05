#!/usr/bin/env bash
# Lance les microservices en local (hors Docker) dans le bon ordre. Prérequis : docker compose up -d (MySQL, Axon, Zipkin...)
set -e
cd "$(dirname "$0")/.."
mvn -q -DskipTests package
mkdir -p logs
start() { # $1=module  $2=attente(s)
  echo ">> $1"; nohup java -jar "$1/target/$1-1.0.0.jar" "${@:3}" > "logs/$1${3:+-2}.log" 2>&1 &
  sleep "$2"
}
start config-server 15
start discovery-server 15
start stock-service 12
start product-service 12
start supplier-service 12
start invoice-service 12
start payment-service 12
start api-gateway 10
echo "Tout est lancé. Eureka : http://localhost:8761  |  Swagger : http://localhost:8080/swagger-ui.html"
echo "2e instance de stock-service (load balancing) : java -jar stock-service/target/stock-service-1.0.0.jar --server.port=8091"
