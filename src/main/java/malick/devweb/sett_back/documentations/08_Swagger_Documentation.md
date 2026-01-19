# 📚 Documentation Swagger - Système d'Authentification

## 🎯 Accès à la Documentation

### URL d'Accès

- **Swagger UI Interactive**: [http://localhost:8099/swagger-ui.html](http://localhost:8099/swagger-ui.html)
- **OpenAPI JSON Spec**: [http://localhost:8099/v3/api-docs](http://localhost:8099/v3/api-docs)
- **OpenAPI YAML Spec**: [http://localhost:8099/v3/api-docs.yaml](http://localhost:8099/v3/api-docs.yaml)

---

## 🔐 Authentification

### Flux d'Authentification Complet

```
1. Demander OTP
    POST /api/auth/se-connecter-creer
    {
      "identifiant": "user@example.com"
    }
    ↓ Retour: "OTP envoyé avec succès"

2. S'authentifier avec OTP
   POST /api/auth/login
   {
     "identifiant": "user@example.com",
     "codeOtp": "123456"
   }
   ↓ Retour: JWT tokens + infos utilisateur

3. Utiliser le token d'accès
   GET /api/protected-endpoint
   Headers: Authorization: Bearer <access_token>

4. Rafraîchir le token (optionnel)
   POST /api/auth/refresh?refreshToken=<refresh_token>
   ↓ Retour: Nouveau access token

5. Se déconnecter
   POST /api/auth/logout
   Headers: Authorization: Bearer <access_token>
```

---

## 📋 Endpoints d'Authentification

### 1️⃣ Demander un OTP (SMS/Email)

**Endpoint**: `POST /api/auth/se-connecter-creer`

**Description**: Envoie un code OTP (One-Time Password) par SMS/Email pour l'authentification. Le code expire après 5 minutes.

**Request**:

```json
{
  "identifiant": "user@example.com"
}
```

**Response 200 (Succès)**:

```json
"OTP envoyé avec succès"
```

**Response 400 (Erreur)**:

```json
"Utilisateur non trouvé"
```

**Codes HTTP**:

- `200`: OTP envoyé avec succès
- `400`: Utilisateur non trouvé ou erreur d'envoi

---

### 2️⃣ S'authentifier avec OTP

**Endpoint**: `POST /api/auth/login`

**Description**: Authentifie un utilisateur en vérifiant son identifiant et le code OTP. Retourne un JWT access token et un refresh token.

**Request**:

```json
{
  "identifiant": "user@example.com",
  "codeOtp": "123456"
}
```

**Response 200 (Succès)**:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "email": "user@example.com",
  "nomComplet": "John Doe",
  "typeUtilisateur": "CLIENT",
  "roles": ["ROLE_CLIENT"]
}
```

**Response 400 (Erreur)**:

```json
"Code OTP invalide ou expiré"
```

**Response 404 (Non trouvé)**:

```json
"Utilisateur non trouvé"
```

**Codes HTTP**:

- `200`: Authentification réussie
- `400`: Code OTP invalide ou expiré
- `404`: Utilisateur non trouvé

---

### 3️⃣ Rafraîchir le Token d'Accès

**Endpoint**: `POST /api/auth/refresh`

**Description**: Renouvelle l'access token en utilisant le refresh token fourni.

**Query Parameters**:

- `refreshToken` (string): Le token de rafraîchissement obtenu lors de la connexion

**Response 200 (Succès)**:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "email": "user@example.com",
  "nomComplet": "John Doe",
  "typeUtilisateur": "CLIENT",
  "roles": ["ROLE_CLIENT"]
}
```

**Response 400 (Erreur)**:

```json
"Refresh token invalide ou expiré"
```

**Codes HTTP**:

- `200`: Token rafraîchi avec succès
- `400`: Refresh token invalide ou expiré

---

### 4️⃣ Se Déconnecter

**Endpoint**: `POST /api/auth/logout`

**Description**: Invalide la session de l'utilisateur actuellement authentifié.

**Headers**:

```
Authorization: Bearer <access_token>
```

**Response 200 (Succès)**:

```json
"Déconnexion réussie"
```

**Response 401 (Non autorisé)**:

```json
"Vous devez être authentifié"
```

**Codes HTTP**:

- `200`: Déconnexion réussie
- `401`: Vous devez être authentifié

---

## 🔑 Tokens JWT

### Access Token

- **Type**: Bearer Token (JWT)
- **Durée de validité**: 24 heures
- **Algorithme**: HS256
- **Usage**: Accéder aux endpoints protégés
- **Header requis**: `Authorization: Bearer <token>`

**Exemple d'utilisation**:

```bash
curl -X GET http://localhost:8099/api/protected-endpoint \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### Refresh Token

- **Durée de validité**: 7 jours
- **Usage**: Renouveler l'access token sans se réauthentifier
- **Endpoint**: `POST /api/auth/refresh?refreshToken=<token>`

---

## 🔐 Schéma de Sécurité

**Type**: Bearer Authentication (JWT)

**Format**: `Authorization: Bearer <token>`

**Description**: Pour accéder aux endpoints protégés, incluez votre JWT token dans le header `Authorization` avec le préfixe `Bearer `.

**Dans Swagger UI**:

1. Cliquez sur le bouton "Authorize" en haut à droite
2. Entrez votre token (sans le préfixe "Bearer ")
3. Cliquez "Authorize"
4. Les requêtes suivantes incluront automatiquement le token

---

## 📊 Codes OTP

- **Longueur**: 6 chiffres
- **Format**: `[0-9]{6}`
- **Durée de validité**: 5 minutes
- **Tentatives autorisées**: 3 avant blocage
- **Méthode d'envoi**: SMS ou Email

---

## 👥 Rôles et Autorisations

### Types d'Utilisateurs

- **CLIENT**: Accès aux fonctionnalités client
- **AGENT**: Accès aux fonctionnalités agent
- **ADMIN**: Accès à tous les endpoints

### Dans la Réponse d'Authentification

```json
{
  "typeUtilisateur": "CLIENT", // Type d'utilisateur
  "roles": ["ROLE_CLIENT"] // Array de rôles
}
```

---

## 🧪 Tester les Endpoints

### Option 1: Swagger UI Interactif

1. Ouvrir [http://localhost:8099/swagger-ui.html](http://localhost:8099/swagger-ui.html)
2. Cliquer sur un endpoint
3. Cliquer sur "Try it out"
4. Remplir les paramètres
5. Cliquer sur "Execute"

### Option 2: cURL

**Demander un OTP**:

```bash
curl -X POST http://localhost:8099/api/auth/se-connecter-creer \
  -H "Content-Type: application/json" \
  -d '{"identifiant": "user@example.com"}'
```

**S'authentifier**:

```bash
curl -X POST http://localhost:8099/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifiant": "user@example.com",
    "codeOtp": "123456"
  }'
```

**Rafraîchir le token**:

```bash
curl -X POST "http://localhost:8099/api/auth/refresh?refreshToken=<refresh_token>" \
  -H "Authorization: Bearer <access_token>"
```

**Se déconnecter**:

```bash
curl -X POST http://localhost:8099/api/auth/logout \
  -H "Authorization: Bearer <access_token>"
```

### Option 3: Postman/Insomnia

1. Importer la spécification OpenAPI: http://localhost:8099/v3/api-docs
2. Les endpoints et schémas seront automatiquement importés
3. Configurer l'authentification Bearer dans les headers
4. Tester les endpoints

---

## 📈 Configuration Spring Boot

### Propriétés JWT (application.yml)

```yaml
spring:
  security:
    jwt:
      secret: VotreCleSecreteSuperSecure1234567890!@#$%^&*()
      expiration-ms: 86400000 # 24 heures
      refresh-expiration-ms: 604800000 # 7 jours
```

### Propriétés OpenAPI (SpringDoc)

```yaml
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html
    operations-sorter: method # Trier par GET, POST, etc.
    tags-sorter: alpha # Trier les tags alphabétiquement
    use-root-path: true
```

---

## 🛠️ Composants Implémentés

### Services

- **ServiceOTP**: Génération, validation et gestion des codes OTP
- **ServiceAuthentification**: Logique d'authentification et gestion des tokens
- **JwtUtil**: Génération et validation des tokens JWT

### Contrôleurs

- **ControleurAuthentification**: Endpoints REST (request-otp, login, refresh, logout)

### DTOs

- **RequeteDemandeOTP**: Demande d'OTP
- **RequeteAuthentification**: Demande d'authentification avec OTP
- **ReponseAuthentification**: Réponse avec tokens et infos utilisateur

### Sécurité

- **JwtAuthenticationFilter**: Filtre de validation JWT
- **SecurityConfig**: Configuration Spring Security
- **UserDetailsServiceImpl**: Service de chargement des détails utilisateur

---

## 🔗 Fichiers de Configuration

- OpenAPI: `/src/main/java/malick/devweb/sett_back/core/config/openApi/OpenApiConfig.java`
- JWT Config: `/src/main/java/malick/devweb/sett_back/core/config/SecurityConfig.java`
- Application: `/src/main/resources/application.yml`

---

## 📖 Documentation Complète

Pour plus de détails sur l'implémentation:

- Voir [AUTHENTIFICATION_IMPLEMENTED.md](./AUTHENTIFICATION_IMPLEMENTED.md)

---

## ✅ Statut

- ✅ Endpoints d'authentification: Tous fonctionnels
- ✅ Documentation Swagger: Complète et accessible
- ✅ Schémas JSON: Entièrement documentés
- ✅ Sécurité JWT: Implémentée et testée
- ✅ Gestion OTP: Opérationnelle avec blocage
- ✅ Tests d'intégration: Tous réussis

---

**Dernière mise à jour**: 16 janvier 2026
**Version API**: 1.0.0
**Port**: 8099
