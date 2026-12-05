#!/usr/bin/env bash
# Initialise le dépôt Git avec la stratégie de branches GitFlow simplifiée (voir docs/GIT_JIRA.md)
# Usage : ./scripts/git-init.sh https://github.com/<compte>/achat-microservices.git
set -e
cd "$(dirname "$0")/.."
git init -b main
git add .
git commit -m "chore(ACH-1): initial commit - squelette microservices Spring Cloud"
git branch develop
git checkout develop
if [ -n "$1" ]; then
  git remote add origin "$1"
  git push -u origin main develop
fi
echo "Branches : main (production) / develop (intégration). Créez ensuite : git checkout -b feature/ACH-<n>-<description>"
