# 📋 LES ENDPOINTS DE CLIENT - GUIDE COMPLET

## 🎯 Vue d'ensemble

Ce document décrit **tous les endpoints accessibles aux clients** de l'API SettBack. Chaque endpoint est documenté avec :
- Description détaillée
- Rôles requis
- Exemples de requêtes curl
- Réponses attendues
- Codes d'erreur possibles

---

## 🔐 1. AUTHENTIFICATION (Endpoints Publics)

### 1.1 POST `/api/auth/se-connecter-creer`
**Demander un OTP pour connexion/inscription**

**Description :**
Endpoint unifié qui détecte automatiquement si l'utilisateur existe et envoie un OTP par SMS.

**Rôles requis :** Aucun (public)

**Paramètres :**
```json
{
  "identifiant": "+221771234567"  // Email ou téléphone
}
```

**Exemple de requête :**
```bash
curl -X POST "http://localhost:8099/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d '{
    "identifiant": "+221771234567"
  }'
```

**Réponse de succès (200) :**
```json
"OTP envoyé pour créer votre nouveau compte"
```
OU
```json
"OTP envoyé pour connexion à votre compte existant"
```

**Erreurs possibles :**
- `400` : Format d'identifiant invalide

---

### 1.2 POST `/api/auth/login`
**S'authentifier avec OTP**

**Description :**
Valide le code OTP et retourne les tokens JWT d'accès et de rafraîchissement.

**Rôles requis :** Aucun (public)

**Paramètres :**
```json
{
  "identifiant": "+221771234567",  // Même identifiant qu'à l'étape 1
  "codeOtp": "123456"              // Code à 6 chiffres reçu par SMS
}
```

**Exemple de requête :**
```bash
# Récupérer d'abord l'OTP dans les logs
tail -f app.log | grep "🔐 OTP généré"

# Puis s'authentifier
curl -X POST "http://localhost:8099/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "identifiant": "+221771234567",
    "codeOtp": "123456"
  }'
```

**Réponse de succès (200) :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "user123456@temp.sett.sn",
  "nomComplet": "Utilisateur",
  "typeUtilisateur": "CLIENT",
  "roles": ["CLIENT"]
}
```

**Erreurs possibles :**
- `400` : Code OTP invalide ou expiré
- `404` : Utilisateur non trouvé

---

### 1.3 POST `/api/auth/refresh`
**Rafraîchir le token d'accès**

**Description :**
Utilise un refresh token valide pour obtenir un nouveau token d'accès.

**Rôles requis :** Aucun (nécessite refresh token valide)

**Paramètres :**
- Query param : `refreshToken` (le refresh token reçu lors du login)

**Exemple de requête :**
```bash
curl -X POST "http://localhost:8099/api/auth/refresh?refreshToken=VOTRE_REFRESH_TOKEN"
```

**Réponse de succès (200) :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "user123456@temp.sett.sn",
  "nomComplet": "Utilisateur",
  "typeUtilisateur": "CLIENT",
  "roles": ["CLIENT"]
}
```

---

### 1.4 POST `/api/auth/logout`
**Se déconnecter**

**Description :**
Nettoie la session utilisateur côté serveur. **⚠️ IMPORTANT :** Dans un système JWT stateless, le token reste valide côté client jusqu'à expiration (24h). Cette endpoint nettoie seulement le contexte serveur.

**Rôles requis :** Utilisateur authentifié

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
```

**Exemple de requête :**
```bash
curl -X POST "http://localhost:8099/api/auth/logout" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**Réponse de succès (200) :**
```json
"Déconnexion réussie"
```

**⚠️ Note importante :**
Le token JWT reste valide côté client jusqu'à expiration. Pour une vraie "déconnexion" :
- Supprimer le token côté client (localStorage, cookies)
- Le token expirera automatiquement après 24h
- Utiliser un refresh token si nécessaire

---

## 👤 2. GESTION DU PROFIL CLIENT

### 2.1 GET `/api/clients/profile`
**Récupérer son profil**

**Description :**
Retourne toutes les informations du profil du client connecté.

**Rôles requis :** `CLIENT`

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
```

**Exemple de requête :**
```bash
curl -X GET "http://localhost:8099/api/clients/profile" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**Réponse de succès (200) :**
```json
{
  "id": "1",
  "nomComplet": "Jean Dupont",
  "email": "jean.dupont@example.com",
  "numeroTelephone": "+221771234567",
  "photoUrl": null,
  "estVerifie": true,
  "languePreferee": "fr",
  "preferenceNotifications": true,
  "nombreReservations": 0,
  "montantTotalDepense": 0.0,
  "clientDepuis": "2026-01-17",
  "noteMoyenne": null,
  "preferencesContact": null,
  "dateCreation": "2026-01-17T18:00:00.000Z",
  "dateModification": "2026-01-17T18:00:00.000Z",
  "dateDerniereConnexion": "2026-01-17T18:00:00.000Z",
  "adresses": []
}
```

---

### 2.2 PUT `/api/clients/profile`
**Modifier son profil**

**Description :**
Met à jour les informations personnelles du client connecté.

**Rôles requis :** `CLIENT`

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
Content-Type: application/json
```

**Paramètres :**
```json
{
  "nomComplet": "Jean Dupont Modifié",
  "email": "jean.dupont.modifie@example.com",
  "numeroTelephone": "+221771234567",
  "languePreferee": "fr",
  "preferenceNotifications": false
}
```

**Exemple de requête :**
```bash
curl -X PUT "http://localhost:8099/api/clients/profile" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "nomComplet": "Jean Dupont Modifié",
    "email": "jean.dupont.modifie@example.com",
    "numeroTelephone": "+221771234567",
    "languePreferee": "fr",
    "preferenceNotifications": false
  }'
```

**Réponse de succès (200) :** Profil mis à jour (même structure que GET)

**Erreurs possibles :**
- `400` : Données invalides
  ```json
  {
    "timestamp": "2026-01-17T19:21:48.567Z",
    "status": 400,
    "error": "Bad Request",
    "message": "Cet email est déjà utilisé",
    "type": "BUSINESS_VALIDATION_ERROR"
  }
  ```
- `409` : Email ou téléphone déjà utilisé
  ```json
  {
    "timestamp": "2026-01-17T19:21:48.567Z",
    "status": 409,
    "error": "Conflict",
    "message": "Cet email est déjà utilisé",
    "type": "BUSINESS_VALIDATION_ERROR"
  }
  ```

---

## 📍 3. GESTION DES ADRESSES

### 3.1 POST `/api/clients/adresses`
**Ajouter une nouvelle adresse**

**Description :**
Ajoute une adresse de livraison au profil du client.

**Rôles requis :** `CLIENT`

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
Content-Type: application/json
```

**Paramètres :**
```json
{
  "libelle": "Maison",
  "ville": "Dakar",
  "quartier": "Plateau",
  "rue": "Rue 10",
  "latitude": 14.6937,
  "longitude": -17.4441,
  "details": "Près du marché Kermel",
  "estPrincipale": true
}
```

**Exemple de requête :**
```bash
curl -X POST "http://localhost:8099/api/clients/adresses" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "libelle": "Maison",
    "ville": "Dakar",
    "quartier": "Plateau",
    "rue": "Rue 10",
    "latitude": 14.6937,
    "longitude": -17.4441,
    "details": "Près du marché Kermel",
    "estPrincipale": true
  }'
```

**Réponse de succès (200) :**
```json
{
  "id": 1,
  "libelle": "Maison",
  "latitude": 14.6937,
  "longitude": -17.4441,
  "details": "Près du marché Kermel",
  "ville": "Dakar",
  "quartier": "Plateau",
  "rue": "Rue 10",
  "estPrincipale": true,
  "instructionsSupplementaires": null,
  "dateCreation": "2026-01-17T18:00:00.000Z",
  "dateModification": "2026-01-17T18:00:00.000Z"
}
```

---

### 3.2 GET `/api/clients/adresses`
**Lister ses adresses**

**Description :**
Retourne la liste de toutes les adresses du client connecté.

**Rôles requis :** `CLIENT`

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
```

**Exemple de requête :**
```bash
curl -X GET "http://localhost:8099/api/clients/adresses" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**Réponse de succès (200) :**
```json
[
  {
    "id": 1,
    "libelle": "Maison",
    "latitude": 14.6937,
    "longitude": -17.4441,
    "details": "Près du marché Kermel",
    "ville": "Dakar",
    "quartier": "Plateau",
    "rue": "Rue 10",
    "estPrincipale": true,
    "instructionsSupplementaires": null,
    "dateCreation": "2026-01-17T18:00:00.000Z",
    "dateModification": "2026-01-17T18:00:00.000Z"
  }
]
```

---

### 3.3 PUT `/api/clients/adresses/{id}`
**Modifier une adresse**

**Description :**
Met à jour une adresse existante du client.

**Rôles requis :** `CLIENT`

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
Content-Type: application/json
```

**Paramètres :** Même structure que POST

**Exemple de requête :**
```bash
curl -X PUT "http://localhost:8099/api/clients/adresses/1" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "libelle": "Maison Modifiée",
    "ville": "Dakar",
    "quartier": "Plateau",
    "rue": "Rue 10 Modifiée",
    "latitude": 14.6937,
    "longitude": -17.4441,
    "details": "Près du marché Kermel - Modifié",
    "estPrincipale": true
  }'
```

**Réponse de succès (200) :** Adresse mise à jour

---

### 3.4 DELETE `/api/clients/adresses/{id}`
**Supprimer une adresse**

**Description :**
Supprime définitivement une adresse du client.

**Rôles requis :** `CLIENT`

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
```

**Exemple de requête :**
```bash
curl -X DELETE "http://localhost:8099/api/clients/adresses/1" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

**Réponse de succès (204) :** No Content

---

## 🆕 4. CRÉATION DE COMPTE

### 4.1 POST `/api/clients`
**Créer un nouveau compte client**

**Description :**
Permet à un utilisateur authentifié de créer un nouveau compte client.

**Rôles requis :** `ADMIN` ou `CLIENT`

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
Content-Type: application/json
```

**Paramètres :**
```json
{
  "nomComplet": "Nouveau Client",
  "email": "nouveau.client@example.com",
  "numeroTelephone": "+221772345678",
  "languePreferee": "fr",
  "preferenceNotifications": true
}
```

**Exemple de requête :**
```bash
curl -X POST "http://localhost:8099/api/clients" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "nomComplet": "Nouveau Client",
    "email": "nouveau.client@example.com",
    "numeroTelephone": "+221772345678",
    "languePreferee": "fr",
    "preferenceNotifications": true
  }'
```

**Réponse de succès (201) :** Nouveau client créé

---

## 🔒 5. ACCÈS À SES PROPRES DONNÉES

### 5.1 GET `/api/clients/{id}`
**Accéder à son propre profil**

**Description :**
Un client peut accéder à son propre profil via cet endpoint (vérification automatique).

**Rôles requis :** `CLIENT` (et doit être son propre ID)

**Headers requis :**
```
Authorization: Bearer VOTRE_TOKEN
```

**Exemple de requête :**
```bash
# Remplacer {id} par son propre ID de client
curl -X GET "http://localhost:8099/api/clients/123" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

### 5.2 GET `/api/clients/{clientId}/addresses`
**Accéder à ses propres adresses**

**Description :**
Un client peut accéder à ses propres adresses via cet endpoint.

**Rôles requis :** `CLIENT` (et doit être son propre clientId)

---

### 5.3 POST `/api/clients/{clientId}/addresses`
**Ajouter une adresse à son profil**

**Description :**
Un client peut ajouter une adresse à son propre profil.

**Rôles requis :** `CLIENT` (et doit être son propre clientId)

---

## 📊 6. RÉSUMÉ DES AUTORISATIONS

| Endpoint | Méthode | Rôles Requis | Description |
|----------|---------|--------------|-------------|
| `/api/auth/*` | POST | Public | Authentification |
| `/api/clients/profile` | GET, PUT | CLIENT | Profil personnel |
| `/api/clients/adresses` | GET, POST | CLIENT | Gestion adresses |
| `/api/clients/adresses/{id}` | PUT, DELETE | CLIENT | Modification adresses |
| `/api/clients` | POST | ADMIN, CLIENT | Création compte |
| `/api/clients/{id}` | GET | CLIENT* | Accès propriétaire |
| `/api/clients/{id}/addresses` | GET, POST | CLIENT* | Adresses propriétaires |

**(*)** Vérification automatique que c'est bien le propriétaire

---

## 🧪 7. FLUX DE TEST COMPLET

```bash
# 1. Demander un OTP
curl -X POST "http://localhost:8099/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d '{"identifiant": "+221771234568"}'

# 2. Récupérer l'OTP (regarder les logs)
tail -f app.log | grep "🔐 OTP généré"

# 3. S'authentifier
curl -X POST "http://localhost:8099/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"identifiant": "+221771234568", "codeOtp": "LE_CODE"}'

# 4. Utiliser les endpoints (remplacer TOKEN)
curl -X GET "http://localhost:8099/api/clients/profile" \
  -H "Authorization: Bearer TOKEN"

curl -X GET "http://localhost:8099/api/clients/adresses" \
  -H "Authorization: Bearer TOKEN"
```

---

## ⚠️ 8. CODES D'ERREUR COURANTS

| Code | Signification | Action |
|------|---------------|--------|
| `400` | Données invalides | Vérifier le format des paramètres |
| `401` | Non authentifié | Vérifier le token JWT |
| `403` | Accès refusé | Vérifier les rôles utilisateur |
| `404` | Ressource non trouvée | Vérifier l'ID |
| `409` | Conflit (email/téléphone existant) | Choisir un autre identifiant |

---

## 🔧 9. NOTES TECHNIQUES

- **Format téléphone :** `+221XXXXXXXXX` (indicatif + numéro)
- **Format email :** `user@domain.com`
- **Tokens JWT :** Expiration 24h (access) / 7 jours (refresh)
- **Rôles automatiques :** Nouveaux clients reçoivent `CLIENT`
- **Sécurité :** Vérification propriétaire automatique
- **Logs :** Tous les OTP sont tracés dans `app.log`
- **JWT Stateless :** Les tokens restent valides côté client jusqu'à expiration, même après logout serveur

---

## 📋 10. EXEMPLES D'ERREURS DÉTAILLÉES

Maintenant que le `GestionnaireExceptionsGlobal` est configuré, voici les **réponses d'erreur détaillées** que vous recevrez :

### Erreur de Validation (400)
```json
{
  "timestamp": "2026-01-17T19:21:48.567Z",
  "status": 400,
  "error": "Données invalides",
  "message": "Les données fournies ne respectent pas les contraintes de validation",
  "validationErrors": {
    "email": "Format d'email invalide",
    "numeroTelephone": "Le numéro de téléphone est obligatoire"
  },
  "type": "VALIDATION_ERROR"
}
```

### Email Déjà Utilisé (409)
```json
{
  "timestamp": "2026-01-17T19:21:48.567Z",
  "status": 409,
  "error": "Conflict",
  "message": "Cet email est déjà utilisé",
  "type": "BUSINESS_VALIDATION_ERROR"
}
```

### Téléphone Déjà Utilisé (409)
```json
{
  "timestamp": "2026-01-17T19:21:48.567Z",
  "status": 409,
  "error": "Conflict",
  "message": "Ce numéro de téléphone est déjà utilisé",
  "type": "BUSINESS_VALIDATION_ERROR"
}
```

### Ressource Non Trouvée (404)
```json
{
  "timestamp": "2026-01-17T19:21:48.567Z",
  "status": 404,
  "error": "Ressource non trouvée",
  "message": "Client non trouvé avec l'ID: 123",
  "type": "RESOURCE_NOT_FOUND"
}
```

### Accès Refusé (403)
```json
{
  "timestamp": "2026-01-17T19:21:48.567Z",
  "status": 403,
  "error": "Accès refusé",
  "message": "Vous n'avez pas les permissions nécessaires pour cette action",
  "type": "AUTHORIZATION_ERROR"
}
```

### Token Expiré (401)
```json
{
  "timestamp": "2026-01-17T19:21:48.567Z",
  "status": 401,
  "error": "Authentification échouée",
  "message": "Identifiants invalides ou token expiré",
  "type": "AUTHENTICATION_ERROR"
}
```

## 🎯 Avantages des Erreurs Détaillées

✅ **Débugging facilité** : Les développeurs savent exactement ce qui ne va pas
✅ **Messages clairs** : Plus besoin de deviner l'erreur
✅ **Codes HTTP appropriés** : 400, 409, 404, 403, 401 selon le type d'erreur
✅ **Types d'erreur** : Classification des erreurs pour le traitement côté client
✅ **Timestamps** : Traçabilité des erreurs

---

## 📞 11. SUPPORT

Pour toute question sur ces endpoints :
- Consulter les logs de l'application : `tail -f app.log`
- Vérifier Swagger UI : `http://localhost:8099/swagger-ui.html`
- Tester avec les exemples curl fournis

**Tous ces endpoints sont testés et fonctionnels ! ✅**
