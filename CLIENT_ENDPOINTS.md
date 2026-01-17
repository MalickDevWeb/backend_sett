# Endpoints Accessibles aux Clients

## 🎯 Vue d'ensemble

Les clients authentifiés avec le rôle `CLIENT` peuvent accéder aux endpoints suivants pour gérer leur profil et leurs données personnelles.

## 🔐 Authentification Requise

Tous les endpoints ci-dessous nécessitent un **token JWT valide** dans le header `Authorization: Bearer <token>`.

---

## 👤 1. GESTION DU PROFIL

### `GET /api/clients/profile`
- **Description** : Récupère le profil complet du client connecté
- **Rôle requis** : `CLIENT`
- **Réponse** : Données complètes du profil client

### `PUT /api/clients/profile`
- **Description** : Modifie les informations personnelles du client connecté
- **Rôle requis** : `CLIENT`
- **Body** : `RequeteModificationClient`
- **Réponse** : Profil mis à jour

---

## 📍 2. GESTION DES ADRESSES

### `POST /api/clients/adresses`
- **Description** : Ajoute une nouvelle adresse de livraison
- **Rôle requis** : `CLIENT`
- **Body** : `RequeteAjoutAdresse`
- **Réponse** : Nouvelle adresse créée

### `GET /api/clients/adresses`
- **Description** : Liste toutes les adresses du client connecté
- **Rôle requis** : `CLIENT`
- **Réponse** : Liste des adresses

### `PUT /api/clients/adresses/{id}`
- **Description** : Modifie une adresse existante
- **Rôle requis** : `CLIENT`
- **Body** : `RequeteAjoutAdresse`
- **Réponse** : Adresse mise à jour

### `DELETE /api/clients/adresses/{id}`
- **Description** : Supprime une adresse
- **Rôle requis** : `CLIENT`
- **Réponse** : 204 No Content

---

## 🔄 3. ACCÈS À SES PROPRES DONNÉES

### `GET /api/clients/{id}`
- **Description** : Accès à son propre profil (via vérification de sécurité)
- **Rôle requis** : `CLIENT` (et doit être son propre ID)
- **Réponse** : Données du profil

### `GET /api/clients/{clientId}/addresses`
- **Description** : Accès à ses propres adresses
- **Rôle requis** : `CLIENT` (et doit être son propre clientId)
- **Réponse** : Liste des adresses

### `POST /api/clients/{clientId}/addresses`
- **Description** : Ajouter une adresse à son propre profil
- **Rôle requis** : `CLIENT` (et doit être son propre clientId)
- **Body** : `RequeteAjoutAdresse`
- **Réponse** : Nouvelle adresse

---

## 📝 4. CRÉATION DE COMPTE

### `POST /api/clients`
- **Description** : Créer un nouveau compte client
- **Rôles requis** : `ADMIN` ou `CLIENT`
- **Body** : `RequeteCreationClient`
- **Réponse** : Nouveau client créé

---

## 🚫 5. ENDPOINTS NON ACCESSIBLES AUX CLIENTS

Les endpoints suivants nécessitent des rôles plus élevés :

### Administration (`ADMIN` uniquement) :
- `DELETE /api/clients/{id}` - Supprimer un client
- `PATCH /api/clients/{id}/activate` - Activer/désactiver
- `PATCH /api/clients/{id}/verify` - Vérifier un client

### Gestion (`ADMIN`, `AGENT`) :
- `GET /api/clients` - Liste paginée de tous les clients
- `GET /api/clients/phone/{numeroTelephone}` - Recherche par téléphone
- `GET /api/clients/email/{email}` - Recherche par email
- `PUT /api/clients/{id}` - Modifier n'importe quel client

---

## 🔑 6. AUTHENTIFICATION (Accessible sans rôle)

### `POST /api/auth/se-connecter-creer`
- **Description** : Demande OTP pour connexion/inscription
- **Rôles requis** : Aucun
- **Body** : `{"identifiant": "+221771234567"}`
- **Réponse** : Message de confirmation

### `POST /api/auth/login`
- **Description** : Authentification avec OTP
- **Rôles requis** : Aucun
- **Body** : `{"identifiant": "+221771234567", "codeOtp": "123456"}`
- **Réponse** : Token JWT + infos utilisateur

### `POST /api/auth/refresh`
- **Description** : Rafraîchir le token d'accès
- **Rôles requis** : Aucun (token refresh valide requis)

### `POST /api/auth/logout`
- **Description** : Déconnexion
- **Rôles requis** : Authentifié

---

## 📊 RÉSUMÉ DES AUTORISATIONS

| Endpoint | Méthode | Rôles Requis | Description |
|----------|---------|--------------|-------------|
| `/api/auth/*` | POST | Aucun | Authentification |
| `/api/clients/profile` | GET, PUT | CLIENT | Profil personnel |
| `/api/clients/adresses` | GET, POST | CLIENT | Gestion adresses |
| `/api/clients/adresses/{id}` | PUT, DELETE | CLIENT | Modification adresses |
| `/api/clients` | POST | ADMIN, CLIENT | Création compte |
| `/api/clients/*` | GET, PUT, DELETE | ADMIN, AGENT | Administration |

---

## 🧪 Test Rapide

```bash
# 1. Obtenir un token
curl -X POST "http://localhost:8099/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d '{"identifiant": "+221772002021"}'

# 2. S'authentifier (remplacer OTP)
curl -X POST "http://localhost:8099/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"identifiant": "+221772002021", "codeOtp": "VOTRE_OTP"}'

# 3. Accéder au profil
curl -X GET "http://localhost:8099/api/clients/profile" \
  -H "Authorization: Bearer VOTRE_TOKEN"
```

---

## 📝 Notes Importantes

- **Rôles automatiques** : Les nouveaux clients reçoivent automatiquement le rôle `CLIENT`
- **Sécurité** : Les clients ne peuvent accéder qu'à leurs propres données
- **JWT** : Le token doit être inclus dans tous les headers `Authorization`
- **Expiration** : Les tokens expirent après 24h (access) et 7 jours (refresh)
