# Mettre BloodZone en ligne

Le backend tourne sur **Render** (https://bloodzone.onrender.com), le frontend sur **Netlify** (https://bloodzon.netlify.app), la base sur **Aiven PostgreSQL**. Render et Netlify se redéploient tout seuls à chaque modification de la branche `main`.

## 1. Sauvegarder la base (avant chaque mise en ligne qui touche au backend)

Au démarrage, la nouvelle version ajoute des colonnes et assouplit d'anciennes contraintes. Gardez une copie au cas où.

- Console Aiven → votre service PostgreSQL → onglet **Backups** : vérifiez qu'une sauvegarde récente existe (l'offre gratuite en garde une par jour).
- Ou, depuis un ordinateur qui a PostgreSQL installé, avec l'adresse de connexion donnée par Aiven (« Service URI ») :

```
pg_dump "postgres://UTILISATEUR:MOT_DE_PASSE@HOTE:PORT/defaultdb?sslmode=require" -Fc -f bloodzone-AAAA-MM-JJ.dump
```

## 2. Fusionner la demande sur GitHub

1. Ouvrez la demande de fusion, vérifiez que les trois contrôles (backend, frontend, production) sont verts.
2. **Merge pull request**, puis **Confirm merge**.

C'est cette fusion qui déclenche la mise en ligne.

## 3. Render (backend)

Réglages du service (Settings), à vérifier une fois :

| Réglage | Valeur |
|---|---|
| Branch | `main` |
| Root Directory | `backend` |
| Runtime | Docker (le `Dockerfile` est dans `backend`) |
| Auto-Deploy | On Commit |

Variables d'environnement (Environment) :

| Variable | Valeur |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://HOTE:PORT/defaultdb?sslmode=require` (hôte et port donnés par Aiven) |
| `DATABASE_USERNAME`, `DATABASE_PASSWORD` | Identifiants Aiven |
| `JWT_SECRET` | Au moins 32 caractères aléatoires. Ne la changez pas sans raison : tout le monde serait déconnecté |
| `COORDINATEUR_EMAIL`, `COORDINATEUR_MOT_DE_PASSE` | Premier coordinateur, 12 caractères minimum |
| `FRONTEND_URL` | `https://bloodzon.netlify.app` (sans `/` final) |
| `CORS_ORIGINS` | `https://bloodzon.netlify.app` (sans `/` final) |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Projet Google Cloud |
| `EMAIL_MODE` | `brevo` |
| `EMAIL_EXPEDITEUR` | Adresse vérifiée dans Brevo |
| `BREVO_API_KEY` | Clé API Brevo |

Après la fusion, l'onglet **Events** montre le déploiement. Attendez **Live** (5 à 10 minutes : Maven télécharge tout). S'il ne part pas tout seul : **Manual Deploy → Deploy latest commit**.

Contrôle : https://bloodzone.onrender.com/api/public/statistiques doit afficher du JSON. Une erreur 502 pendant une minute est normale : le serveur se réveille.

## 4. Netlify (frontend)

Réglages du site (Site configuration → Build & deploy), à vérifier une fois :

- Dépôt relié : `Lulu-byte-byte/BloodZone`, branche de production `main`.
- Le reste (dossier `frontend`, commande `npm run build`, dossier publié, Node 22, fonction d'aperçu WhatsApp) est lu dans `frontend/netlify.toml`. Si l'interface demande un « Base directory », mettez `frontend`.

Après la fusion, l'onglet **Deploys** montre la construction. Attendez **Published**. Dans le détail du déploiement, la ligne **Edge Functions** doit lister `apercu-demande`.

## 5. Google (connexion avec Google)

Google Cloud Console → API et services → Identifiants → votre client OAuth :

- **URI de redirection autorisés** : `https://bloodzone.onrender.com/api/auth/callback-google`

## 6. Vérifier après la mise en ligne

Sur un téléphone, en navigation privée :

1. L'accueil s'affiche ; si le serveur dormait, le message « Connexion au serveur… » apparaît puis disparaît.
2. Le bouton **English** passe le site en anglais, **Français** le remet en français.
3. Créer un compte donneur : le code d'activation arrive par email.
4. Se connecter avec Google.
5. Avec un compte hôpital validé : publier une demande, puis coller son lien dans une discussion WhatsApp. L'aperçu doit montrer le groupe et la ville (si le serveur dormait, c'est l'aperçu général ; réessayez une minute plus tard).
6. Menu du navigateur → **Installer l'application** / **Ajouter à l'écran d'accueil** : l'icône BloodZone apparaît.
7. Dans le tableau de bord coordinateur, les chiffres correspondent aux vraies données.

## 7. Revenir en arrière en cas de problème

- **Netlify** : Deploys → choisir le déploiement précédent → **Publish deploy**.
- **Render** : Events → déploiement précédent → **Rollback**.
- **Base** : Aiven → Backups → restaurer, ou `pg_restore -d "URI" --clean bloodzone-AAAA-MM-JJ.dump`.

## 8. Mettre à jour votre copie locale (IntelliJ)

1. **Git → Pull** sur la branche `main`.
2. Recharger Maven (icône Maven → Reload).
3. Dans un terminal : `cd frontend`, puis `npm ci`, puis `npm start`.

## Bon à savoir

- Sur l'offre gratuite, Render endort le serveur après 15 minutes sans visite. La première visite suivante attend jusqu'à une minute ; l'application l'annonce.
- Après chaque mise en ligne, les personnes qui ont installé l'application voient « Une nouvelle version de BloodZone est disponible » avec un bouton **Mettre à jour**.
- Pour un nom de domaine à vous (par exemple bloodzone.cm) : ajoutez-le dans Netlify (Domain management), puis remplacez `https://bloodzon.netlify.app` dans `FRONTEND_URL` et `CORS_ORIGINS` sur Render, et dans la balise `og:image` de `frontend/src/index.html`.
