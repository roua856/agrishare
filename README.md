# AgriShare
Plateforme de partage de donnees agricoles (Sujet 9).

## Evenement asynchrone : ProducteurEvent (version 1)

Producteurs-service publie un evenement a chaque changement de consentement, de statut ou de role.
DonneesPartagees-service le consomme et recalcule la visibilite effective des jeux de donnees.

- Exchange : agrishare.producteurs.exchange (topic)
- Routing key : producteur.event
- Queue : donnees.producteur.queue (durable)
- Dead-letter exchange : agrishare.dlx, queue : donnees.producteur.dlq
- Retry : 3 essais (2 s puis 4 s), puis envoi dans la DLQ

| Champ | Type | Description |
|---|---|---|
| eventId | string (UUID) | identifiant unique, sert a l'idempotence |
| version | integer | version du schema (1) |
| type | string | CONSENTEMENT_MODIFIE, STATUT_MODIFIE ou ROLE_MODIFIE |
| producteurId | long | producteur concerne |
| statut | string | EN_ATTENTE, ACTIF ou SUSPENDU |
| role | string | PRODUCTEUR, PARTENAIRE ou ADMIN |
| consentement | string | PRIVE, PARTENAIRES ou PUBLIC |
| occurredAt | string (ISO 8601) | date de l'evenement |

Regle : visibilite effective = le plus restrictif entre la visibilite demandee du jeu et le consentement ;
si le producteur n'est pas ACTIF, tous ses jeux sont PRIVE.
Idempotence : la table processed_event memorise les eventId deja traites.

## API publique (lecture seule)

Exposee par la Gateway (port 9999), servie par DonneesPartagees-service.

| Endpoint | Acces | Contenu |
|---|---|---|
| GET /public/datasets | public | jeux dont la visibilite effective est PUBLIC (filtres format, page, size) |
| GET /public/datasets/{id} | public | un jeu public, 404 sinon |
| GET /public/datasets/{id}/metadata | public | metadonnees d'un jeu public |
| GET /partner/datasets (+ /{id}, /{id}/metadata) | en-tete X-API-KEY | jeux PUBLIC et PARTENAIRES |

- Toute methode autre que GET et HEAD recoit 405 (API en lecture seule).
- Cle API absente ou invalide sur /partner : 401.
- Limitation de debit : 60 requetes par minute et par client (IP ou cle API), au-dela 429 avec l'en-tete Retry-After.
  Implementation en memoire dans la Gateway (RateLimitFilter). Avec plusieurs instances de Gateway, utiliser Redis.
- Filtres personnalises de la Gateway : LoggingFilter (journalisation), PublicApiFilter (lecture seule et cle API), RateLimitFilter (limitation de debit).

## Execution avec Docker

Prerequis : Docker Desktop, un fichier deploy/.env (copie de deploy/.env.example) avec DB_PASSWORD et GIT_TOKEN.

    cd deploy
    docker compose build
    docker compose up -d

- Un Dockerfile par service (backend/<service>/Dockerfile), construction multi-etapes (Maven puis JRE 17).
- Deux bases MySQL distinctes (mysql-producteurs, mysql-donnees), aucune base partagee.
- RabbitMQ avec interface de gestion : http://localhost:15672
- Les services utilisent le profil Spring "docker" : la configuration correspondante est fournie par le Config Server
  (fichiers *-docker.properties du depot agrishare-config).
- Eureka : http://localhost:9095, Gateway : http://localhost:9999

## Images Docker (GitHub Container Registry)

Les images sont publiees sur ghcr.io/roua856 :

| Service | Image |
|---|---|
| Config Server | ghcr.io/roua856/agrishare-config-server:1.0 |
| Eureka | ghcr.io/roua856/agrishare-eureka:1.0 |
| Gateway | ghcr.io/roua856/agrishare-gateway:1.0 |
| Producteurs | ghcr.io/roua856/agrishare-producteurs-service:1.0 |
| DonneesPartagees | ghcr.io/roua856/agrishare-donnees-partagees-service:1.0 |

Construction et publication :

    docker login ghcr.io -u roua856
    cd deploy
    docker compose build
    docker compose push config-server eureka gateway producteurs-service donnees-partagees-service

Les images ne contiennent aucun secret : mots de passe et jetons sont fournis a l'execution (variables d'environnement).

## Deploiement Kubernetes

Manifestes dans deploy/k8s (applicables avec kustomize) :

| Fichier | Contenu |
|---|---|
| 00-namespace.yaml | namespace agrishare |
| 10, 11 | MySQL (StatefulSet + volume) pour Producteurs et DonneesPartagees, une base par service |
| 12-rabbitmq.yaml | RabbitMQ (broker de messages) |
| 20 a 24 | Config Server, Eureka, Gateway, Producteurs, DonneesPartagees (Deployment + Service) |
| 25-hpa.yaml | HorizontalPodAutoscaler sur DonneesPartagees (CPU 60 %, 1 a 4 pods) |
| 30-ingress.yaml | Ingress vers la Gateway (point d'entree unique) |

- Chaque conteneur a des requests et limits CPU et memoire.
- Les init containers attendent les dependances (Config Server, Eureka, base, RabbitMQ).
- Les secrets (mot de passe MySQL, jeton Git du Config Server) sont dans le Secret agrishare-secrets, cree par commande, jamais dans Git.
- Les services utilisent le profil Spring "docker" (noms de services Kubernetes identiques a ceux de docker-compose).
- Limite connue : RabbitMQ n'a pas de volume persistant (messages en file perdus si le pod redemarre). La limitation de debit de la Gateway est en memoire (par pod).

Application : kubectl apply -k deploy/k8s (voir la section de deploiement cloud).

## Deploiement sur Google Cloud (GKE Autopilot)

Cluster : agrishare-cluster, region europe-west1, GKE Autopilot (metrics-server gere par Google).

    gcloud container clusters create-auto agrishare-cluster --region europe-west1
    gcloud container clusters get-credentials agrishare-cluster --region europe-west1
    kubectl apply -f deploy/k8s/00-namespace.yaml
    kubectl -n agrishare create secret generic agrishare-secrets --from-literal=DB_PASSWORD=... --from-literal=GIT_TOKEN=...
    kubectl apply -k deploy/k8s
    kubectl apply -f deploy/k8s-cloud/gateway-public.yaml

- Point d'entree public : Service LoadBalancer devant la Gateway Spring Cloud (deploy/k8s-cloud/gateway-public.yaml).
  Le manifeste Ingress (deploy/k8s/30-ingress.yaml) est prevu pour un cluster avec un controleur nginx.
- L'acces au load balancer est limite a une adresse IP (loadBalancerSourceRanges) en dehors des demonstrations.
- Test de montee en charge de l'HPA : kubectl apply -f deploy/k8s-cloud/load-generator.yaml
  (DonneesPartagees passe de 1 a 4 pods quand la CPU depasse 60 % de la request, puis redescend).
- Scenario de resilience : kubectl -n agrishare scale deployment producteurs-service --replicas=0, creation d'un jeu de donnees
  (visibilite effective PRIVE grace au circuit breaker et a la politique restrictive), puis retablissement et resynchronisation.
- Limites connues : les routes /api/** ne sont pas authentifiees (Keycloak prevu en bonus), RabbitMQ sans volume persistant,
  limitation de debit de la Gateway en memoire (par pod).

## Frontend Angular (frontend/agrishare-web)

Angular 21, composants standalone, signaux. Le frontend n'appelle que la Gateway (URLs relatives /api, /public, /partner).

    cd frontend/agrishare-web
    npm install
    npx ng serve --proxy-config proxy.conf.json

- Proxy de developpement : proxy.conf.json (cible : Gateway sur le port 9999).
- Roles : visiteur, producteur, partenaire, administrateur, avec une navigation differente pour chaque role.
- Connexion de demonstration : le compte est retrouve par son email et doit etre ACTIF. Aucun mot de passe n'est verifie
  (la vraie authentification est le bonus Keycloak).
- Le serveur ne stocke pas de fichiers de donnees : un jeu de donnees est un descripteur avec ses metadonnees.
