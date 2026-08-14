# TP Spring – Authentification (Basic + JWT)

Application d'inscription à un événement, réalisée avec **Spring Boot 3 / Spring Security / Spring Data JPA**.

exigences du TP :

1. Ajout de l'authentification dans l'application d'inscription à un événement.
2. Authentification **HTTP Basic** pour l'application web (pages Thymeleaf).
3. Authentification **JWT** pour les API REST (`/api/**`).
4. Authentification des utilisateurs **stockés en base de données** (H2, via Spring Data JPA + BCrypt).

Deux utilisateurs sont créés automatiquement au démarrage :

| Utilisateur | Mot de passe   | Rôle  |
|-------------|----------------|-------|
| Souleymane  | souleymane123  | USER  |
| Najad       | najad123       | ADMIN |

---

## 1. Architecture du projet

```
event-registration-app/
├── pom.xml
└── src/main/java/sn/esmt/mpisi2/eventapp/
    ├── EventAppApplication.java
    ├── model/            (User, Role, Event, Registration)
    ├── repository/       (UserRepository, EventRepository, RegistrationRepository)
    ├── security/         (SecurityConfig, JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService)
    ├── controller/       (WebController, EventRestController, AuthController)
    ├── dto/              (LoginRequest, LoginResponse, EventRequest)
    └── config/           (DataInitializer)
└── src/main/resources/
    ├── application.properties
    ├── templates/        (events.html, event-details.html, event-form.html)
    └── static/css/style.css
```

---

## 2. Lancer l'application

```bash
cd event-registration-app
mvn spring-boot:run
```

## 3. Tester l'authentification Basic (application web)

1. Ouvrir `http://localhost:8080/events` dans le navigateur.
2. Le navigateur affiche une pop-up d'authentification Basic.
3. Se connecter avec `Najad` / `najad123` (ADMIN) → bouton **"+ Nouvel
   événement"** et bouton **"Supprimer"** visibles.
4. Se déconnecter et se reconnecter avec `Souleymane` / `souleymane123` (USER) → seule
   l'inscription à un événement est possible, pas de création/suppression
   (accès refusé avec 403 si on force l'URL `/events/new`).

Avec `curl` :

```bash
# Sans authentification -> 401
curl -i http://localhost:8080/events

# Avec authentification Basic
curl -i -u Souleymane:souleymane123 http://localhost:8080/events
curl -i -u Najad:najad123 http://localhost:8080/events/new
```

---

## 4. Tester l'authentification JWT (API REST)

### a) Obtenir un token

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"Souleymane","password":"souleymane123"}'
```

Réponse :

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "Souleymane",
  "role": "ROLE_USER"
}
```

### b) Utiliser le token pour appeler l'API

```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."

# Lister les événements (USER ou ADMIN)
curl -i http://localhost:8080/api/events \
  -H "Authorization: Bearer $TOKEN"

# S'inscrire à un événement (id=1)
curl -i -X POST http://localhost:8080/api/events/1/register \
  -H "Authorization: Bearer $TOKEN"

# Sans token -> 401
curl -i http://localhost:8080/api/events
```

### c) Tester le contrôle des rôles

```bash
# Login en tant qu'admin
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"Najad","password":"najad123"}'

ADMIN_TOKEN="..."

# Créer un événement (ADMIN uniquement)
curl -i -X POST http://localhost:8080/api/events \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Workshop Docker","description":"Initiation a Docker","location":"ESMT","eventDate":"2026-09-01T10:00:00"}'

# Meme requete avec le token de Souleymane (USER) -> 403 Forbidden
curl -i -X POST http://localhost:8080/api/events \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Test","description":"...","location":"...","eventDate":"2026-09-01T10:00:00"}'
```
Pour les captures voir le dossier captures
---

