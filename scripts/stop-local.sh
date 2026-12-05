#!/usr/bin/env bash
pkill -f 'target/.*-service-1.0.0.jar' ; pkill -f 'config-server-1.0.0.jar' ; pkill -f 'discovery-server-1.0.0.jar' ; pkill -f 'api-gateway-1.0.0.jar'
echo "Services arrêtés."
