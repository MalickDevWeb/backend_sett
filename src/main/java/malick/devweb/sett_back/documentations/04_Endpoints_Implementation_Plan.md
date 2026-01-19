# 📋 Plan d'Implémentation des Endpoints - Sett Backend

> Document basé sur mesEntity.md - Classement par priorité stratégique

---

## 🎯 Résumé Exécutif

**Total d'endpoints à implémenter**: 86 endpoints
**Entités principales**: 9 (Client, Adresse, Service, OptionService, Reservation, Agent, Paiement, Admin, Paramètre)
**Phases d'implémentation**: 4 phases stratégiques

---

# 📊 PHASE 1 - CRITIQUE (Semaine 1)

> **Priorité**: TRÈS ÉLEVÉE
> **Impact**: Fonctionnalités core de l'application
> **Endpoints**: 24

## 1.1 Client Management - 8 endpoints

### Récupération des Clients

```
[PRIORITY: P0 - CRITICAL]
GET /api/clients
├─ Description: Récupérer tous les clients avec pagination
├─ Méthode: getAll()
├─ Query Params: page, size, sort, searchTerm
├─ Response: Page<Client>
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200, 400, 401

[PRIORITY: P0 - CRITICAL]
GET /api/clients/{id}
├─ Description: Récupérer les détails d'un client spécifique
├─ Méthode: getById(Long id)
├─ Path Params: id (Long)
├─ Response: Client + Adresses + Réservations
├─ Auth: ADMIN, AGENT, CLIENT (self)
└─ Status Codes: 200, 404, 401

[PRIORITY: P0 - CRITICAL]
GET /api/clients/phone/{numeroTelephone}
├─ Description: Chercher un client par numéro de téléphone
├─ Méthode: findByNumeroTelephone(String)
├─ Path Params: numeroTelephone
├─ Response: Client
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200, 404

[PRIORITY: P0 - CRITICAL]
GET /api/clients/email/{email}
├─ Description: Chercher un client par email
├─ Méthode: findByEmail(String)
├─ Path Params: email
├─ Response: Client
├─ Auth: ADMIN, AGENT, CLIENT (self)
└─ Status Codes: 200, 404
```

### Gestion des Clients

```
[PRIORITY: P0 - CRITICAL]
POST /api/clients
├─ Description: Créer un nouveau client
├─ Méthode: create(RequeteCreationClient)
├─ Body: { numeroTelephone, nomComplet, email }
├─ Response: Client + 201
├─ Auth: ADMIN, CLIENT (self-registration)
└─ Status Codes: 201, 400, 409 (duplicate phone)

[PRIORITY: P0 - CRITICAL]
PUT /api/clients/{id}
├─ Description: Modifier les informations d'un client
├─ Méthode: update(Long id, RequeteUpdateClient)
├─ Path Params: id
├─ Body: { nomComplet, email, numeroTelephone }
├─ Response: Client + 200
├─ Auth: ADMIN, CLIENT (self)
└─ Status Codes: 200, 404, 400, 409

[PRIORITY: P0 - CRITICAL]
DELETE /api/clients/{id}
├─ Description: Supprimer (désactiver) un client
├─ Méthode: delete(Long id)
├─ Path Params: id
├─ Response: 204
├─ Auth: ADMIN
└─ Status Codes: 204, 404, 400

[PRIORITY: P1 - HIGH]
PATCH /api/clients/{id}/activate
├─ Description: Activer/désactiver un compte client
├─ Méthode: toggleActive(Long id, Boolean actif)
├─ Path Params: id
├─ Body: { estActif: Boolean }
├─ Response: Client + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404

[PRIORITY: P1 - HIGH]
PATCH /api/clients/{id}/verify
├─ Description: Marquer un client comme vérifié
├─ Méthode: verify(Long id)
├─ Path Params: id
├─ Response: Client + 200
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200, 404
```

---

## 1.2 Adresse Management - 6 endpoints

```
[PRIORITY: P0 - CRITICAL]
GET /api/clients/{clientId}/adresses
├─ Description: Lister toutes les adresses d'un client
├─ Méthode: getAddressesByClient(Long clientId)
├─ Path Params: clientId
├─ Response: List<Adresse>
├─ Auth: ADMIN, AGENT, CLIENT (self)
└─ Status Codes: 200, 404

[PRIORITY: P0 - CRITICAL]
DELETE /api/clients/{clientId}/adresses/{adresseId}
├─ Description: Récupérer une adresse spécifique
├─ Méthode: getById(Long id)
├─ Path Params: id
├─ Response: Adresse
├─ Auth: ADMIN, AGENT, CLIENT (owner)
└─ Status Codes: 200, 404

[PRIORITY: P0 - CRITICAL]
POST /api/clients/{clientId}/addresses
├─ Description: Ajouter une nouvelle adresse pour un client
├─ Méthode: create(Long clientId, RequeteCreationAdresse)
├─ Path Params: clientId
├─ Body: { libelle, latitude, longitude, details, estPrincipale }
├─ Response: Adresse + 201
├─ Auth: ADMIN, CLIENT (self)
└─ Status Codes: 201, 400, 404

[PRIORITY: P0 - CRITICAL]
PUT /api/addresses/{id}
├─ Description: Modifier une adresse
├─ Méthode: update(Long id, RequeteUpdateAdresse)
├─ Path Params: id
├─ Body: { libelle, latitude, longitude, details, estPrincipale }
├─ Response: Adresse + 200
├─ Auth: ADMIN, CLIENT (owner)
└─ Status Codes: 200, 404, 400

[PRIORITY: P1 - HIGH]
DELETE /api/addresses/{id}
├─ Description: Supprimer une adresse
├─ Méthode: delete(Long id)
├─ Path Params: id
├─ Response: 204
├─ Auth: ADMIN, CLIENT (owner)
└─ Status Codes: 204, 404

[PRIORITY: P1 - HIGH]
PATCH /api/addresses/{id}/set-primary
├─ Description: Définir une adresse comme adresse principale
├─ Méthode: setPrimary(Long id)
├─ Path Params: id
├─ Response: Adresse + 200
├─ Auth: ADMIN, CLIENT (owner)
└─ Status Codes: 200, 404
```

---

## 1.3 Service Management - 10 endpoints

```
[PRIORITY: P0 - CRITICAL]
GET /api/services
├─ Description: Lister tous les services (avec filtrage)
├─ Méthode: getAll(Pageable, Optional<String> categorie)
├─ Query Params: page, size, categorie, sort
├─ Response: Page<Service>
├─ Auth: PUBLIC
└─ Status Codes: 200

[PRIORITY: P0 - CRITICAL]
GET /api/services/popular
├─ Description: Récupérer les services populaires
├─ Méthode: getPopular(int limit)
├─ Query Params: limit (default: 10)
├─ Response: List<Service>
├─ Auth: PUBLIC
└─ Status Codes: 200

[PRIORITY: P0 - CRITICAL]
GET /api/services/{id}
├─ Description: Récupérer les détails d'un service
├─ Méthode: getById(Long id)
├─ Path Params: id
├─ Response: Service + Options + Images
├─ Auth: PUBLIC
└─ Status Codes: 200, 404

[PRIORITY: P1 - HIGH]
GET /api/services/category/{categorie}
├─ Description: Récupérer services par catégorie
├─ Méthode: getByCategorie(String categorie, Pageable)
├─ Path Params: categorie
├─ Query Params: page, size
├─ Response: Page<Service>
├─ Auth: PUBLIC
└─ Status Codes: 200

[PRIORITY: P1 - HIGH]
GET /api/services/search
├─ Description: Rechercher des services par mot-clé
├─ Méthode: search(String keyword, Pageable)
├─ Query Params: keyword, page, size
├─ Response: Page<Service>
├─ Auth: PUBLIC
└─ Status Codes: 200

[PRIORITY: P0 - CRITICAL]
POST /api/services
├─ Description: Créer un nouveau service
├─ Méthode: create(RequeteCreationService)
├─ Body: { titre, categorie, description, prixBase, dureeMinutes, images, etiquettes }
├─ Response: Service + 201
├─ Auth: ADMIN
└─ Status Codes: 201, 400

[PRIORITY: P1 - HIGH]
PUT /api/services/{id}
├─ Description: Modifier un service
├─ Méthode: update(Long id, RequeteUpdateService)
├─ Path Params: id
├─ Body: { titre, categorie, description, prixBase, dureeMinutes, images, etiquettes }
├─ Response: Service + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404, 400

[PRIORITY: P1 - HIGH]
DELETE /api/services/{id}
├─ Description: Supprimer un service
├─ Méthode: delete(Long id)
├─ Path Params: id
├─ Response: 204
├─ Auth: ADMIN
└─ Status Codes: 204, 404

[PRIORITY: P1 - HIGH]
PATCH /api/services/{id}/activate
├─ Description: Activer/désactiver un service
├─ Méthode: toggleActive(Long id)
├─ Path Params: id
├─ Response: Service + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404

[PRIORITY: P2 - MEDIUM]
PATCH /api/services/{id}/popular
├─ Description: Marquer/démarquer un service comme populaire
├─ Méthode: togglePopular(Long id)
├─ Path Params: id
├─ Response: Service + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404
```

---

# 📊 PHASE 2 - IMPORTANTE (Semaine 2)

> **Priorité**: ÉLEVÉE
> **Impact**: Gestion des réservations et options
> **Endpoints**: 28

## 2.1 Option Service Management - 6 endpoints

```
[PRIORITY: P1 - HIGH]
GET /api/services/{serviceId}/options
├─ Description: Lister toutes les options d'un service
├─ Méthode: getOptionsByService(Long serviceId)
├─ Path Params: serviceId
├─ Response: List<OptionService>
├─ Auth: PUBLIC
└─ Status Codes: 200, 404

[PRIORITY: P1 - HIGH]
GET /api/options/{id}
├─ Description: Récupérer une option spécifique
├─ Méthode: getById(Long id)
├─ Path Params: id
├─ Response: OptionService
├─ Auth: PUBLIC
└─ Status Codes: 200, 404

[PRIORITY: P1 - HIGH]
POST /api/services/{serviceId}/options
├─ Description: Ajouter une option à un service
├─ Méthode: create(Long serviceId, RequeteCreationOptionService)
├─ Path Params: serviceId
├─ Body: { identifiant, nom, description, prix, dureeAjoutMinutes }
├─ Response: OptionService + 201
├─ Auth: ADMIN
└─ Status Codes: 201, 400, 404

[PRIORITY: P1 - HIGH]
PUT /api/options/{id}
├─ Description: Modifier une option de service
├─ Méthode: update(Long id, RequeteUpdateOptionService)
├─ Path Params: id
├─ Body: { identifiant, nom, description, prix, dureeAjoutMinutes }
├─ Response: OptionService + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404, 400

[PRIORITY: P2 - MEDIUM]
DELETE /api/options/{id}
├─ Description: Supprimer une option
├─ Méthode: delete(Long id)
├─ Path Params: id
├─ Response: 204
├─ Auth: ADMIN
└─ Status Codes: 204, 404

[PRIORITY: P2 - MEDIUM]
PATCH /api/options/{id}/activate
├─ Description: Activer/désactiver une option
├─ Méthode: toggleActive(Long id)
├─ Path Params: id
├─ Response: OptionService + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404
```

## 2.2 Reservation Management - 16 endpoints

```
[PRIORITY: P0 - CRITICAL]
GET /api/reservations
├─ Description: Lister les réservations avec filtrage
├─ Méthode: getAll(Pageable, Optional<String> statut, Optional<Long> clientId)
├─ Query Params: page, size, statut, clientId, dateDebut, dateFin
├─ Response: Page<Reservation>
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200

[PRIORITY: P0 - CRITICAL]
GET /api/clients/{clientId}/reservations
├─ Description: Lister les réservations d'un client
├─ Méthode: getByClient(Long clientId, Pageable)
├─ Path Params: clientId
├─ Query Params: page, size, statut
├─ Response: Page<Reservation>
├─ Auth: ADMIN, AGENT, CLIENT (self)
└─ Status Codes: 200, 404

[PRIORITY: P0 - CRITICAL]
GET /api/reservations/{id}
├─ Description: Récupérer les détails d'une réservation
├─ Méthode: getById(Long id)
├─ Path Params: id
├─ Response: Reservation + Client + Service + Options + Paiement
├─ Auth: ADMIN, AGENT, CLIENT (owner)
└─ Status Codes: 200, 404

[PRIORITY: P0 - CRITICAL]
POST /api/reservations
├─ Description: Créer une nouvelle réservation
├─ Méthode: create(RequeteCreationReservation)
├─ Body: {
│   serviceId,
│   clientId,
│   datePlanifiee,
│   adresse: { latitude, longitude, details },
│   options: [optionIds],
│   methodePaiement
│ }
├─ Response: Reservation + 201
├─ Auth: ADMIN, CLIENT (self service)
└─ Status Codes: 201, 400, 404

[PRIORITY: P0 - CRITICAL]
PUT /api/reservations/{id}
├─ Description: Modifier une réservation (si EN_ATTENTE)
├─ Méthode: update(Long id, RequeteUpdateReservation)
├─ Path Params: id
├─ Body: { datePlanifiee, adresse, options, methodePaiement }
├─ Response: Reservation + 200
├─ Auth: ADMIN, CLIENT (self)
└─ Status Codes: 200, 404, 400, 409

[PRIORITY: P0 - CRITICAL]
PATCH /api/reservations/{id}/confirm
├─ Description: Confirmer une réservation
├─ Méthode: confirm(Long id)
├─ Path Params: id
├─ Response: Reservation + 200
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200, 404, 409

[PRIORITY: P0 - CRITICAL]
PATCH /api/reservations/{id}/cancel
├─ Description: Annuler une réservation
├─ Méthode: cancel(Long id, String raison)
├─ Path Params: id
├─ Body: { raison }
├─ Response: Reservation + 200
├─ Auth: ADMIN, AGENT, CLIENT (self)
└─ Status Codes: 200, 404, 409

[PRIORITY: P1 - HIGH]
PATCH /api/reservations/{id}/assign-agent
├─ Description: Assigner un agent à une réservation
├─ Méthode: assignAgent(Long id, Long agentId)
├─ Path Params: id
├─ Body: { agentId }
├─ Response: Reservation + 200
├─ Auth: ADMIN, AGENT (dispatcher)
└─ Status Codes: 200, 404, 409

[PRIORITY: P1 - HIGH]
PATCH /api/reservations/{id}/start
├─ Description: Démarrer le service (EN_COURS)
├─ Méthode: startService(Long id)
├─ Path Params: id
├─ Response: Reservation + 200
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200, 404, 409

[PRIORITY: P1 - HIGH]
PATCH /api/reservations/{id}/complete
├─ Description: Terminer une réservation
├─ Méthode: complete(Long id)
├─ Path Params: id
├─ Response: Reservation + 200
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200, 404, 409

[PRIORITY: P1 - HIGH]
PATCH /api/reservations/{id}/payment-status
├─ Description: Mettre à jour le statut de paiement
├─ Méthode: updatePaymentStatus(Long id, String statut)
├─ Path Params: id
├─ Body: { statutPaiement: PAYE|ECHOUE|REMBOURSE }
├─ Response: Reservation + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404

[PRIORITY: P1 - HIGH]
GET /api/reservations/agent/{agentId}
├─ Description: Lister les réservations assignées à un agent
├─ Méthode: getByAgent(Long agentId, Pageable)
├─ Path Params: agentId
├─ Query Params: page, size, statut
├─ Response: Page<Reservation>
├─ Auth: ADMIN, AGENT (self)
└─ Status Codes: 200, 404

[PRIORITY: P2 - MEDIUM]
GET /api/reservations/status/{statut}
├─ Description: Lister les réservations par statut
├─ Méthode: getByStatut(String statut, Pageable)
├─ Path Params: statut
├─ Query Params: page, size
├─ Response: Page<Reservation>
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200

[PRIORITY: P2 - MEDIUM]
GET /api/reservations/date-range
├─ Description: Lister les réservations dans une plage de dates
├─ Méthode: getByDateRange(LocalDateTime debut, LocalDateTime fin, Pageable)
├─ Query Params: dateDebut, dateFin, page, size
├─ Response: Page<Reservation>
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200

[PRIORITY: P2 - MEDIUM]
POST /api/reservations/{id}/notes
├─ Description: Ajouter des notes à une réservation
├─ Méthode: addNote(Long id, String note)
├─ Path Params: id
├─ Body: { note }
├─ Response: Reservation + 200
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200, 404

[PRIORITY: P2 - MEDIUM]
DELETE /api/reservations/{id}
├─ Description: Supprimer complètement une réservation
├─ Méthode: delete(Long id)
├─ Path Params: id
├─ Response: 204
├─ Auth: ADMIN (only if EN_ATTENTE)
└─ Status Codes: 204, 404, 409
```

## 2.3 Agent Management - 6 endpoints

```
[PRIORITY: P1 - HIGH]
GET /api/agents
├─ Description: Lister tous les agents
├─ Méthode: getAll(Pageable, Optional<String> statut)
├─ Query Params: page, size, statut
├─ Response: Page<Agent>
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200

[PRIORITY: P1 - HIGH]
GET /api/agents/{id}
├─ Description: Récupérer les détails d'un agent
├─ Méthode: getById(Long id)
├─ Path Params: id
├─ Response: Agent + Localisation + Stats
├─ Auth: ADMIN, AGENT (self)
└─ Status Codes: 200, 404

[PRIORITY: P1 - HIGH]
POST /api/agents
├─ Description: Créer un nouvel agent
├─ Méthode: create(RequeteCreationAgent)
├─ Body: { nomComplet, numeroTelephone, email, vehicule }
├─ Response: Agent + 201
├─ Auth: ADMIN
└─ Status Codes: 201, 400, 409

[PRIORITY: P1 - HIGH]
PUT /api/agents/{id}
├─ Description: Modifier un agent
├─ Méthode: update(Long id, RequeteUpdateAgent)
├─ Path Params: id
├─ Body: { nomComplet, email, vehicule }
├─ Response: Agent + 200
├─ Auth: ADMIN, AGENT (self)
└─ Status Codes: 200, 404, 400

[PRIORITY: P2 - MEDIUM]
PATCH /api/agents/{id}/status
├─ Description: Mettre à jour le statut d'un agent
├─ Méthode: updateStatus(Long id, String statut)
├─ Path Params: id
├─ Body: { statut: DISPONIBLE|OCCUPE|HORS_LIGNE|EN_PAUSE }
├─ Response: Agent + 200
├─ Auth: ADMIN, AGENT (self)
└─ Status Codes: 200, 404

[PRIORITY: P2 - MEDIUM]
PATCH /api/agents/{id}/location
├─ Description: Mettre à jour la localisation d'un agent
├─ Méthode: updateLocation(Long id, Double latitude, Double longitude)
├─ Path Params: id
├─ Body: { latitude, longitude }
├─ Response: Agent + 200
├─ Auth: ADMIN, AGENT (self)
└─ Status Codes: 200, 404
```

---

# 📊 PHASE 3 - IMPORTANTE (Semaine 3)

> **Priorité**: MOYENNE
> **Impact**: Gestion des paiements et statistiques
> **Endpoints**: 20

## 3.1 Payment Management - 8 endpoints

```
[PRIORITY: P1 - HIGH]
GET /api/payments
├─ Description: Lister tous les paiements avec filtrage
├─ Méthode: getAll(Pageable, Optional<String> statut)
├─ Query Params: page, size, statut, dateDebut, dateFin
├─ Response: Page<Paiement>
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P1 - HIGH]
GET /api/payments/{id}
├─ Description: Récupérer les détails d'un paiement
├─ Méthode: getById(Long id)
├─ Path Params: id
├─ Response: Paiement + Reservation
├─ Auth: ADMIN, CLIENT (owner reservation)
└─ Status Codes: 200, 404

[PRIORITY: P1 - HIGH]
GET /api/reservations/{reservationId}/payment
├─ Description: Récupérer le paiement lié à une réservation
├─ Méthode: getByReservation(Long reservationId)
├─ Path Params: reservationId
├─ Response: Paiement
├─ Auth: ADMIN, CLIENT (owner)
└─ Status Codes: 200, 404

[PRIORITY: P1 - HIGH]
POST /api/payments
├─ Description: Créer un nouveau paiement
├─ Méthode: create(RequeteCreationPaiement)
├─ Body: {
│   reservationId,
│   montant,
│   methodePaiement,
│   reference (optional)
│ }
├─ Response: Paiement + 201
├─ Auth: ADMIN, CLIENT (self reservation)
└─ Status Codes: 201, 400, 404

[PRIORITY: P1 - HIGH]
PATCH /api/payments/{id}/confirm
├─ Description: Confirmer un paiement
├─ Méthode: confirm(Long id, String referenceTransaction)
├─ Path Params: id
├─ Body: { referenceTransaction, dateConfirmation }
├─ Response: Paiement + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404, 409

[PRIORITY: P1 - HIGH]
PATCH /api/payments/{id}/reject
├─ Description: Rejeter un paiement
├─ Méthode: reject(Long id, String raison)
├─ Path Params: id
├─ Body: { raison }
├─ Response: Paiement + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404, 409

[PRIORITY: P2 - MEDIUM]
PATCH /api/payments/{id}/refund
├─ Description: Rembourser un paiement
├─ Méthode: refund(Long id)
├─ Path Params: id
├─ Response: Paiement + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404, 409

[PRIORITY: P2 - MEDIUM]
GET /api/payments/method/{methode}
├─ Description: Récupérer les paiements par méthode
├─ Méthode: getByMethode(String methode, Pageable)
├─ Path Params: methode (ORANGE_MONEY, WAVE, ESPECES)
├─ Query Params: page, size
├─ Response: Page<Paiement>
├─ Auth: ADMIN
└─ Status Codes: 200
```

## 3.2 Statistics & Analytics - 12 endpoints

```
[PRIORITY: P2 - MEDIUM]
GET /api/statistics/dashboard
├─ Description: Récupérer les stats du dashboard
├─ Méthode: getDashboardStats()
├─ Response: {
│   totalClients,
│   totalReservations,
│   totalRevenue,
│   reservationsEnCours,
│   agentsActifs
│ }
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200

[PRIORITY: P2 - MEDIUM]
GET /api/statistics/clients
├─ Description: Statistiques clients (total, actifs, vérifiés)
├─ Méthode: getClientStats(Optional<LocalDate> dateDebut)
├─ Query Params: dateDebut, dateFin
├─ Response: ClientStats
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P2 - MEDIUM]
GET /api/statistics/reservations
├─ Description: Statistiques réservations (par statut, par période)
├─ Méthode: getReservationStats(LocalDate debut, LocalDate fin)
├─ Query Params: dateDebut, dateFin
├─ Response: ReservationStats
├─ Auth: ADMIN, AGENT
└─ Status Codes: 200

[PRIORITY: P2 - MEDIUM]
GET /api/statistics/revenue
├─ Description: Statistiques revenu (par période, par service)
├─ Méthode: getRevenueStats(LocalDate debut, LocalDate fin)
├─ Query Params: dateDebut, dateFin, groupBy
├─ Response: RevenueStats
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P2 - MEDIUM]
GET /api/statistics/services
├─ Description: Statistiques services (les plus demandés, revenus)
├─ Méthode: getServiceStats()
├─ Response: List<ServiceStats>
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P2 - MEDIUM]
GET /api/statistics/agents
├─ Description: Statistiques agents (missions, notes, performance)
├─ Méthode: getAgentStats()
├─ Response: List<AgentStats>
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P3 - LOW]
GET /api/statistics/agents/{agentId}
├─ Description: Statistiques détaillées pour un agent
├─ Méthode: getAgentDetailedStats(Long agentId)
├─ Path Params: agentId
├─ Response: AgentDetailStats
├─ Auth: ADMIN, AGENT (self)
└─ Status Codes: 200, 404

[PRIORITY: P3 - LOW]
GET /api/statistics/payment-methods
├─ Description: Statistiques par méthode de paiement
├─ Méthode: getPaymentMethodStats(LocalDate debut, LocalDate fin)
├─ Query Params: dateDebut, dateFin
├─ Response: PaymentMethodStats
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P3 - LOW]
GET /api/statistics/hourly
├─ Description: Statistiques horaires des réservations
├─ Méthode: getHourlyStats(LocalDate date)
├─ Query Params: date
├─ Response: HourlyStats
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P3 - LOW]
GET /api/statistics/daily
├─ Description: Statistiques journalières pour une période
├─ Méthode: getDailyStats(LocalDate debut, LocalDate fin)
├─ Query Params: dateDebut, dateFin
├─ Response: List<DailyStats>
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P3 - LOW]
GET /api/statistics/monthly
├─ Description: Statistiques mensuelles pour une année
├─ Méthode: getMonthlyStats(int annee)
├─ Query Params: annee
├─ Response: List<MonthlyStats>
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P3 - LOW]
GET /api/statistics/export/csv
├─ Description: Exporter les statistiques en CSV
├─ Méthode: exportStats(LocalDate debut, LocalDate fin)
├─ Query Params: dateDebut, dateFin, format
├─ Response: CSV File
├─ Auth: ADMIN
└─ Status Codes: 200
```

---

# 📊 PHASE 4 - MAINTENANCE (Semaine 4)

> **Priorité**: BASSE À MOYENNE
> **Impact**: Gestion administrative et système
> **Endpoints**: 14

## 4.1 Admin Management - 4 endpoints

```
[PRIORITY: P2 - MEDIUM]
GET /api/admins
├─ Description: Lister tous les administrateurs
├─ Méthode: getAll(Pageable)
├─ Query Params: page, size
├─ Response: Page<Admin>
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P2 - MEDIUM]
POST /api/admins
├─ Description: Créer un nouvel administrateur
├─ Méthode: create(RequeteCreationAdmin)
├─ Body: { nomComplet, email, numeroTelephone }
├─ Response: Admin + 201
├─ Auth: ADMIN (super)
└─ Status Codes: 201, 400, 409

[PRIORITY: P2 - MEDIUM]
PUT /api/admins/{id}
├─ Description: Modifier un administrateur
├─ Méthode: update(Long id, RequeteUpdateAdmin)
├─ Path Params: id
├─ Body: { nomComplet, email }
├─ Response: Admin + 200
├─ Auth: ADMIN (self or super)
└─ Status Codes: 200, 404, 400

[PRIORITY: P2 - MEDIUM]
DELETE /api/admins/{id}
├─ Description: Supprimer un administrateur
├─ Méthode: delete(Long id)
├─ Path Params: id
├─ Response: 204
├─ Auth: ADMIN (super only)
└─ Status Codes: 204, 404, 409
```

## 4.2 Parameters & Settings - 6 endpoints

```
[PRIORITY: P3 - LOW]
GET /api/parameters
├─ Description: Récupérer tous les paramètres système
├─ Méthode: getAll()
├─ Response: List<Parametre>
├─ Auth: ADMIN
└─ Status Codes: 200

[PRIORITY: P3 - LOW]
GET /api/parameters/{cle}
├─ Description: Récupérer un paramètre spécifique
├─ Méthode: getByKey(String cle)
├─ Path Params: cle
├─ Response: Parametre
├─ Auth: ADMIN, PUBLIC (some params)
└─ Status Codes: 200, 404

[PRIORITY: P3 - LOW]
POST /api/parameters
├─ Description: Créer un nouveau paramètre
├─ Méthode: create(RequeteCreationParametre)
├─ Body: { cle, valeur, type }
├─ Response: Parametre + 201
├─ Auth: ADMIN
└─ Status Codes: 201, 400, 409

[PRIORITY: P3 - LOW]
PUT /api/parameters/{cle}
├─ Description: Modifier un paramètre
├─ Méthode: update(String cle, String valeur)
├─ Path Params: cle
├─ Body: { valeur }
├─ Response: Parametre + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404

[PRIORITY: P3 - LOW]
DELETE /api/parameters/{cle}
├─ Description: Supprimer un paramètre
├─ Méthode: delete(String cle)
├─ Path Params: cle
├─ Response: 204
├─ Auth: ADMIN
└─ Status Codes: 204, 404

[PRIORITY: P3 - LOW]
GET /api/parameters/category/{categorie}
├─ Description: Récupérer les paramètres par catégorie
├─ Méthode: getByCategorie(String categorie)
├─ Path Params: categorie
├─ Response: List<Parametre>
├─ Auth: ADMIN
└─ Status Codes: 200
```

## 4.3 Promotions - 4 endpoints

```
[PRIORITY: P3 - LOW]
GET /api/promotions
├─ Description: Lister toutes les promotions actives
├─ Méthode: getActive(Pageable)
├─ Query Params: page, size
├─ Response: Page<Promotion>
├─ Auth: PUBLIC
└─ Status Codes: 200

[PRIORITY: P3 - LOW]
POST /api/promotions
├─ Description: Créer une nouvelle promotion
├─ Méthode: create(RequeteCreationPromotion)
├─ Body: { code, reduction, dateDebut, dateFin, serviceId }
├─ Response: Promotion + 201
├─ Auth: ADMIN
└─ Status Codes: 201, 400

[PRIORITY: P3 - LOW]
PUT /api/promotions/{id}
├─ Description: Modifier une promotion
├─ Méthode: update(Long id, RequeteUpdatePromotion)
├─ Path Params: id
├─ Response: Promotion + 200
├─ Auth: ADMIN
└─ Status Codes: 200, 404, 400

[PRIORITY: P3 - LOW]
DELETE /api/promotions/{id}
├─ Description: Supprimer une promotion
├─ Méthode: delete(Long id)
├─ Path Params: id
├─ Response: 204
├─ Auth: ADMIN
└─ Status Codes: 204, 404
```

---

# 📋 TABLEAU RÉCAPITULATIF

| Phase | Priorité | Endpoints | Durée Estimée | Entités | Status |
|-------|----------|-----------|---------------|---------|--------|
| 1 | P0-P1 | 24 | 5-7 jours | Client, Adresse, Service | ✅ |
| 2 | P1-P2 | 28 | 5-7 jours | OptionService, Reservation, Agent | ⏳ |
| 3 | P2-P3 | 20 | 4-5 jours | Paiement, Stats | ⏳ |
| 4 | P3 | 14 | 2-3 jours | Admin, Paramètre, Promotion | ⏳ |
| **TOTAL** | - | **86** | **16-22 jours** | **9** | **EN COURS** |

---

# 🎯 Recommandations d'Implémentation

## Ordre Suggéré
1. ✅ Authentification (DÉJÀ FAIT)
2. **→ Phase 1 (Client, Adresse, Service)** ← COMMENCER ICI
3. Phase 2 (Options, Réservation, Agent)
4. Phase 3 (Paiement, Stats)
5. Phase 4 (Admin, Paramètres, Promotions)

## Bonnes Pratiques
- Créer les services (business logic) d'abord
- Puis les DTOs (Requête/Réponse)
- Ensuite les contrôleurs (endpoints)
- Ajouter les tests unitaires
- Documenter avec Swagger (@Operation, @Schema)

## Tests Recommandés
- ✅ Tests unitaires pour chaque service
- ✅ Tests d'intégration pour les endpoints
- ✅ Validation des permissions
- ✅ Gestion des cas d'erreur (404, 409, etc.)

## Documentation
- Toujours ajouter @Operation sur chaque endpoint
- Documenter les DTOs avec @Schema
- Inclure les exemples de réponse
- Spécifier les codes HTTP possibles

---

**Dernière mise à jour**: 16 janvier 2026
**Version**: 1.0.0
**Auteur**: Assistant Copilot
