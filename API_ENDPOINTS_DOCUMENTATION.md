# Documentation Complète des Endpoints API SettBack

## Vue d'ensemble

Cette documentation détaille tous les endpoints testés de l'API SettBack avec leurs contextes d'utilisation, DTOs complets, exemples de valeurs réelles pour l'intégration frontend, et gestion des rôles.

## Rôles et Permissions

- **CLIENT**: Utilisateur standard (peut gérer son profil, adresses, réservations)
- **ADMIN**: Administrateur (droits complets sur le système)

## 1. Authentification (Endpoints Publics)

### POST /api/auth/se-connecter-creer

**Rôle requis:** Aucun (public)

**Description:** Démarre le processus d'authentification unifié (connexion ou inscription)

**Quand l'utiliser:**
- Au début du processus de connexion/inscription
- Quand l'utilisateur saisit son numéro de téléphone

**Pourquoi l'utiliser:**
- Envoie un OTP par SMS pour vérifier l'identité
- Détermine automatiquement si c'est une connexion ou inscription
- Crée automatiquement un compte temporaire si nouveau

**Request DTO:**
```json
{
  "identifiant": "+221771234567"
}
```

**Response:**
```text
"OTP envoyé pour créer votre nouveau compte"
```
ou
```text
"OTP envoyé pour connexion à votre compte existant"
```

**Exemple de test réel:**
```json
{
  "identifiant": "+221772002022"
}
```

**Gestion d'erreurs:**
- 400: Numéro invalide
- 429: Trop de tentatives

### POST /api/auth/login

**Rôle requis:** Aucun (public)

**Description:** Finalise l'authentification avec le code OTP

**Quand l'utiliser:**
- Après réception de l'OTP par SMS
- Pour compléter le processus d'authentification

**Pourquoi l'utiliser:**
- Valide l'OTP et crée/connecte l'utilisateur
- Génère les tokens JWT pour les sessions
- Assigne automatiquement les rôles appropriés

**Request DTO:**
```json
{
  "identifiant": "+221771234567",
  "codeOtp": "123456"
}
```

**Response DTO:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyMDI4OTgxQHRlbXAuc2V0dC5zbiIsImlhdCI6MTc2ODg3MTMyNywiZXhwIjoxNzY4ODc5OTI3fQ...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyMDI4OTgxQHRlbXAuc2V0dC5zbiIsImlhdCI6MTc2ODg3MTMyNywiZXhwIjoxNzY5NDc2MTI3fQ...",
  "type": "Bearer",
  "expiresIn": 86400000
}
```

**Exemple de test réel:**
```json
{
  "identifiant": "+221772002022",
  "codeOtp": "023249"
}
```

### POST /api/auth/refresh

**Rôle requis:** Aucun (public)

**Description:** Rafraîchit le token d'accès expiré

**Quand l'utiliser:**
- Quand le token d'accès expire (toutes les 24h)
- Pour maintenir la session active

**Pourquoi l'utiliser:**
- Obtient un nouveau token sans reconnecter
- Utilise le refresh token (valide 7 jours)

**Request:**
```
POST /api/auth/refresh?refreshToken={refreshToken}
```

**Response:** Même structure que /login

**Exemple de test réel:**
```
?refreshToken=eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyMDI4OTgxQHRlbXAuc2V0dC5zbiIsImlhdCI6MTc2ODg3MTUzNiwiZXhwIjoxNzY5NDc2MzM2fQ...
```

## 2. Gestion du Profil Client

### GET /api/clients/profile

**Rôle requis:** CLIENT

**Description:** Récupère le profil complet de l'utilisateur connecté

**Quand l'utiliser:**
- Chargement initial du profil utilisateur
- Affichage des informations dans le dashboard

**Pourquoi l'utiliser:**
- Afficher les données personnelles
- Vérifier le statut de vérification
- Montrer les préférences utilisateur

**Headers requis:**
```
Authorization: Bearer {token}
```

**Request:** Aucun body

**Response DTO:**
```json
{
  "id": "b77f9a20-067f-4d2d-98a1-6881d6aa2e99",
  "nomComplet": "Client Test Modifié",
  "email": "user028981@temp.sett.sn",
  "numeroTelephone": "+221772002022",
  "languePreferee": "fr",
  "preferenceNotifications": true,
  "estVerifie": true,
  "dateCreation": "2026-01-20T00:40:00",
  "roles": ["CLIENT"]
}
```

### PUT /api/clients/profile

**Rôle requis:** CLIENT

**Description:** Modifie les informations du profil utilisateur

**Quand l'utiliser:**
- Lors de la modification des paramètres personnels
- Changement de numéro ou préférences

**Pourquoi l'utiliser:**
- Sauvegarder les modifications utilisateur
- Mettre à jour les préférences

**Headers requis:**
```
Authorization: Bearer {token}
```

**Request DTO:**
```json
{
  "nomComplet": "Nouveau Nom Complet",
  "numeroTelephone": "+221771234567",
  "languePreferee": "fr",
  "preferenceNotifications": false
}
```

**Response:** Même structure que GET /profile

**Exemple de test réel:**
```json
{
  "nomComplet": "Client Test Modifié",
  "numeroTelephone": "+221772002022",
  "languePreferee": "fr",
  "preferenceNotifications": true
}
```

## 3. Gestion des Adresses Client

### GET /api/clients/adresses

**Rôle requis:** CLIENT

**Description:** Liste toutes les adresses de l'utilisateur

**Quand l'utiliser:**
- Affichage de la liste d'adresses de livraison
- Sélection d'adresse pour une réservation

**Pourquoi l'utiliser:**
- Permettre à l'utilisateur de choisir une adresse
- Gérer plusieurs adresses de livraison

**Headers requis:**
```
Authorization: Bearer {token}
```

**Request:** Aucun

**Response:** Array d'adresses
```json
[
  {
    "id": 21,
    "libelle": "Maison Test",
    "latitude": 14.6937,
    "longitude": -17.4441,
    "details": "Près du marché Kermel",
    "ville": "Dakar",
    "quartier": "Plateau",
    "rue": "Rue de Test",
    "estPrincipale": true
  }
]
```

### POST /api/clients/adresses

**Rôle requis:** CLIENT

**Description:** Ajoute une nouvelle adresse de livraison

**Quand l'utiliser:**
- Lors de l'ajout d'une nouvelle adresse
- Configuration initiale du profil

**Pourquoi l'utiliser:**
- Sauvegarder les adresses de livraison
- Géolocalisation automatique via coordonnées GPS

**Headers requis:**
```
Authorization: Bearer {token}
```

**Request DTO:**
```json
{
  "libelle": "Bureau",
  "ville": "Dakar",
  "quartier": "Plateau",
  "rue": "Rue de la République",
  "latitude": 14.6937,
  "longitude": -17.4441,
  "details": "Immeuble jaune au coin"
}
```

**Response:** Adresse créée avec ID
```json
{
  "id": 22,
  "libelle": "Bureau",
  "latitude": 14.6937,
  "longitude": -17.4441,
  "details": "Immeuble jaune au coin",
  "ville": "Dakar",
  "quartier": "Plateau",
  "rue": "Rue de la République",
  "estPrincipale": false
}
```

## 4. Gestion des Réservations

### POST /api/reservations

**Rôle requis:** CLIENT

**Description:** Crée une nouvelle réservation de service

**Quand l'utiliser:**
- Lors de la commande d'un service de nettoyage
- Finalisation du processus de réservation

**Pourquoi l'utiliser:**
- Enregistrer la demande de service
- Lancer le workflow de paiement et assignation d'agent

**Headers requis:**
```
Authorization: Bearer {token}
```

**Request DTO:**
```json
{
  "clientId": "b77f9a20-067f-4d2d-98a1-6881d6aa2e99",
  "serviceId": 1,
  "datePlanifiee": "2026-01-25T10:00:00",
  "methodePaiement": "ORANGE_MONEY",
  "adresse": {
    "latitude": 14.6937,
    "longitude": -17.4441,
    "ville": "Dakar",
    "details": "Adresse de test"
  }
}
```

**Response:** Réservation créée
```json
{
  "id": "0ba40855-9f3f-4f4c-8fd4-44732f914a60",
  "numeroReservation": "RES1768871345569",
  "clientId": "b77f9a20-067f-4d2d-98a1-6881d6aa2e99",
  "serviceId": 1,
  "datePlanifiee": "2026-01-25T10:00:00",
  "statut": "EN_ATTENTE",
  "methodePaiement": "ORANGE_MONEY",
  "montantTotal": 25000,
  "dateCreation": "2026-01-20T01:09:06"
}
```

### GET /api/services/{id}/options

**Rôle requis:** CLIENT

**Description:** Récupère les options disponibles pour un service

**Quand l'utiliser:**
- Lors de la personnalisation d'un service
- Affichage des choix supplémentaires

**Pourquoi l'utiliser:**
- Permettre la sélection d'options (désinfection, etc.)
- Calculer le prix dynamique

**Headers requis:**
```
Authorization: Bearer {token}
```

**Request:**
- Path: {id} = ID du service

**Response:** Array d'options
```json
[
  {
    "id": 3,
    "identifiant": "antimite",
    "nom": "Traitement antimite",
    "description": "Protection contre les mites et insectes",
    "prixSupplementaire": 5000
  }
]
```

## 5. Gestion des Paiements

### GET /api/payments/methods

**Rôle requis:** Aucun

**Description:** Liste les méthodes de paiement disponibles

**Quand l'utiliser:**
- Affichage des options de paiement
- Configuration des paiements

**Pourquoi l'utiliser:**
- Montrer les moyens de paiement acceptés
- Afficher frais et limites

**Request:** Aucun

**Response:** Array des méthodes
```json
[
  {
    "code": "ORANGE_MONEY",
    "nom": "Orange Money",
    "frais": 500,
    "montantMin": 1000,
    "montantMax": 1000000
  },
  {
    "code": "WAVE",
    "nom": "Wave",
    "frais": 300,
    "montantMin": 500,
    "montantMax": 500000
  }
]
```

### GET /api/payments/history

**Rôle requis:** CLIENT

**Description:** Historique des paiements de l'utilisateur

**Quand l'utiliser:**
- Consultation des transactions passées
- Suivi des paiements

**Pourquoi l'utiliser:**
- Transparence sur les paiements effectués
- Historique des services payés

**Headers requis:**
```
Authorization: Bearer {token}
```

**Request:**
```
GET /api/payments/history?page=0&size=10
```

**Response:** Page de paiements
```json
{
  "content": [],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 0,
  "totalPages": 0
}
```

## 6. Administration (Endpoints ADMIN)

### GET /api/payments/stats/daily

**Rôle requis:** ADMIN

**Description:** Statistiques quotidiennes des paiements

**Quand l'utiliser:**
- Dashboard administrateur
- Rapports quotidiens

**Pourquoi l'utiliser:**
- Suivre les performances financières
- Analyser les tendances de paiement

**Headers requis:**
```
Authorization: Bearer {admin_token}
```

**Request:** Aucun

**Response:** Statistiques détaillées
```json
{
  "totalPaiements": 150,
  "montantTotal": 3750000,
  "moyenneParPaiement": 25000,
  "methodePlusUtilisee": "ORANGE_MONEY",
  "evolutionParRapportHier": 12.5
}
```

### GET /api/parameters

**Rôle requis:** ADMIN

**Description:** Paramètres système configurables

**Quand l'utiliser:**
- Configuration du système
- Modification des taux et commissions

**Pourquoi l'utiliser:**
- Gérer les paramètres globaux
- Ajuster les commissions et frais

**Headers requis:**
```
Authorization: Bearer {admin_token}
```

**Request:** Aucun

**Response:** Liste des paramètres
```json
[
  {
    "id": 1,
    "cle": "TAUX_COMMISSION_AGENT",
    "valeur": "0.15",
    "description": "Commission versée aux agents"
  },
  {
    "id": 2,
    "cle": "FRAIS_ORANGE_MONEY",
    "valeur": "500",
    "description": "Frais fixes Orange Money"
  }
]
```

### GET /api/admins

**Rôle requis:** ADMIN

**Description:** Liste paginée des administrateurs

**Quand l'utiliser:**
- Gestion des comptes admin
- Audit des accès administrateur

**Pourquoi l'utiliser:**
- Voir tous les administrateurs
- Gérer les permissions

**Headers requis:**
```
Authorization: Bearer {admin_token}
```

**Request:**
```
GET /api/admins?page=0&size=10
```

**Response:** Page d'admins
```json
{
  "content": [
    {
      "id": "dc481781-a9b3-4c35-a441-767839f15558",
      "nomComplet": "Admin Test",
      "email": "admin@test.sett.sn",
      "numeroTelephone": "+221771234568",
      "estSuperAdmin": true,
      "dateCreation": "2026-01-20T00:40:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 1
}
```

### GET /api/payments/pending

**Rôle requis:** ADMIN

**Description:** Paiements en attente de validation

**Quand l'utiliser:**
- Validation manuelle des paiements
- Gestion des transactions suspectes

**Pourquoi l'utiliser:**
- Traiter les paiements en attente
- Valider les transactions

**Headers requis:**
```
Authorization: Bearer {admin_token}
```

**Request:** Aucun

**Response:** Liste des paiements en attente
```json
[
  {
    "id": "payment-uuid",
    "reservationId": "res-uuid",
    "montant": 25000,
    "methode": "ORANGE_MONEY",
    "statut": "EN_ATTENTE",
    "dateCreation": "2026-01-20T01:00:00"
  }
]
```

## 7. Promotions

### GET /api/promotions

**Rôle requis:** Aucun

**Description:** Liste des promotions actives

**Quand l'utiliser:**
- Affichage des offres spéciales
- Page d'accueil avec promotions

**Pourquoi l'utiliser:**
- Montrer les réductions disponibles
- Attirer les clients avec offres

**Request:**
```
GET /api/promotions?page=0&size=10
```

**Response:** Page de promotions
```json
{
  "content": [
    {
      "id": 1,
      "titre": "Première commande -20%",
      "description": "Réduction de 20% sur votre première réservation",
      "reductionPourcentage": 20,
      "montantMin": 15000,
      "dateDebut": "2026-01-01",
      "dateFin": "2026-12-31",
      "estActive": true
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 1
}
```

## Codes d'erreur courants

- **401 Unauthorized**: Token manquant ou invalide
- **403 Forbidden**: Permissions insuffisantes
- **400 Bad Request**: Données invalides
- **404 Not Found**: Ressource inexistante
- **429 Too Many Requests**: Limite de taux dépassée
- **500 Internal Server Error**: Erreur serveur

## Sécurité et Authentification

- Tous les endpoints (sauf auth) nécessitent un token JWT
- Les rôles sont vérifiés automatiquement
- Les tokens expirent après 24h
- Refresh tokens valides 7 jours

## Pagination

Pour les endpoints paginés:
- `page`: numéro de page (0-based)
- `size`: éléments par page
- `sort`: tri (ex: `dateCreation,desc`)

## Intégration Frontend

1. **Authentification**: Commencer par `/api/auth/se-connecter-creer`
2. **Stockage**: Sauvegarder tokens dans localStorage/sessionStorage
3. **Headers**: Ajouter `Authorization: Bearer {token}` à chaque requête
4. **Refresh**: Intercepter 401 et utiliser `/api/auth/refresh`
5. **Erreurs**: Gérer les codes d'erreur pour UX appropriée

Cette documentation couvre tous les endpoints testés avec succès. Pour plus de détails, consultez Swagger UI sur `/swagger-ui.html`.
