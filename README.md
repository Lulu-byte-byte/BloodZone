# BloodZone — Réseau de don de sang

Plateforme de mise en relation entre donneurs, établissements de santé et un coordinateur réseau.

## Choix d'architecture

**Monolithe Spring Boot.** Un seul projet backend regroupe l'authentification, la gestion des trois rôles, le suivi des stocks, des demandes urgentes, des rendez-vous et des dons. Ce choix a été retenu car le périmètre fonctionnel, bien que complet, reste cohérent autour d'un seul domaine métier (le don de sang) ; un découpage en microservices aurait ajouté une complexité de déploiement et de communication inter-services sans bénéfice réel dans le temps imparti, sans compter que cela isolerait des tables très liées entre elles (dix entités avec de nombreuses relations directes).

## Choix du frontend

**Angular**, en application single-page autonome consommant l'API Spring Boot via des services HTTP typés, avec son propre routage (guards de rôle, intercepteur JWT).

## Stack technique

| Élément | Choix |
|---|---|
| Backend | Spring Boot 3.3 / Java 17 |
| Sécurité | JWT (comptes email) + OAuth2 Google (donneurs) |
| Base de données locale | H2 (en mémoire, profil `local`) |
| Base de données production | PostgreSQL (profil `prod`) |
| Documentation API | Swagger / OpenAPI (springdoc) |
| Frontend | Angular 18 (standalone components, signals) |
| Déploiement | Docker + fly.io (backend et frontend) |

## Démarrage en local

### Backend

Prérequis : JDK 17, Maven (ou le wrapper `./mvnw` si vous en ajoutez un).

```bash
cd backend
mvn spring-boot:run
```

- API disponible sur `http://localhost:8080`
- Swagger UI : `http://localhost:8080/swagger-ui.html`
- Console H2 : `http://localhost:8080/h2-console` (JDBC URL : `jdbc:h2:mem:bloodzone`, user `sa`, mot de passe vide)
- Le profil actif par défaut est `local` (H2, sans envoi d'email réel — les emails sont journalisés en base dans `HistoriqueEmail` même si le SMTP n'est pas configuré).

Pour activer l'envoi réel d'emails en local, définissez `MAIL_USERNAME` et `MAIL_PASSWORD` (mot de passe d'application Gmail par exemple) avant de lancer l'application.

### Frontend

Prérequis : Node.js 20+, Angular CLI.

```bash
cd frontend
npm install
npm start
```

Application disponible sur `http://localhost:4200`, configurée pour appeler `http://localhost:8080/api` (voir `src/environments/environment.ts`).

## Comptes de test

Créés automatiquement au premier démarrage du backend, uniquement avec le profil `local`. En production, ils ne sont pas créés, et ceux qui existent déjà avec ces mots de passe publics sont désactivés au démarrage :

| Rôle | Email | Mot de passe |
|---|---|---|
| Donneur | donneur@bloodzone.fr | Donneur123! |
| Établissement (validé) | etablissement@bloodzone.fr | Etablissement123! |
| Coordinateur | coordinateur@bloodzone.fr | Coordo123! |

## Variables d'environnement (production)

À définir comme secrets fly.io — jamais codées en dur :

| Variable | Description |
|---|---|
| `DATABASE_URL` | URL JDBC PostgreSQL |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | Identifiants PostgreSQL |
| `JWT_SECRET` | Clé secrète de signature des jetons, 32 caractères minimum. Obligatoire : l'application ne démarre pas sans elle |
| `COORDINATEUR_EMAIL` / `COORDINATEUR_MOT_DE_PASSE` | Premier compte coordinateur, créé au démarrage s'il n'existe pas (mot de passe : 12 caractères minimum) |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | Identifiants SMTP |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | Identifiants OAuth2 Google |
| `FRONTEND_URL` | URL publique du frontend (redirection après connexion Google) |
| `CORS_ORIGINS` | Origines autorisées (local + URL de production) |

## Documentation Swagger

- En local : `http://localhost:8080/swagger-ui.html`
- En production : `https://blood-zone-api.fly.dev/swagger-ui.html`

## Procédure de déploiement

### 1. Pousser le code sur GitHub

```bash
cd blood-zone
git init
git add .
git commit -m "Initial commit — BloodZone"
git branch -M main
git remote add origin https://github.com/<votre-utilisateur>/blood-zone.git
git push -u origin main
```

Si vous préférez deux dépôts séparés (backend / frontend), répétez l'opération dans chaque dossier avec son propre `.git`.

### 2. Créer une base PostgreSQL (Render)

1. Sur [render.com](https://render.com), créez un service **PostgreSQL** gratuit.
2. Notez l'URL de connexion externe, l'utilisateur et le mot de passe fournis par Render.

### 3. Déployer le backend sur fly.io

```bash
cd backend
fly auth login
fly launch --no-deploy        # utilise le Dockerfile existant, répondez "non" à la création d'une base fly postgres
fly secrets set \
  DATABASE_URL="jdbc:postgresql://<hote-render>:5432/<base>" \
  DATABASE_USERNAME="<utilisateur>" \
  DATABASE_PASSWORD="<mot-de-passe>" \
  JWT_SECRET="$(openssl rand -hex 32)" \
  COORDINATEUR_EMAIL="<votre-email>" \
  COORDINATEUR_MOT_DE_PASSE="<mot-de-passe-fort>" \
  MAIL_USERNAME="<votre-email>" \
  MAIL_PASSWORD="<mot-de-passe-application>" \
  GOOGLE_CLIENT_ID="<client-id>" \
  GOOGLE_CLIENT_SECRET="<client-secret>" \
  FRONTEND_URL="https://blood-zone-web.fly.dev" \
  CORS_ORIGINS="http://localhost:4200,https://blood-zone-web.fly.dev"
fly deploy
```

L'API sera disponible sur `https://blood-zone-api.fly.dev`.

### 4. Déployer le frontend sur fly.io

Avant de construire l'image, mettez à jour `src/environments/environment.prod.ts` avec l'URL réelle de votre backend fly.io si elle diffère de `blood-zone-api.fly.dev`.

```bash
cd ../frontend
fly launch --no-deploy
fly deploy
```

Le frontend sera disponible sur `https://blood-zone-web.fly.dev`.

### 5. Configurer Google OAuth2

Dans la [Google Cloud Console](https://console.cloud.google.com/apis/credentials) :
- Type : application Web
- URI de redirection autorisée : `https://blood-zone-api.fly.dev/api/auth/callback-google` (et `http://localhost:8080/api/auth/callback-google` pour le local)

## À savoir

Sur l'offre gratuite fly.io, une machine inactive se met en veille ; le premier chargement après une pause prolongée peut être plus lent.
