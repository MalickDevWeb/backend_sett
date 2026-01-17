# 🚀 Guide de Démarrage - Sett Backend API

## 📋 Prérequis

- Java 17 LTS
- Maven 3.8+
- PostgreSQL (ou Neon Cloud)
- Port 8099 disponible

## ⚙️ Installation et Configuration

### 1. Configuration de la Base de Données

Modifier `application.yml` pour PostgreSQL/Neon:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-host:5432/sett_db
    username: your_username
    password: your_password
```

### 2. Configuration JWT

Les paramètres JWT sont dans `application-dev.yml`:

```yaml
spring:
  security:
    jwt:
      secret: VotreCleSecreteSuperSecure1234567890!@#$%^&*()
      expiration-ms: 86400000 # 24 heures
      refresh-expiration-ms: 604800000 # 7 jours
```

**⚠️ En production**: Utiliser des variables d'environnement ou HashiCorp Vault

### 3. Démarrer l'Application

```bash
# Installation des dépendances
mvn clean install

# Démarrer en développement
mvn spring-boot:run

# Ou en production
mvn clean package
java -jar target/sett-back-1.0.0.jar
```

L'application démarre sur `http://localhost:8099`

---

## 📚 Accès à la Documentation

### Swagger UI

```
http://localhost:8099/swagger-ui.html
```

Interface interactive pour tester les endpoints directement.

### OpenAPI Specification

```
http://localhost:8099/v3/api-docs           (JSON)
http://localhost:8099/v3/api-docs.yaml      (YAML)
```

---

## 🔐 Endpoints d'Authentification

### 1. Demander un OTP

```bash
POST /api/auth/request-otp
Content-Type: application/json

{
  "identifiant": "user@example.com"
}
```

**Réponse**:

```json
"OTP envoyé avec succès"
```

### 2. S'authentifier

```bash
POST /api/auth/login
Content-Type: application/json

{
  "identifiant": "user@example.com",
  "codeOtp": "123456"
}
```

**Réponse**:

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

### 3. Utiliser le Token

```bash
GET /api/protected-endpoint
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### 4. Rafraîchir le Token

```bash
POST /api/auth/refresh?refreshToken=...
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### 5. Se Déconnecter

```bash
POST /api/auth/logout
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

## 🧪 Tester avec cURL

### Exemple complet

```bash
# 1. Demander OTP
curl -X POST http://localhost:8099/api/auth/request-otp \
  -H "Content-Type: application/json" \
  -d '{"identifiant":"test@example.com"}'

# 2. S'authentifier (utiliser le code OTP reçu)
curl -X POST http://localhost:8099/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifiant":"test@example.com",
    "codeOtp":"123456"
  }' | tee response.json

# 3. Extraire le token
TOKEN=$(jq -r '.token' response.json)

# 4. Utiliser le token
curl -X GET http://localhost:8099/api/health \
  -H "Authorization: Bearer $TOKEN"

# 5. Se déconnecter
curl -X POST http://localhost:8099/api/auth/logout \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🔍 Vérifier le Démarrage

### Health Check

```bash
curl http://localhost:8099/api/health
```

**Réponse**:

```json
{
  "status": "UP",
  "message": "API is running"
}
```

### Logs

```bash
# En développement (terminal actif)
# Les logs s'affichent en direct

# En production
tail -f /var/log/sett-backend/application.log
```

---

## 🔧 Commandes Utiles

```bash
# Compiler uniquement
mvn clean compile

# Compiler et tester
mvn clean test

# Compiler et empaqueter
mvn clean package

# Nettoyer les artifacts
mvn clean

# Vérifier les dépendances
mvn dependency:tree

# Exécuter les tests
mvn test

# Générer le rapport de tests
mvn surefire-report:report
```

---

## 📊 Structure du Projet

```
sett_back/
├── src/main/java/malick/devweb/sett_back/
│   ├── controller/              # REST Controllers
│   ├── service/                 # Business Logic
│   ├── repository/              # Data Access
│   ├── entity/                  # JPA Entities
│   ├── dto/                     # Data Transfer Objects
│   ├── security/                # Security Components
│   └── core/config/             # Configuration Classes
├── src/main/resources/
│   ├── application.yml          # Configuration par défaut
│   ├── application-dev.yml      # Configuration développement
│   ├── application-prod.yml     # Configuration production
│   └── application-test.yml     # Configuration tests
├── src/test/                    # Tests unitaires/intégration
├── pom.xml                      # Configuration Maven
└── README.md                    # Ce fichier
```

---

## 🐛 Dépannage

### Application ne démarre pas

1. Vérifier que le port 8099 est disponible
2. Vérifier la connexion à la base de données
3. Consulter les logs pour les erreurs

```bash
# Vérifier le port
lsof -i :8099
# ou sur Linux
netstat -tlnp | grep 8099

# Tuer le processus si nécessaire
kill -9 <PID>
```

### Erreur de compilation

1. Vérifier que Java 17 est installé
2. Vérifier que Maven est à jour

```bash
java -version
mvn -version
```

### Swagger UI ne charge pas

1. Vérifier que l'application démarre correctement
2. Vérifier que SpringDoc OpenAPI est dans les dépendances
3. Accéder à `/swagger-ui.html`

### Erreurs d'authentification

1. Vérifier que l'utilisateur existe en base de données
2. Vérifier que le code OTP est correct (6 chiffres)
3. Vérifier que le token n'est pas expiré (24h)

---

## 📖 Documentation Complète

- **AUTHENTIFICATION_IMPLEMENTED.md** - Documentation technique complète
- **SWAGGER_DOCUMENTATION.md** - Guide Swagger détaillé
- **COMPLETION_SUMMARY.md** - Résumé du projet

---

## 🎯 Endpoints Disponibles

### Authentification

- `POST /api/auth/request-otp` - Demander un OTP
- `POST /api/auth/login` - S'authentifier
- `POST /api/auth/refresh` - Rafraîchir le token
- `POST /api/auth/logout` - Se déconnecter

### Health

- `GET /api/health` - Vérifier l'état de l'API

### Administration (requirenNon-authentifiée)

- Voir SWAGGER_DOCUMENTATION.md pour la liste complète

---

## 🔐 Sécurité

### Points Importants

- Tous les tokens JWT sont signés avec HS256
- Les tokens d'accès expirent après 24 heures
- Les refresh tokens expirent après 7 jours
- Les codes OTP expirent après 5 minutes
- Compte bloqué après 3 tentatives échouées

### En Production

- Utiliser HTTPS obligatoirement
- Stocker la clé JWT en variables d'environnement
- Implémenter le rate limiting
- Activer le logging et monitoring
- Utiliser CORS strictement

---

## 📞 Support

En cas de problème:

1. Vérifier les logs
2. Consulter la documentation Swagger
3. Vérifier la configuration
4. Tester avec curl ou Postman

---

**Version**: 1.0.0
**Dernière mise à jour**: 16 janvier 2026
**Maintaineur**: Sett Team

🎉 **Bienvenue dans Sett Backend API!**
