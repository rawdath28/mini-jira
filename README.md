# Mini Jira

Mini Jira est une application de gestion de tickets inspirée de Jira, que j'ai développée pour pratiquer le développement full stack avec Spring Boot et Angular.

On peut y créer des projets, ajouter des membres, gérer des tickets (Story, Task, Bug) et les faire avancer sur un board Kanban en glisser-déposer, avec un workflow qui contrôle les changements de statut.

**Démo en ligne :** à venir

![Board Kanban](docs/screenshots/board.png)

## Fonctionnalités

- Connexion avec JWT, mots de passe chiffrés avec BCrypt
- Trois rôles : administrateur, manager et membre
- Projets avec une clé courte (par exemple `MJ`), une description et une liste de membres
- Tickets de type Story, Task ou Bug, avec une priorité et une personne assignée
- Board Kanban avec glisser-déposer entre les colonnes
- Workflow contrôlé : un ticket passe par `À faire`, `En cours`, `En revue` puis `Terminé`, et on ne peut pas sauter d'étape (pas de passage direct de `À faire` à `Terminé` par exemple). Les colonnes interdites sont grisées pendant le déplacement.
- Filtres sur le board : mes tickets, type de ticket
- Page de détail d'un ticket avec commentaires
- Page d'accueil avec la liste des projets, leur avancement et une recherche
- Documentation de l'API avec Swagger

## Captures d'écran

| Connexion | Mes projets |
|---|---|
| ![Connexion](docs/screenshots/login.png) | ![Mes projets](docs/screenshots/projects.png) |

| Board Kanban | Détail d'un ticket |
|---|---|
| ![Board](docs/screenshots/board.png) | ![Ticket](docs/screenshots/ticket.png) |

## Stack technique

**Backend**
- Java 25, Spring Boot 4
- Spring Security avec JWT (OAuth2 Resource Server)
- Spring Data JPA, PostgreSQL 17
- Flyway pour les migrations de la base
- Springdoc OpenAPI (Swagger UI)
- Tests avec JUnit et Testcontainers

**Frontend**
- Angular 22 (composants standalone, lazy loading des pages)
- Angular CDK pour le glisser-déposer
- SCSS

**Déploiement**
- Docker et Docker Compose
- Caddy comme serveur web et reverse proxy, avec HTTPS automatique
- Hébergement prévu sur une VM Oracle Cloud (offre gratuite)

## Organisation du code

```
mini-jira/
├── backend/     API REST Spring Boot
│   └── src/main/java/io/github/rawdath28/minijira/
│       ├── auth/       connexion, JWT, sécurité
│       ├── user/       utilisateurs et rôles
│       ├── project/    projets et membres
│       ├── ticket/     tickets et workflow
│       └── comment/    commentaires
├── frontend/    application Angular
└── docker-compose.yml
```

Le backend est découpé par fonctionnalité plutôt que par couche technique : chaque dossier contient son entité, son repository, son service et son controller.

## Lancer le projet en local

Il faut avoir installé Docker, Java 25 et Node.js (version 22 ou plus).

**1. La base de données et le backend**

```bash
docker compose up -d --build
```

Cette commande lance PostgreSQL et l'API sur http://localhost:8080. Au premier démarrage, un compte administrateur est créé :

- email : `admin@minijira.dev`
- mot de passe : `Admin1234!`

Si on veut travailler sur le backend sans le reconstruire à chaque fois, on peut lancer seulement la base avec `docker compose up -d db`, puis le backend avec `./mvnw spring-boot:run` (ou `.\mvnw.cmd spring-boot:run` sous Windows) depuis le dossier `backend`.

**2. Le frontend**

```bash
cd frontend
npm install
npm start
```

L'application est disponible sur http://localhost:4200. Les appels à `/api` sont redirigés vers le backend grâce au fichier `proxy.conf.json`.

**3. La documentation de l'API**

Swagger est accessible sur http://localhost:8080/swagger-ui.html. Le dossier `backend/http` contient aussi des requêtes prêtes à l'emploi pour tester l'API depuis IntelliJ ou VS Code.

## Tests

```bash
cd backend
./mvnw test
```

Les tests d'intégration utilisent Testcontainers, Docker doit donc être lancé.

## Déploiement

En production, l'application tourne dans trois conteneurs : PostgreSQL, le backend, et Caddy qui sert le frontend Angular et redirige `/api` vers le backend. Seul Caddy est exposé sur Internet, et il s'occupe tout seul du certificat HTTPS.

```bash
cp .env.example .env    # puis remplir les valeurs
docker compose -f docker-compose.prod.yml up -d --build
```

Les étapes complètes (création du serveur Oracle Cloud, pare-feu, installation de Docker, configuration) sont dans [DEPLOIEMENT.md](DEPLOIEMENT.md).

## Pistes d'amélioration

- Notifications quand on m'assigne un ticket
- Pièces jointes sur les tickets
- Historique des changements d'un ticket
- Recherche dans les tickets

## Licence

Projet sous licence MIT, voir le fichier [LICENSE](LICENSE).
