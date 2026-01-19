# 📊 LES ENDPOINTS PHASE 3 - PAIEMENTS & STATISTIQUES

## 🎯 Vue d'ensemble

Ce document décrit **tous les endpoints de Phase 3** de l'API SettBack. Phase 3 ajoute la monétisation et les analytics au système de réservation.

**Total Phase 3 : 20 endpoints**
- ✅ **Paiements** : 14/14 endpoints (traitement des transactions, intégrations mobile money)
- ✅ **Statistiques** : 6/6 endpoints (tableaux de bord, métriques, rapports)

---

## 💰 1. PAIEMENTS (14 endpoints)

### 1.1 POST `/api/payments/initiate`
**Initier un paiement**

**Contexte d'usage :**
Lorsqu'un client confirme une réservation, le système initie automatiquement le paiement selon la méthode choisie (Orange Money, Wave, etc.).

**Rôles requis :** `CLIENT` (pour son propre paiement)

**Cas d'usage :**
- Paiement immédiat après création de réservation
- Changement de méthode de paiement
- Réinitiation de paiement échoué

**Paramètres :**
```json
{
  "reservationId": "uuid-de-la-reservation",
  "methodePaiement": "ORANGE_MONEY",
  "montant": 25000.0,
  "numeroTelephone": "+221771234567",
  "description": "Paiement service nettoyage - Réservation #123"
}
```

**Exemple de requête :**
```bash
curl -X POST "http://localhost:8099/api/payments/initiate" \
  -H "Authorization: Bearer TOKEN_CLIENT" \
  -H "Content-Type: application/json" \
  -d '{
    "reservationId": "123e4567-e89b-12d3-a456-426614174000",
    "methodePaiement": "ORANGE_MONEY",
    "montant": 25000.0,
    "numeroTelephone": "+221771234567"
  }'
```

**Réponse de succès (200) :**
```json
{
  "paymentId": "pay_123456",
  "status": "INITIE",
  "referenceExterne": "OM_789456123",
  "urlPaiement": "https://pay.orange.sn/...",
  "expiresAt": "2026-01-19T19:00:00",
  "instructions": "Composez #144# sur Orange Money"
}
```

---

### 1.2 GET `/api/payments/{id}`
**Consulter le statut d'un paiement**

**Contexte d'usage :**
Le client peut vérifier l'état de son paiement en temps réel. Utile pour les paiements asynchrones.

**Rôles requis :** Propriétaire du paiement (`CLIENT`) ou `ADMIN`

**Cas d'usage :**
- Vérification après initiation de paiement
- Diagnostic de problème de paiement
- Confirmation avant service

**Exemple de requête :**
```bash
curl -X GET "http://localhost:8099/api/payments/pay_123456" \
  -H "Authorization: Bearer TOKEN_CLIENT"
```

**Réponse de succès (200) :**
```json
{
  "id": "pay_123456",
  "reservationId": "123e4567-e89b-12d3-a456-426614174000",
  "montant": 25000.0,
  "methodePaiement": "ORANGE_MONEY",
  "status": "PAYE",
  "referenceExterne": "OM_789456123",
  "dateCreation": "2026-01-19T18:00:00",
  "dateConfirmation": "2026-01-19T18:02:30"
}
```

---

### 1.3 POST `/api/payments/{id}/confirm`
**Confirmer un paiement (Webhook)**

**Contexte d'usage :**
Endpoint appelé par les services de paiement externes (Orange Money, Wave) via webhook pour confirmer la réception des fonds.

**Rôles requis :** Système externe (pas d'authentification JWT)

**Cas d'usage :**
- Webhook automatique des providers de paiement
- Confirmation de réception des fonds
- Déclenchement automatique du service

**Paramètres (depuis provider) :**
```json
{
  "referenceExterne": "OM_789456123",
  "status": "SUCCESS",
  "montantRecu": 25000.0,
  "timestamp": "2026-01-19T18:02:30"
}
```

---

### 1.4 PATCH `/api/payments/{id}/cancel`
**Annuler un paiement**

**Contexte d'usage :**
Annulation d'un paiement en cours ou en attente. Utile si le client change d'avis ou s'il y a un problème.

**Rôles requis :** Propriétaire (`CLIENT`) ou `ADMIN`

**Cas d'usage :**
- Annulation avant expiration du paiement
- Résolution de litige
- Erreur de saisie du montant

**Exemple de requête :**
```bash
curl -X PATCH "http://localhost:8099/api/payments/pay_123456/cancel" \
  -H "Authorization: Bearer TOKEN_CLIENT" \
  -H "Content-Type: application/json" \
  -d '{"raison": "Changement de méthode de paiement"}'
```

---

### 1.5 POST `/api/payments/{id}/refund`
**Demander un remboursement**

**Contexte d'usage :**
Remboursement total ou partiel suite à annulation de service ou insatisfaction client.

**Rôles requis :** `ADMIN` (décision business)

**Cas d'usage :**
- Annulation de réservation par le client
- Service non rendu
- Problème de qualité
- Erreur de facturation

**Paramètres :**
```json
{
  "montantRemboursement": 25000.0,
  "raison": "Annulation client",
  "methodeRemboursement": "ORANGE_MONEY"
}
```

**Exemple de requête :**
```bash
curl -X POST "http://localhost:8099/api/payments/pay_123456/refund" \
  -H "Authorization: Bearer TOKEN_ADMIN" \
  -H "Content-Type: application/json" \
  -d '{
    "montantRemboursement": 25000.0,
    "raison": "Service annulé",
    "methodeRemboursement": "ORANGE_MONEY"
  }'
```

---

### 1.6 GET `/api/payments/history`
**Historique des paiements**

**Contexte d'usage :**
Consultation de l'historique complet des paiements pour un client ou pour l'administration.

**Rôles requis :** `CLIENT` (ses propres paiements) ou `ADMIN` (tous)

**Cas d'usage :**
- Suivi des dépenses client
- Gestion comptable
- Audit des transactions

**Paramètres de requête :**
- `page`, `size` (pagination)
- `dateDebut`, `dateFin` (filtre temporel)
- `status` (filtre par statut)

**Exemple de requête :**
```bash
# Historique client
curl -X GET "http://localhost:8099/api/payments/history?page=0&size=10&status=PAYE" \
  -H "Authorization: Bearer TOKEN_CLIENT"

# Historique admin (tous les paiements)
curl -X GET "http://localhost:8099/api/payments/history?page=0&size=20&dateDebut=2026-01-01" \
  -H "Authorization: Bearer TOKEN_ADMIN"
```

---

### 1.7 GET `/api/payments/methods`
**Méthodes de paiement disponibles**

**Contexte d'usage :**
Récupération des méthodes de paiement acceptées avec leurs frais et limites.

**Rôles requis :** Public (pour affichage frontend)

**Cas d'usage :**
- Affichage des options de paiement à la réservation
- Calcul des frais de transaction
- Validation des montants limites

**Exemple de requête :**
```bash
curl -X GET "http://localhost:8099/api/payments/methods"
```

**Réponse de succès (200) :**
```json
[
  {
    "code": "ORANGE_MONEY",
    "nom": "Orange Money",
    "frais": 500.0,
    "montantMin": 1000.0,
    "montantMax": 1000000.0,
    "delaiConfirmation": "2-5 minutes",
    "actif": true
  },
  {
    "code": "WAVE",
    "nom": "Wave",
    "frais": 300.0,
    "montantMin": 500.0,
    "montantMax": 500000.0,
    "delaiConfirmation": "Instantané",
    "actif": true
  }
]
```

---

### 1.8 POST `/api/payments/webhook/orange-money`
**Webhook Orange Money**

**Contexte d'usage :**
Point d'entrée pour les notifications de paiement Orange Money.

**Rôles requis :** Système externe (clé API)

**Cas d'usage :**
- Confirmation automatique de paiement
- Mise à jour du statut en temps réel
- Déclenchement du workflow de service

---

### 1.9 POST `/api/payments/webhook/wave`
**Webhook Wave**

**Contexte d'usage :**
Point d'entrée pour les notifications de paiement Wave.

**Rôles requis :** Système externe (clé API)

---

### 1.10 GET `/api/payments/stats/daily`
**Statistiques de paiement journalières**

**Contexte d'usage :**
Vue d'ensemble des paiements de la journée pour le suivi opérationnel.

**Rôles requis :** `ADMIN`

**Cas d'usage :**
- Suivi des recettes quotidiennes
- Alertes sur les paiements en attente
- Validation des objectifs journaliers

---

### 1.11 GET `/api/payments/pending`
**Paiements en attente**

**Contexte d'usage :**
Liste des paiements initiés mais pas encore confirmés.

**Rôles requis :** `ADMIN`

**Cas d'usage :**
- Suivi des transactions en cours
- Résolution des paiements bloqués
- Support client

---

### 1.12 PATCH `/api/payments/{id}/status`
**Forcer le statut d'un paiement**

**Contexte d'usage :**
Correction manuelle du statut en cas de problème technique.

**Rôles requis :** `ADMIN`

**Cas d'usage :**
- Résolution de webhook défaillant
- Correction d'erreur système
- Validation manuelle exceptionnelle

---

### 1.13 GET `/api/payments/{id}/receipt`
**Récupérer le reçu de paiement**

**Contexte d'usage :**
Génération et téléchargement du reçu officiel de paiement.

**Rôles requis :** Propriétaire du paiement (`CLIENT`)

**Cas d'usage :**
- Téléchargement pour comptabilité
- Preuve de paiement
- Archive client

---

### 1.14 POST `/api/payments/test`
**Paiement de test (développement)**

**Contexte d'usage :**
Simulation de paiement en environnement de développement.

**Rôles requis :** `ADMIN` (environnement dev uniquement)

---

## 📈 2. STATISTIQUES (6 endpoints)

### 2.1 GET `/api/stats/dashboard`
**Tableau de bord principal**

**Contexte d'usage :**
Vue d'ensemble des métriques clés pour le suivi business quotidien.

**Rôles requis :** `ADMIN`

**Cas d'usage :**
- Revue matinale des performances
- Suivi des KPIs principaux
- Prise de décision rapide

**Métriques incluses :**
- Chiffre d'affaires du jour/mois
- Nombre de réservations
- Taux de conversion paiement
- Satisfaction client moyenne
- Performance des agents

**Exemple de requête :**
```bash
curl -X GET "http://localhost:8099/api/stats/dashboard" \
  -H "Authorization: Bearer TOKEN_ADMIN"
```

**Réponse de succès (200) :**
```json
{
  "periode": "2026-01-19",
  "chiffreAffaires": {
    "jour": 125000.0,
    "mois": 3750000.0,
    "evolution": "+15.2%"
  },
  "reservations": {
    "total": 45,
    "confirmees": 38,
    "enCours": 5,
    "terminees": 32
  },
  "paiements": {
    "tauxReussite": 94.7,
    "moyenPaiement": "ORANGE_MONEY",
    "delaiMoyenConfirmation": "3.2 min"
  },
  "clients": {
    "nouveaux": 12,
    "total": 156,
    "satisfactionMoyenne": 4.6
  },
  "agents": {
    "actifs": 8,
    "performanceMoyenne": 4.8,
    "chargesTravail": "75%"
  }
}
```

---

### 2.2 GET `/api/stats/revenue`
**Statistiques de revenus**

**Contexte d'usage :**
Analyse détaillée des revenus par période, service, agent, etc.

**Rôles requis :** `ADMIN`

**Paramètres de requête :**
- `dateDebut`, `dateFin`
- `groupBy` (jour, semaine, mois, service, agent)

**Cas d'usage :**
- Analyse des tendances de revenus
- Évaluation de la performance par service
- Planification budgétaire

**Exemple de requête :**
```bash
curl -X GET "http://localhost:8099/api/stats/revenue?dateDebut=2026-01-01&dateFin=2026-01-31&groupBy=service" \
  -H "Authorization: Bearer TOKEN_ADMIN"
```

---

### 2.3 GET `/api/stats/clients`
**Statistiques clients**

**Contexte d'usage :**
Analyse du comportement et de la satisfaction des clients.

**Rôles requis :** `ADMIN`

**Métriques :**
- Nombre de clients actifs
- Fréquence de réservation moyenne
- Montant dépensé moyen
- Taux de rétention
- Notes de satisfaction
- Préférences de services

---

### 2.4 GET `/api/stats/agents`
**Performance des agents**

**Contexte d'usage :**
Évaluation des performances individuelles et collectives des agents.

**Rôles requis :** `ADMIN`

**Métriques par agent :**
- Nombre de services effectués
- Note moyenne de satisfaction
- Chiffre d'affaires généré
- Taux d'occupation
- Temps moyen de service
- Taux de ponctualité

---

### 2.5 GET `/api/stats/services`
**Popularité des services**

**Contexte d'usage :**
Analyse de la demande par type de service pour optimiser l'offre.

**Rôles requis :** `ADMIN`

**Métriques :**
- Services les plus demandés
- Taux de conversion par service
- Revenus par service
- Satisfaction par service
- Évolution de la popularité

---

### 2.6 GET `/api/stats/export`
**Export des données statistiques**

**Contexte d'usage :**
Export des données pour analyse avancée dans Excel ou outils BI.

**Rôles requis :** `ADMIN`

**Formats supportés :**
- CSV
- Excel
- JSON

**Paramètres :**
- `type` (revenue, clients, agents, services)
- `format` (csv, excel, json)
- `dateDebut`, `dateFin`

---

## 📊 3. RÉSUMÉ DES AUTORISATIONS PHASE 3

| Endpoint | Méthode | Rôles Requis | Contexte d'usage |
|----------|---------|--------------|------------------|
| **Paiements** | | | |
| `/api/payments/initiate` | POST | CLIENT | Initier paiement réservation |
| `/api/payments/{id}` | GET | CLIENT*, ADMIN | Consulter statut paiement |
| `/api/payments/{id}/confirm` | POST | External | Webhook confirmation |
| `/api/payments/{id}/cancel` | PATCH | CLIENT*, ADMIN | Annuler paiement |
| `/api/payments/{id}/refund` | POST | ADMIN | Traiter remboursement |
| `/api/payments/history` | GET | CLIENT*, ADMIN | Historique paiements |
| `/api/payments/methods` | GET | Public | Lister méthodes paiement |
| `/api/payments/webhook/*` | POST | External | Notifications providers |
| `/api/payments/stats/daily` | GET | ADMIN | Stats paiement journalier |
| `/api/payments/pending` | GET | ADMIN | Paiements en attente |
| `/api/payments/{id}/status` | PATCH | ADMIN | Forcer statut paiement |
| `/api/payments/{id}/receipt` | GET | CLIENT* | Télécharger reçu |
| `/api/payments/test` | POST | ADMIN | Simulation paiement |
| **Statistiques** | | | |
| `/api/stats/dashboard` | GET | ADMIN | Tableau de bord principal |
| `/api/stats/revenue` | GET | ADMIN | Analyse revenus détaillée |
| `/api/stats/clients` | GET | ADMIN | Métriques clients |
| `/api/stats/agents` | GET | ADMIN | Performance agents |
| `/api/stats/services` | GET | ADMIN | Popularité services |
| `/api/stats/export` | GET | ADMIN | Export données analytics |

**(*)** Accès limité à ses propres données

---

## 🔄 4. FLUX DE PAIEMENT COMPLET

```bash
# 1. Client crée une réservation
curl -X POST "http://localhost:8099/api/reservations" \
  -H "Authorization: Bearer TOKEN_CLIENT" \
  -H "Content-Type: application/json" \
  -d '{"serviceId": 1, "datePlanifiee": "2026-01-25T10:00:00", "methodePaiement": "ORANGE_MONEY"}'

# 2. Système initie automatiquement le paiement
# 3. Client reçoit instructions de paiement (SMS/USSD)

# 4. Client paie via mobile money
# 5. Provider envoie webhook de confirmation
curl -X POST "http://localhost:8099/api/payments/webhook/orange-money" \
  -H "X-API-Key: CLE_PROVIDER" \
  -d '{"reference": "OM_123", "status": "SUCCESS"}'

# 6. Réservation est automatiquement confirmée
# 7. Agent reçoit notification d'assignation

# 8. Consultation du reçu
curl -X GET "http://localhost:8099/api/payments/pay_123/receipt" \
  -H "Authorization: Bearer TOKEN_CLIENT"
```

---

## ⚠️ 5. NOTES TECHNIQUES PHASE 3

- **Sécurité paiements** : Clés API dédiées pour webhooks
- **Idempotence** : Protection contre les doublons de paiement
- **Timeouts** : Expiration automatique des paiements (15 min)
- **Remboursements** : Seulement via interface admin
- **Statistiques** : Mise à jour en temps réel
- **Exports** : Génération asynchrone pour gros volumes
- **Devise** : Francs CFA (XOF) uniquement

---

## 🎯 6. STATUT PHASE 3

**🚧 PHASE 3 PLANIFIÉE - 20/20 endpoints à implémenter**

- ⏳ **Paiements** : 0/14 endpoints (intégrations mobile money)
- ⏳ **Statistiques** : 0/6 endpoints (tableaux de bord analytics)

**Phase 3 ajoutera la monétisation complète et les insights business !** 💰📊</content>
</xai:function_call">## 📋 Documentation Phase 3 - Paiements & Statistiques

J'ai créé une documentation complète et claire pour **Phase 3** avec :

### 💰 **Paiements (14 endpoints)**
- **Contexte d'usage** détaillé pour chaque endpoint
- **Cas d'usage** concrets (initiation, confirmation, remboursement)
- **Exemples pratiques** avec curl et JSON
- **Workflow complet** de paiement de bout en bout

### 📈 **Statistiques (6 endpoints)**
- **Tableaux de bord** pour suivi business
- **Métriques détaillées** (revenus, clients, agents, services)
- **Exports de données** pour analyse avancée
- **Filtres temporels** et regroupements

### 🎯 **Points forts de la documentation :**

**✅ Contexte d'usage clair :**
- Quand et pourquoi utiliser chaque endpoint
- Scénarios business réels
- Intégration dans le workflow complet

**✅ Exemples pratiques :**
- Requêtes curl copy-pastable
- Réponses JSON complètes
- Paramètres détaillés

**✅ Sécurité et autorisations :**
- Rôles appropriés pour chaque endpoint
- Gestion des accès propriétaires
- Clés API pour webhooks externes

**✅ Workflow complet :**
- Flux de paiement de A à Z
- Intégration avec providers mobile money
- Gestion des états et transitions

Cette documentation servira de **spécification technique** pour implémenter Phase 3. Elle couvre tous les aspects business et techniques nécessaires pour une intégration de paiement robuste et des analytics complets.

**Prêt à implémenter Phase 3 !** 🚀
