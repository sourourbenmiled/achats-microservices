# Git & JIRA

## 1. Stratégie de branches (GitFlow simplifié)
```
main      ●────────────────────●─────────────● (tags v1.0.0, v1.1.0)   ← toujours livrable
           \                  /             /
develop     ●──●──●──●──●──●──●──●──●──●──●                              ← intégration continue
             \    /  \     /
feature/ACH-14-retry   feature/ACH-30-frontend                           ← 1 branche = 1 ticket JIRA
```
| Branche | Rôle | Règle |
|---|---|---|
| `main` | production | merge depuis `develop`/`hotfix` uniquement, via PR, tag de version |
| `develop` | intégration | merge des `feature/*` via Pull Request + CI verte |
| `feature/ACH-<n>-<court-titre>` | un ticket | créée depuis `develop`, supprimée après merge |
| `hotfix/ACH-<n>-…` | correctif urgent | depuis `main`, mergé dans `main` **et** `develop` |

Mise en place : `./scripts/git-init.sh <url>` puis `git config core.hooksPath scripts/git-hooks`.
Protection de branches sur GitHub : *Settings → Branches* → `main` et `develop` : PR obligatoire, 1 approbation, status check `build` requis.

## 2. Convention de commits (Conventional Commits + clé JIRA)
`<type>(ACH-<n>): <description à l'impératif>` – types : `feat fix docs style refactor test chore ci build perf`.
```
feat(ACH-21): ajouter le circuit breaker avec fallback sur stock-service
fix(ACH-11): corriger la division par zéro du taux de recouvrement
test(ACH-30): ajouter la fixture Axon de ReglementAggregate
```
Le hook `scripts/git-hooks/commit-msg` refuse un message sans clé JIRA.
Avec l'intégration GitHub ↔ JIRA (app *GitHub for Jira*), la clé dans le nom de branche/commit/PR lie automatiquement le code au ticket ;
les *smart commits* permettent : `feat(ACH-21): circuit breaker #comment implémenté #time 2h #in-review`.

## 3. Cycle d'une fonctionnalité
```bash
git checkout develop && git pull
git checkout -b feature/ACH-21-circuit-breaker
# ... développement, tests ...
git add -A && git commit -m "feat(ACH-21): ajouter le circuit breaker avec fallback"
git push -u origin feature/ACH-21-circuit-breaker
# Pull Request vers develop (modèle .github/pull_request_template.md) → CI (build + tests + Sonar) → revue → merge (squash)
```
Mise à jour avant PR : `git fetch && git rebase origin/develop` (résoudre les conflits, relancer `mvn verify`).
Release : PR `develop → main`, puis `git tag -a v1.0.0 -m "Livraison DS" && git push --tags`.

## 4. Configuration JIRA
1. *Create project* → **Scrum** → nom *Achat Microservices*, clé **ACH**.
2. Import : *Settings → System → External System Import → CSV* → `jira/backlog.csv` ; mapper `Summary`, `Issue Type`, `Priority`, `Epic Name`, `Epic Link`, `Story Points`, `Labels`, `Description`
   (si le champ *Epic Link* n'existe pas dans votre version Cloud : mapper vers `Parent`, ou rattacher les tickets aux epics à la main).
3. Workflow du board : **À faire → En cours → En revue (PR) → Terminé** (colonne *En revue* = Pull Request ouverte).
4. **Definition of Done** : code mergé sur `develop` · `mvn verify` vert · quality gate Sonar OK · tests ajoutés · doc/Swagger à jour · démo possible.
5. Sprints conseillés (2 semaines, ~20 points chacun (84 points au total), vélocité à ajuster) :

| Sprint | Objectif | Epics |
|---|---|---|
| 1 | Socle : Git/JIRA, POM, Config, Eureka, Gateway | Fondations |
| 2 | Services métier + BDD + Feign + load balancing | Microservices métier, Communication |
| 3 | Résilience + observabilité | Résilience & Surveillance |
| 4 | CQRS/Axon + Excellence + livraison | CQRS, Excellence |

6. Rituels : daily (3 questions), sprint review (démo des scénarios), rétrospective ; suivre le **burndown** et le **sprint report**.

## 5. Questions d'oral fréquentes
* *Pourquoi une branche par ticket ?* traçabilité, revue isolée, retour arrière simple.
* *Merge vs rebase ?* merge conserve l'historique ; rebase le linéarise (jamais sur une branche partagée).
* *Différence Epic / Story / Task / Bug ?* Epic = grand objectif ; Story = valeur utilisateur ; Task = travail technique ; Bug = défaut.
* *Que mesure la vélocité ?* points terminés par sprint, utile pour planifier, pas pour comparer des équipes.
