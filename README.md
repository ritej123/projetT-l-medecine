# Plateforme de télémédecine

Socle de plateforme de télémédecine avec Angular, Spring Boot, PostgreSQL et Flyway. L'API sépare contrôleurs, services, repositories, DTO et mappers MapStruct ; aucune entité JPA n'est renvoyée directement.

## Prérequis

- Node.js 22.12+ (ou 24 LTS) et npm
- Java 21 et Maven 3.9+
- PostgreSQL 16+ (ou Docker)

## Démarrage rapide

1. Préparer les variables locales et les secrets (le fichier `.env` est ignoré par Git) :

   ```powershell
   Copy-Item .env.example .env
   # Générer une valeur différente pour chaque secret, puis les inscrire dans .env :
   node -e "console.log(require('crypto').randomBytes(32).toString('hex'))" # DB_PASSWORD
   node -e "console.log(require('crypto').randomBytes(32).toString('hex'))" # JWT_SECRET
   node -e "console.log(require('crypto').randomBytes(32).toString('hex'))" # PRESCRIPTION_SIGNING_SECRET
   node -e "console.log(require('crypto').randomBytes(32).toString('hex'))" # BOOTSTRAP_ADMIN_PASSWORD (facultatif si un admin existe déjà)
   ```

2. Démarrer PostgreSQL :

   ```powershell
   docker compose up -d db
   ```

3. Charger les variables de `.env` dans le terminal PowerShell qui lancera l'API, puis démarrer le backend en profil de développement :

   ```powershell
   Get-Content .env | Where-Object { $_ -match '^[A-Za-z_][A-Za-z0-9_]*=' } | ForEach-Object {
     $name, $value = $_ -split '=', 2
     [Environment]::SetEnvironmentVariable($name, $value, 'Process')
   }
   $env:SPRING_PROFILES_ACTIVE = "dev"
   cd backend
   mvn spring-boot:run
   ```

   Le secret JWT doit contenir au moins 32 octets hors profil `dev`. Configurez `BOOTSTRAP_ADMIN_EMAIL` et son mot de passe (12 à 72 octets) pour créer le premier administrateur. Un compte ADMIN existant et son mot de passe ne sont pas modifiés ; une adresse déjà attribuée à un autre rôle bloque le démarrage.

4. Démarrer Angular dans un autre terminal :

   ```powershell
   cd frontend
   npm install
   npm start
   ```

   L'interface est disponible sur <http://localhost:4200> et l'API sur <http://localhost:8080>.

   Les parcours Angular incluent l'accueil, l'inscription/connexion, les tableaux de bord patient, médecin et administrateur, ainsi que la réservation mensuelle des créneaux libres. Le navigateur conserve les jetons dans `sessionStorage`; les routes patient/médecin/administrateur sont protégées par le rôle du jeton et chaque appel API envoie le jeton d'accès. Un compte doté du rôle ADMIN ouvre l'espace `/admin` pour consulter les statistiques, gérer les comptes et rendez-vous, valider les médecins et consulter le journal d'audit. L'espace patient permet de réserver, consulter ses ordonnances et annuler ses rendez-vous actifs. L'espace médecin s'appuie sur les API sécurisées pour consulter les statistiques, gérer son agenda et ses indisponibilités, suivre ses patients autorisés, rédiger des comptes rendus, gérer les ordonnances et retrouver ses notifications.

Le profil `prod` (à activer avec `SPRING_PROFILES_ACTIVE=prod`) exige `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `PRESCRIPTION_SIGNING_SECRET` et `CORS_ALLOWED_ORIGINS`. `PRESCRIPTION_SIGNING_SECRET` doit contenir au moins 32 octets et doit rester stable pour permettre la vérification des ordonnances déjà signées. En production, injectez les secrets depuis un gestionnaire de secrets ; ne chargez pas `.env` depuis le dépôt.

Sans Docker, créez une base PostgreSQL nommée `basetélé` et un utilisateur compatible (par défaut `postgres` dans les configs locales) avec un mot de passe non vide, puis fournissez les variables de connexion.

## Structure

```text
backend/   API Spring Boot, sécurité, configuration PostgreSQL et tests
frontend/  application Angular standalone, Angular Material et Tailwind CSS
```

## API

Les routes `/api/v1/patient/**`, `/api/v1/doctor/**` et `/api/v1/admin/**` sont respectivement réservées aux rôles `PATIENT`, `DOCTOR` et `ADMIN`, en complément des contrôles d'accès métier des contrôleurs et services. La salle de téléconsultation est réservée aux patients et médecins authentifiés participant au rendez-vous.

- `POST /api/v1/auth/login` : connexion par e-mail/mot de passe ; retourne un access token (15 min) et un refresh token (14 jours).
- `GET /api/captcha` : génère une image CAPTCHA PNG de 200 × 70 px. La réponse contient seulement `captcha_id` et l’image encodée ; la réponse attendue reste en cache serveur deux minutes et ne peut être utilisée qu’une fois.
- La connexion exige `captcha_id` et `captcha_text` avec l’e-mail et le mot de passe. Le serveur consomme et vérifie le CAPTCHA avant de vérifier le mot de passe ; une erreur de connexion invalide le CAPTCHA.
- `POST /api/v1/auth/register` : inscription publique d'un compte patient uniquement ; elle crée un profil sans dossier médical et retourne les jetons de session. La connexion et l'inscription sont limitées ensemble à cinq requêtes par minute et par adresse réseau observée.
- `POST /api/v1/auth/register/doctor` : dépôt public d'une demande de compte médecin (`email`, `password`, `specialty`, `bio`). Le compte est désactivé jusqu'à validation administrative et ne reçoit aucun jeton à l'inscription.
- `GET /api/v1/admin/accounts/doctors/pending` : liste les demandes médecins en attente, réservée à `ADMIN`.
- `PATCH /api/v1/admin/accounts/doctors/{doctorId}/approve` : approuve une demande et active l'accès médecin, réservée à `ADMIN`.
- `/api/v1/admin/dashboard/stats`, `/doctors`, `/patients`, `/appointments` et `/audit-logs` : statistiques, listes paginées/filtrables et journal d'activité, réservés à `ADMIN`.
- `PATCH /api/v1/admin/doctors/{doctorId}/verify`, `/reject` et `/status`, ainsi que `/api/v1/admin/patients/{patientId}/status` : validation/refus des médecins et suspension/réactivation des comptes. Les actions administratives sont auditées.
- `POST /api/v1/auth/refresh` : renouvelle et fait tourner le refresh token ; seul son hash est conservé.
- `POST /api/v1/auth/logout` : révoque le refresh token fourni.
- `POST /api/v1/admin/accounts/doctors` et `/patients` : création des comptes et profils, réservée à `ADMIN`.
- `/api/v1/doctor/availabilities` et `/api/v1/doctor/appointments` : gestion médecin.
- `POST /api/v1/doctor/availabilities` définit une plage hebdomadaire avec sa durée de créneau (`slotDurationMinutes`, 5 à 240 minutes) ; `GET` retourne les plages du médecin connecté.
- `PUT` et `DELETE /api/v1/doctor/availabilities/{id}` modifient ou suppriment une plage. L'API refuse les changements qui rendraient incompatibles des rendez-vous actifs déjà réservés.
- `/api/v1/doctor/availability-exceptions` enregistre les congés et indisponibilités exceptionnelles, sur une journée ou une plage horaire ; la réservation filtre ces dates et périodes.
- `GET /api/v1/doctor/dashboard/stats` fournit des statistiques calculées pour le médecin authentifié et dans le fuseau de rendez-vous configuré.
- `PATCH /api/v1/doctor/appointments/{id}/reschedule` replanifie un rendez-vous futur en vérifiant les disponibilités, exceptions, réservations concurrentes et conflits. Le patient reçoit une notification par e-mail via l'outbox existante.
- `GET /api/v1/doctor/patients` retourne une liste paginée limitée aux patients ayant un rendez-vous confirmé ou terminé avec ce médecin ; `GET /api/v1/doctor/patients/{id}` vérifie la même relation avant de retourner le dossier médical et l'historique autorisé.
- `GET` et `PUT /api/v1/doctor/appointments/{id}/consultation` enregistrent le compte rendu, les observations et le diagnostic, avec une révision conservée à chaque sauvegarde. Le GET retourne HTTP 204 si le compte rendu n'a pas encore été créé ; une consultation finalisée devient en lecture seule et termine le rendez-vous.
- `/api/v1/doctor/profile` permet au médecin de gérer les informations de contact sans changer son rôle, son statut de vérification ou le statut de vérification de son numéro professionnel.
- `/api/v1/doctor/notifications` retourne les notifications du médecin connecté et permet de marquer une notification comme lue ; les rappels in-app sont créés pour les rendez-vous proches.
- `GET /api/v1/doctor/appointments/{id}/prescription` permet de retrouver l'ordonnance liée au rendez-vous et retourne HTTP 204 si aucune n'est encore créée. Le médecin peut rédiger et enregistrer un brouillon manuel pendant un rendez-vous confirmé en cours ou après sa fin, depuis le parcours de consultation ; le brouillon n'est pas visible du patient avant validation.
- `GET /api/v1/patient/doctors` retourne l'annuaire des médecins et leurs spécialités, sans exposer les comptes utilisateur ; `GET /api/v1/patient/doctors/{doctorId}` retourne le profil public vérifié et ses horaires habituels.
- `GET /api/v1/patient/appointments/doctors/{doctorId}/slots?from=YYYY-MM-DD&to=YYYY-MM-DD` retourne uniquement les créneaux libres, pour une période maximale de 31 jours.
- `POST /api/v1/patient/appointments` réserve un début de créneau exact ; le champ facultatif `consultationReason` (500 caractères maximum) est conservé pour le patient et son médecin. Le backend revérifie les disponibilités et refuse les réservations concurrentes ; une annulation médecin/patient libère le créneau.
- `/api/v1/patient/appointments` et `/api/v1/patient/prescriptions` : gestion patient ; seules les ordonnances validées sont retournées.
- `POST /api/v1/doctor/appointments/{appointmentId}/prescription/draft` : génère un brouillon d'ordonnance à partir des notes, après anonymisation côté serveur, pendant la plage d'une consultation confirmée ou après un rendez-vous terminé.
- `PUT /api/v1/doctor/prescriptions/{id}` : modification du brouillon ; `GET .../{id}/history` : historique des révisions, réservé au médecin traitant.
- `PATCH /api/v1/doctor/prescriptions/{id}/validate` : validation par le médecin ; calcule l’empreinte SHA-256 du contenu et une signature interne HMAC-SHA256 liée à l’identifiant du rendez-vous, du médecin, de l’ordonnance et à l’heure de validation. Ces éléments sont imprimés dans le PDF accessible à `/api/v1/doctor/prescriptions/{id}/pdf` et au patient concerné à `/api/v1/patient/prescriptions/{id}/pdf`. Cette preuve HMAC assure l’intégrité dans la plateforme, mais n’est pas une signature électronique qualifiée.
- `GET /api/v1/health` : endpoint public ne retournant que l'état du service.
- `/teleconsultation/{appointmentId}` : salle vidéo Angular. Avant d’activer les périphériques, `GET /api/v1/teleconsultations/{appointmentId}/access` vérifie que l’utilisateur est le patient ou le médecin du rendez-vous, que celui-ci est confirmé et que l’horaire de consultation est en cours. La signalisation STOMP est authentifiée par JWT et réapplique cette autorisation aux abonnements et messages.

La salle utilise WebRTC pour l’audio/vidéo, STOMP sur `/ws` pour l’échange temporaire d’offres, réponses, candidats ICE et messages de chat, et permet le partage d’écran ainsi que la fin d’appel. Le chat reste en mémoire de la salle et n’est pas enregistré. La caméra et le microphone nécessitent l’autorisation du navigateur ; l’accès aux périphériques et le partage d’écran requièrent HTTPS en production (localhost est accepté en développement). La configuration ICE utilise un serveur STUN par défaut ; pour les réseaux restrictifs, configurez un TURN fiable via le fournisseur `TELEMED_ICE_SERVERS` de l’application. N’intégrez pas de secret TURN permanent dans le frontend.

Les routes métier exigent `Authorization: Bearer <access_token>` et vérifient le rôle requis. Le secret JWT doit être fourni par environnement. Les mots de passe sont hachés avec BCrypt (facteur 12). La limite de connexion est de 5 tentatives par minute et par adresse réseau observée par le serveur ; le compteur est local au processus, à remplacer par un stockage partagé avant un déploiement multi-instance ou derrière un proxy. `CORS_ALLOWED_ORIGINS` accepte une liste d'origines exactes séparées par des virgules, sans joker ; les credentials cross-origin sont désactivés.

Les réservations sont transactionnelles. Un verrou optimiste versionné sur chaque créneau, des contraintes d'exclusion PostgreSQL contre les chevauchements de réservations et de plages de disponibilité, ainsi que les contraintes uniques, empêchent les doubles réservations et les horaires qui se chevauchent ; les conflits concurrents retournent HTTP 409. La migration `V3` utilise l'extension PostgreSQL `btree_gist`.

Les migrations additives `V6` et `V7` étendent le profil professionnel, les comptes rendus et leur historique, les indisponibilités datées, le centre de notifications et l'outbox de replanification. La migration `V12` ajoute le motif de consultation nullable sans modifier les rendez-vous existants. La migration `V13` autorise le type de révision créé lors de la signature d’une ordonnance. Ces migrations conservent les données présentes ; aucun effacement ni réinitialisation du schéma n'est requis.

Les confirmations sont placées dans une outbox transactionnelle à l'enregistrement ; un rappel est planifié une heure avant le rendez-vous si celui-ci est réservé plus d'une heure à l'avance. Les notifications sont envoyées par SMTP (`MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`) avec reprises et délai exponentiel. En cas d'annulation, les messages encore en attente sont supprimés de la file. Le fuseau horaire est configurable avec `APPOINTMENT_ZONE_ID` (défaut `Europe/Paris`). Configurez SMTP pour activer l'envoi réel.

Les dossiers patients et contenus d'ordonnance sont des données de santé : ils ne doivent jamais être écrits dans les journaux. Ce squelette ne met pas en œuvre le chiffrement applicatif des données au repos, l'audit réglementaire, le consentement ni la politique complète de conservation ; ces contrôles ainsi que la conformité à la loi tunisienne n° 2004-63 et aux exigences de l'INPDP restent à établir avant une mise en production.

### Brouillons d'ordonnance assistés

La génération LLM est uniquement serveur et utilise une API compatible Chat Completions. Configurez `LLM_PRESCRIPTION_ENDPOINT` (HTTPS), `LLM_PRESCRIPTION_API_KEY` et `LLM_PRESCRIPTION_MODEL`. Si ces paramètres sont absents, la génération répond `503`. La génération est réservée au médecin du rendez-vous, soit pendant le créneau d'un rendez-vous confirmé, soit après un rendez-vous terminé. Aucun identifiant de compte, rendez-vous ou dossier patient n'est envoyé. `MedicalNoteAnonymizer` masque les identifiants courants (champs nom/patient, noms précédés d'un titre, date de naissance explicite, téléphone, e-mail, NIR et adresses) avant l'appel ; il ne constitue pas une garantie de désidentification parfaite. Le médecin doit vérifier le texte anonymisé et choisir un fournisseur/juridiction/contrat autorisé pour des données de santé avant tout déploiement.

La consigne LLM interdit d'inventer médicaments ou posologies et impose un brouillon clairement marqué comme non validé. Le brouillon n'est jamais visible dans l'espace patient. Le médecin peut l'éditer ; chaque création, génération, modification et validation est conservée comme révision avec l'identifiant du compte acteur. Après validation, le patient peut télécharger un PDF standard de l'ordonnance, sans signature numérique.

### Téléconsultation vidéo

La route Angular `/teleconsultation/{appointmentId}` propose la caméra, le microphone, le partage d'écran, un chat temporaire en mémoire et la fin d'appel. L'application doit placer l'access token reçu du endpoint de connexion dans `sessionStorage` via `AccessTokenStore.setAccessToken()` ; il n'est pas passé dans l'URL. Le point `/ws` valide ce jeton sur `CONNECT`, puis limite les abonnements et messages STOMP aux deux participants liés au rendez-vous. Un participant ne peut rejoindre que pendant l'intervalle `[scheduledAt, scheduledAt + durationMinutes)` d'un rendez-vous `PENDING` ou `CONFIRMED`.

Les messages STOMP utilisent `/app/teleconsultations/{appointmentId}/{join|leave|signal}` et la salle `/topic/teleconsultations/{appointmentId}`. L'audio et la vidéo sont échangés en pair-à-pair via WebRTC ; le serveur ne les reçoit ni ne les stocke. Le chat et les descriptions de session transitent par la signalisation et ne sont pas persistés. Les origines STOMP doivent être configurées explicitement avec `CORS_ALLOWED_ORIGINS`. En production, terminez TLS (WSS/HTTPS), et fournissez un serveur TURN avec identifiants éphémères pour les réseaux restrictifs ; `TELEMED_API_BASE_URL` et `TELEMED_ICE_SERVERS` sont des tokens Angular surchargeables au bootstrap. La configuration par défaut n'inclut qu'un serveur STUN public et convient au développement, pas à une garantie de connectivité en production.

La plateforme reste un socle : chiffrement applicatif des dossiers au repos, audit réglementaire, consentement, conservation, conformité à la loi tunisienne n° 2004-63 et aux exigences de l'INPDP, gestion du consentement caméra/micro et procédures opérationnelles restent nécessaires avant tout usage clinique.

## Tests

```powershell
cd backend
mvn test
```

```powershell
cd frontend
npm test -- --watch=false
```
