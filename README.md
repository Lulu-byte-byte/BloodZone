# BloodZone

Quand un patient a besoin de sang, l'hôpital vérifie la demande, la famille partage un seul lien, et chacun voit combien de donneurs il manque encore.

## Parcours

1. **L'établissement** publie une demande (groupe, nombre de poches, date limite). Les donneurs compatibles, éligibles et de la même ville sont prévenus.
2. **La famille** partage le lien `/d/CODE` : groupe, lieu et avancement, jamais le nom du patient.
3. **Le donneur** choisit un créneau. Les places s'arrêtent au nombre de poches demandées.
4. **L'établissement** confirme, teste le groupe, enregistre le don, puis le résultat d'analyse.
5. La poche entre dans le stock seulement si l'analyse est conforme. La demande se ferme quand le compte est bon, et se rouvre si une poche est écartée.

## Règles appliquées

| Règle | Où la changer |
|---|---|
| 90 jours entre deux dons, 18 à 60 ans | `app.don` dans `application.yml` |
| 4 donneurs par créneau de 30 minutes | `app.rendez-vous` |
| Compatibilité des globules rouges | `GroupeSanguin.java` |
| Fuseau horaire Africa/Douala | `app.fuseau-horaire` |

Ces valeurs doivent être validées par la banque de sang partenaire avant tout usage réel.

## Technique

Spring Boot 3.3 (Java 17), PostgreSQL, JWT et connexion Google, Angular 21 (Node 22).

## Démarrer en local

```bash
cd backend && mvn spring-boot:run     # http://localhost:8080, base H2 vide
cd frontend && npm install && npm start  # http://localhost:4200
```

- Aucune donnée fictive n'est créée. Le seul compte présent est le coordinateur `coordinateur@localhost.cm` / `coordinateur-local` (profil `local` uniquement).
- Les emails ne partent pas : les codes s'affichent dans la console du backend.
- Spring Boot exige `GOOGLE_CLIENT_ID` et `GOOGLE_CLIENT_SECRET` au démarrage ; sans projet Google, donnez-leur une valeur quelconque.

## Production : variables du backend

| Variable | Rôle |
|---|---|
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | PostgreSQL (`jdbc:postgresql://...`) |
| `JWT_SECRET` | 32 caractères minimum ; l'application ne démarre pas sans elle |
| `COORDINATEUR_EMAIL`, `COORDINATEUR_MOT_DE_PASSE` | Premier coordinateur, créé s'il n'existe pas (12 caractères minimum) |
| `FRONTEND_URL`, `CORS_ORIGINS` | Adresse publique du frontend, sans `/` final |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Connexion Google |
| `EMAIL_MODE` | `brevo` sur l'offre gratuite de Render, qui bloque les ports SMTP ; sinon `smtp` |
| `EMAIL_EXPEDITEUR`, `BREVO_API_KEY` | Expéditeur vérifié dans Brevo et clé API |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Seulement avec `EMAIL_MODE=smtp` |

L'adresse du backend utilisée par le frontend est dans `frontend/src/environments/environment.prod.ts`.

Au premier démarrage, Hibernate ajoute les nouvelles colonnes et `migration-v2.sql` assouplit les anciennes contraintes de statut. Sauvegardez la base avant.

## Sécurité

- 5 mots de passe faux bloquent le visiteur 15 minutes. Le compteur est en mémoire : avec plusieurs instances, il faudra le partager.
- Le coordinateur se connecte avec son mot de passe **et** un code reçu par email. Avec `EMAIL_MODE=journal`, le code apparaît dans les journaux du serveur.
- Changer son mot de passe, être suspendu ou « Déconnecter tous mes appareils » annule les sessions ouvertes.
- Les actions sensibles sont visibles par le coordinateur dans « Comptes », sous « Journal de sécurité ».
- Swagger est désactivé en production. Les en-têtes du frontend sont dans `netlify.toml` et `nginx.conf` : si l'adresse du backend change, modifiez aussi `connect-src`.

## Tests

```bash
cd backend && mvn verify
```

Ils sont aussi lancés à chaque envoi sur GitHub (`.github/workflows/ci.yml`).
