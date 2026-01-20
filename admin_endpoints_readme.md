# Documentation Complète des 37 Endpoints Administrateur - SettBack API

## Vue d'ensemble

Cette documentation détaille les 37 endpoints accessibles aux administrateurs de l'API SettBack. Tous ces endpoints nécessitent un token JWT valide avec le rôle `ADMIN`.

**Authentification requise :**
```
Authorization: Bearer {admin_token}
```

**Rôles autorisés :** ADMIN uniquement

---

## 1. GESTION DES CLIENTS

### POST /api/clients
**Créer un compte client**

**Contexte :** Permet à l'admin de créer manuellement un compte client dans le système.

**Pourquoi l'utiliser :**
- Créer des comptes clients pour des demandes spéciales
- Importer des clients depuis d'autres systèmes
- Corriger des problèmes de création automatique

**Request DTO :**
```json
{
  "nomComplet": "string",
  "email": "string",
  "numeroTelephone": "+221771234567",
  "languePreferee": "fr",
  "preferenceNotifications": true
}
```

**Response DTO :**
```json
{
  "id": "uuid",
  "nomComplet": "string",
  "email": "string",
  "numeroTelephone": "+221771234567",
  "languePreferee": "fr",
  "preferenceNotifications": true,
  "estVerifie": true,
  "dateCreation": "2026-01-20T10:00:00"
}
```

**Exemple :**
```bash
curl -X POST "http://localhost:8099/api/clients" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "nomComplet": "Jean Dupont",
    "email": "jean.dupont@email.com",
    "numeroTelephone": "+221771234567",
    "languePreferee": "fr",
    "preferenceNotifications": true
  }'
```

---

## 2. GESTION DES OPTIONS DE SERVICE

### POST /api/services/{id}/options
**Créer une option pour un service**

**Contexte :** Ajouter des options personnalisables à un service existant (ex: désinfection, pressing express).

**Pourquoi l'utiliser :**
- Étendre les fonctionnalités des services
- Créer des options premium
- Personnaliser l'offre selon les demandes clients

**Request DTO :**
```json
{
  "identifiant": "string",
  "nom": "string",
  "description": "string",
  "prix": 0.0,
  "dureeAjoutMinutes": 0
}
```

**Response DTO :**
```json
{
  "id": 1,
  "identifiant": "desinfection",
  "nom": "Traitement désinfection",
  "description": "Désinfection complète du linge",
  "prix": 5000.0,
  "dureeAjoutMinutes": 30,
  "estActive": true
}
```

**Exemple :**
```bash
curl -X POST "http://localhost:8099/api/services/1/options" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "identifiant": "desinfection",
    "nom": "Traitement désinfection",
    "description": "Désinfection complète du linge",
    "prix": 5000.0,
    "dureeAjoutMinutes": 30
  }'
```

### PUT /api/options/{id}
**Modifier une option**

**Contexte :** Mettre à jour les informations d'une option existante.

**Pourquoi l'utiliser :**
- Ajuster les prix selon l'inflation
- Corriger des informations erronées
- Mettre à jour les descriptions

**Request DTO :**
```json
{
  "identifiant": "string",
  "nom": "string",
  "description": "string",
  "prix": 0.0,
  "dureeAjoutMinutes": 0
}
```

**Response :** Même structure que POST

### PATCH /api/options/{id}/activate
**Activer/désactiver une option**

**Contexte :** Contrôler la disponibilité d'une option sans la supprimer.

**Pourquoi l'utiliser :**
- Désactiver temporairement une option
- Gérer la disponibilité saisonnière
- Maintenir l'historique des réservations

**Request :** Aucun body
**Response :** Option mise à jour

**Exemple :**
```bash
curl -X PATCH "http://localhost:8099/api/options/1/activate" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### DELETE /api/options/{id}
**Supprimer une option**

**Contexte :** Supprimer définitivement une option du système.

**Pourquoi l'utiliser :**
- Nettoyer les options obsolètes
- Corriger des doublons
- Supprimer des options non utilisées

**Request :** Aucun
**Response :** 204 No Content

---

## 3. GESTION DES RÉSERVATIONS

### GET /api/reservations
**Lister toutes les réservations**

**Contexte :** Vue d'ensemble de toutes les réservations du système.

**Pourquoi l'utiliser :**
- Superviser l'activité globale
- Identifier les réservations problématiques
- Analyser les tendances

**Request :**
```
GET /api/reservations?page=0&size=10&sort=dateCreation,desc
```

**Response DTO :**
```json
{
  "content": [
    {
      "id": "uuid",
      "numeroReservation": "RES1768871345569",
      "clientId": "uuid",
      "serviceId": 1,
      "statut": "EN_ATTENTE",
      "datePlanifiee": "2026-01-25T10:00:00",
      "montantTotal": 25000,
      "dateCreation": "2026-01-20T10:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 150
}
```

### GET /api/reservations/status/{statut}
**Réservations par statut**

**Contexte :** Filtrer les réservations selon leur état (EN_ATTENTE, CONFIRMEE, EN_COURS, TERMINEE, ANNULEE).

**Pourquoi l'utiliser :**
- Prioriser les réservations en attente
- Suivre les réservations en cours
- Analyser les annulations

**Request :**
```
GET /api/reservations/status/EN_ATTENTE?page=0&size=10
```

**Response :** Même structure que GET /api/reservations

### PATCH /api/reservations/{id}/confirm
**Confirmer une réservation**

**Contexte :** Valider une réservation et l'assigner à un agent disponible.

**Pourquoi l'utiliser :**
- Approuver les réservations après vérification
- Déclencher l'assignation automatique d'agent
- Confirmer la disponibilité du service

**Request :** Aucun
**Response :** Réservation mise à jour avec statut CONFIRMEE

### PATCH /api/reservations/{id}/payment-status?statut={statut}
**Changer le statut de paiement**

**Contexte :** Mettre à jour manuellement le statut de paiement d'une réservation.

**Pourquoi l'utiliser :**
- Corriger des erreurs de paiement
- Traiter les paiements hors ligne
- Gérer les remboursements

**Request :**
```
PATCH /api/reservations/uuid/payment-status?statut=PAYE
```

**Response :** Réservation mise à jour

### POST /api/reservations/{id}/notes?notes={notes}
**Ajouter des notes à une réservation**

**Contexte :** Ajouter des commentaires ou instructions spéciales pour l'agent.

**Pourquoi l'utiliser :**
- Communiquer des instructions spéciales
- Noter des problèmes particuliers
- Garder un historique des interventions

**Request :**
```
POST /api/reservations/uuid/notes?notes=Client%20demande%20lavage%20express
```

**Response :** 200 OK

---

## 4. GESTION DES AGENTS

### GET /api/agents
**Lister tous les agents**

**Contexte :** Vue d'ensemble de tous les agents du système.

**Pourquoi l'utiliser :**
- Gérer l'équipe d'agents
- Superviser les performances
- Assigner des tâches

**Request :**
```
GET /api/agents?page=0&size=10&sort=nomComplet,asc
```

**Response DTO :**
```json
{
  "content": [
    {
      "id": 1,
      "nomComplet": "Agent Test",
      "numeroTelephone": "+221774567890",
      "email": "agent@test.sett.sn",
      "statut": "DISPONIBLE",
      "vehicule": "Voiture",
      "salaireBase": 200000.0,
      "commissionPourcentage": 15.0,
      "dateCreation": "2026-01-20T10:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 25
}
```

### POST /api/agents
**Créer un nouvel agent**

**Contexte :** Ajouter un nouvel agent à l'équipe.

**Pourquoi l'utiliser :**
- Agrandir l'équipe selon la demande
- Remplacer des agents partis
- Étendre la couverture géographique

**Request DTO :**
```json
{
  "nomComplet": "string",
  "numeroTelephone": "+221771234567",
  "email": "string",
  "vehicule": "string",
  "salaireBase": 0.0,
  "commissionPourcentage": 0.0
}
```

**Response :** Agent créé avec ID

### GET /api/agents/{id}
**Détails d'un agent**

**Contexte :** Informations complètes sur un agent spécifique.

**Pourquoi l'utiliser :**
- Consulter le profil détaillé
- Vérifier les informations de contact
- Analyser les performances individuelles

**Response :** Objet agent complet

### GET /api/agents/{id}/reservations
**Réservations d'un agent**

**Contexte :** Historique des réservations assignées à un agent.

**Pourquoi l'utiliser :**
- Évaluer la charge de travail
- Analyser les performances
- Planifier les interventions

**Response :** Liste des réservations de l'agent

### PUT /api/agents/{id}
**Modifier un agent**

**Contexte :** Mettre à jour les informations d'un agent.

**Pourquoi l'utiliser :**
- Corriger des informations erronées
- Mettre à jour les coordonnées
- Ajuster le salaire ou commission

**Request DTO :** Même structure que POST (champs optionnels)

### PATCH /api/agents/{id}/status?statut={statut}
**Changer le statut d'un agent**

**Contexte :** Mettre à jour la disponibilité d'un agent (DISPONIBLE, OCCUPE, INDISPONIBLE).

**Pourquoi l'utiliser :**
- Gérer la disponibilité en temps réel
- Marquer un agent en congé
- Signaler des problèmes techniques

**Request :**
```
PATCH /api/agents/1/status?statut=OCCUPE
```

### PATCH /api/agents/{id}/location?latitude={lat}&longitude={lng}
**Mettre à jour la localisation**

**Contexte :** Mettre à jour la position GPS d'un agent.

**Pourquoi l'utiliser :**
- Suivre les agents en temps réel
- Optimiser l'assignation des tâches
- Calculer les temps de trajet

**Request :**
```
PATCH /api/agents/1/location?latitude=14.6937&longitude=-17.4441
```

### DELETE /api/agents/{id}
**Supprimer un agent**

**Contexte :** Retirer un agent du système.

**Pourquoi l'utiliser :**
- Gérer les départs d'agents
- Nettoyer les comptes inactifs
- Maintenir une équipe active

---

## 5. GESTION DES PAIEMENTS

### GET /api/payments/stats/daily
**Statistiques de paiement journalier**

**Contexte :** Résumé des paiements de la journée en cours.

**Pourquoi l'utiliser :**
- Suivre les revenus quotidiens
- Identifier les problèmes de paiement
- Analyser les méthodes de paiement utilisées

**Response DTO :**
```json
{
  "totalPaiements": 45,
  "montantTotal": 1125000,
  "moyenneParPaiement": 25000,
  "methodePlusUtilisee": "ORANGE_MONEY",
  "evolutionParRapportHier": 12.5
}
```

### GET /api/payments/pending
**Paiements en attente de validation**

**Contexte :** Liste des paiements nécessitant une validation manuelle.

**Pourquoi l'utiliser :**
- Traiter les paiements suspects
- Valider les transactions importantes
- Résoudre les problèmes de paiement

**Response :** Array de paiements en attente

### POST /api/payments/test
**Paiement de test**

**Contexte :** Créer un paiement fictif pour les tests.

**Pourquoi l'utiliser :**
- Tester le système de paiement
- Démontrer les fonctionnalités
- Former les nouveaux administrateurs

**Request DTO :**
```json
{
  "montant": 25000,
  "methodePaiement": "ORANGE_MONEY",
  "description": "Paiement test"
}
```

### PUT /api/payments/{id}
**Modifier un paiement**

**Contexte :** Corriger les informations d'un paiement.

**Pourquoi l'utiliser :**
- Corriger des erreurs de saisie
- Ajuster les montants
- Modifier les méthodes de paiement

### POST /api/payments/{id}/refund
**Effectuer un remboursement**

**Contexte :** Rembourser un paiement existant.

**Pourquoi l'utiliser :**
- Traiter les demandes de remboursement
- Corriger des erreurs de facturation
- Gérer les annulations de service

**Request DTO :**
```json
{
  "montantRemboursement": 25000.0,
  "raison": "Service annulé",
  "methodeRemboursement": "ORANGE_MONEY"
}
```

### PATCH /api/payments/{id}/status?statut={statut}
**Forcer le statut d'un paiement**

**Contexte :** Changer manuellement le statut d'un paiement.

**Pourquoi l'utiliser :**
- Résoudre les problèmes de synchronisation
- Traiter les paiements hors ligne
- Corriger les erreurs système

---

## 6. GESTION DES ADMINISTRATEURS

### GET /api/admins
**Lister tous les administrateurs**

**Contexte :** Vue d'ensemble de tous les comptes administrateur.

**Pourquoi l'utiliser :**
- Gérer les accès administrateur
- Auditer les comptes admin
- Superviser l'équipe admin

**Response :** Liste paginée des administrateurs

### POST /api/admins
**Créer un nouvel administrateur**

**Contexte :** Ajouter un nouveau compte administrateur.

**Pourquoi l'utiliser :**
- Accueillir de nouveaux administrateurs
- Créer des comptes de secours
- Déléguer des responsabilités

**Request DTO :**
```json
{
  "nomComplet": "string",
  "email": "string",
  "numeroTelephone": "+221771234567",
  "motDePasse": "string",
  "estSuperAdmin": false,
  "permissions": [...]
}
```

### PUT /api/admins/{id}
**Modifier un administrateur**

**Contexte :** Mettre à jour les informations ou permissions d'un admin.

**Pourquoi l'utiliser :**
- Changer les permissions
- Mettre à jour les coordonnées
- Réinitialiser les mots de passe

### DELETE /api/admins/{id}
**Supprimer un administrateur**

**Contexte :** Retirer l'accès administrateur.

**Pourquoi l'utiliser :**
- Gérer les départs d'employés
- Révoquer les accès compromis
- Nettoyer les comptes inactifs

---

## 7. GESTION DES PARAMÈTRES SYSTÈME

### GET /api/parameters
**Lister tous les paramètres**

**Contexte :** Vue d'ensemble de tous les paramètres système configurables.

**Pourquoi l'utiliser :**
- Auditer la configuration système
- Identifier les paramètres à ajuster
- Documenter les réglages actuels

**Response :** Array de paramètres

### GET /api/parameters/{cle}
**Paramètre spécifique**

**Contexte :** Valeur détaillée d'un paramètre particulier.

**Pourquoi l'utiliser :**
- Vérifier la valeur actuelle
- Comprendre l'impact d'un paramètre
- Préparer une modification

**Response :** Objet paramètre complet

### POST /api/parameters
**Créer un paramètre**

**Contexte :** Ajouter un nouveau paramètre système.

**Pourquoi l'utiliser :**
- Étendre la configuration système
- Ajouter de nouvelles fonctionnalités
- Personnaliser le comportement

**Request DTO :**
```json
{
  "cle": "string",
  "valeur": "string",
  "type": "STRING|NUMBER|BOOLEAN",
  "categorie": "GENERAL|PAYMENT|COMMISSION",
  "description": "string"
}
```

### PUT /api/parameters/{cle}
**Modifier un paramètre**

**Contexte :** Changer la valeur d'un paramètre existant.

**Pourquoi l'utiliser :**
- Ajuster les commissions
- Modifier les frais
- Changer les limites

**Request DTO :**
```json
{
  "valeur": "nouvelle_valeur"
}
```

### DELETE /api/parameters/{cle}
**Supprimer un paramètre**

**Contexte :** Retirer un paramètre du système.

**Pourquoi l'utiliser :**
- Nettoyer les paramètres obsolètes
- Simplifier la configuration
- Corriger des erreurs

### GET /api/parameters/category/{categorie}
**Paramètres par catégorie**

**Contexte :** Grouper les paramètres par domaine fonctionnel.

**Pourquoi l'utiliser :**
- Gérer les paramètres par thème
- Faciliter la navigation
- Organiser la configuration

---

## 8. GESTION DES PROMOTIONS

### POST /api/promotions
**Créer une promotion**

**Contexte :** Ajouter une nouvelle offre promotionnelle.

**Pourquoi l'utiliser :**
- Booster les ventes
- Fidéliser les clients
- Tester de nouvelles offres

**Request DTO :**
```json
{
  "code": "string",
  "nom": "string",
  "description": "string",
  "reductionPourcentage": 0.0,
  "dateDebut": "2026-01-01T00:00:00",
  "dateFin": "2026-12-31T23:59:59",
  "utilisationsMax": 0,
  "montantMin": 0.0
}
```

### PUT /api/promotions/{id}
**Modifier une promotion**

**Contexte :** Ajuster les conditions d'une promotion existante.

**Pourquoi l'utiliser :**
- Étendre la durée d'une promo
- Ajuster les réductions
- Corriger les conditions

### DELETE /api/promotions/{id}
**Supprimer une promotion**

**Contexte :** Retirer une promotion du système.

**Pourquoi l'utiliser :**
- Terminer une campagne promotionnelle
- Supprimer les offres expirées
- Nettoyer les promotions inactives

---

## 9. STATISTIQUES ET RAPPORTS

### GET /api/stats/dashboard
**Tableau de bord général**

**Contexte :** Vue d'ensemble des métriques clés du système.

**Pourquoi l'utiliser :**
- Avoir une vue globale des performances
- Identifier les tendances
- Prendre des décisions stratégiques

**Response DTO :**
```json
{
  "totalClients": 1250,
  "totalReservations": 3400,
  "chiffreAffaires": 85000000,
  "reservationsAujourdHui": 45,
  "tauxSatisfaction": 4.2,
  "agentsActifs": 25
}
```

### GET /api/stats/revenue
**Statistiques des revenus**

**Contexte :** Analyse détaillée des revenus par période et critères.

**Pourquoi l'utiliser :**
- Analyser la rentabilité
- Identifier les périodes creuses
- Planifier les investissements

**Request :**
```
GET /api/stats/revenue?dateDebut=2026-01-01&dateFin=2026-01-31&groupBy=service
```

**Response :** Données de revenus agrégées

### GET /api/stats/clients
**Statistiques des clients**

**Contexte :** Analyse du comportement et de la démographie clients.

**Pourquoi l'utiliser :**
- Comprendre la base client
- Adapter l'offre commerciale
- Mesurer la fidélisation

### GET /api/stats/agents
**Performance des agents**

**Contexte :** Évaluation des performances individuelles et collectives.

**Pourquoi l'utiliser :**
- Motiver les agents performants
- Identifier les besoins de formation
- Optimiser l'organisation

### GET /api/stats/services
**Popularité des services**

**Contexte :** Analyse de la demande par service.

**Pourquoi l'utiliser :**
- Adapter l'offre de services
- Investir dans les services populaires
- Développer de nouveaux services

### GET /api/stats/export
**Export des données statistiques**

**Contexte :** Télécharger des rapports détaillés pour analyse externe.

**Pourquoi l'utiliser :**
- Créer des rapports pour la direction
- Alimenter des outils de BI
- Archiver les données historiques

**Request :**
```
GET /api/stats/export?type=revenue&format=csv&dateDebut=2026-01-01&dateFin=2026-01-31
```

**Response :** Fichier CSV ou Excel

---

## Codes d'erreur courants

- **401 Unauthorized**: Token manquant ou expiré
- **403 Forbidden**: Permissions insuffisantes
- **404 Not Found**: Ressource inexistante
- **400 Bad Request**: Données invalides
- **409 Conflict**: Conflit (email déjà utilisé, etc.)
- **500 Internal Server Error**: Erreur serveur

## Bonnes pratiques

1. **Toujours tester en développement** avant la production
2. **Utiliser la pagination** pour les listes importantes
3. **Vérifier les permissions** avant les opérations sensibles
4. **Logger les actions importantes** pour l'audit
5. **Utiliser les filtres et tris** pour optimiser les recherches

## Support

Pour toute question concernant ces endpoints, consultez :
- La documentation Swagger : `http://localhost:8099/swagger-ui.html`
- Les logs d'application pour le debugging
- L'équipe technique pour les problèmes complexes
