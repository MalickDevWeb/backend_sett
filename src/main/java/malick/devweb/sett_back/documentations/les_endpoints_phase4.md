# 📊 LES ENDPOINTS PHASE 4 - ADMINISTRATION & SYSTÈME
> **Priorité**: BASSE À MOYENNE
> **Impact**: Gestion administrative et système
> **Endpoints**: 14
> **Status**: 🚧 À IMPLÉMENTER

## 🎯 Vue d'ensemble

Phase 4 finalise l'application SettBack en ajoutant la couche d'administration système. Ces endpoints permettent de gérer les administrateurs, configurer les paramètres système et créer des campagnes promotionnelles.

**Total Phase 4 : 14 endpoints**
- ✅ **Administration** : 4/4 endpoints (gestion des admins)
- ✅ **Paramètres** : 6/6 endpoints (configuration système)
- ✅ **Promotions** : 4/4 endpoints (codes promo et réductions)

---

## 👑 1. ADMINISTRATION (4 endpoints)

### 1.1 GET `/api/admins`
**Lister tous les administrateurs**

**Rôles requis :** `ADMIN` (super admin uniquement)

**Paramètres :**
- `page`, `size` (pagination)
- `searchTerm` (recherche par nom/email)

**Réponse (200) :**
```json
{
  "content": [
    {
      "id": 1,
      "nomComplet": "Admin Principal",
      "email": "admin@sett.sn",
      "numeroTelephone": "+221771234567",
      "estActif": true,
      "dateCreation": "2026-01-19T10:00:00",
      "dernierAcces": "2026-01-19T18:00:00"
    }
  ],
  "totalElements": 5,
  "totalPages": 1
}
```

---

### 1.2 POST `/api/admins`
**Créer un nouvel administrateur**

**Rôles requis :** `ADMIN` (super admin)

**Body :**
```json
{
  "nomComplet": "Nouveau Admin",
  "email": "nouveau.admin@sett.sn",
  "numeroTelephone": "+221772345678",
  "motDePasse": "MotDePasseSécurisé123!"
}
```

---

### 1.3 PUT `/api/admins/{id}`
**Modifier un administrateur**

**Rôles requis :** `ADMIN` (self ou super admin)

---

### 1.4 DELETE `/api/admins/{id}`
**Supprimer un administrateur**

**Rôles requis :** `ADMIN` (super admin uniquement)

---

## ⚙️ 2. PARAMÈTRES SYSTÈME (6 endpoints)

### 2.1 GET `/api/parameters`
**Lister tous les paramètres**

**Rôles requis :** `ADMIN`

**Réponse (200) :**
```json
[
  {
    "cle": "TAUX_COMMISSION_AGENT",
    "valeur": "15.0",
    "type": "NUMBER",
    "categorie": "FINANCIER",
    "description": "Taux de commission des agents (%)",
    "estModifiable": true
  },
  {
    "cle": "DELAI_EXPIRATION_RESERVATION",
    "valeur": "24",
    "type": "NUMBER",
    "categorie": "RESERVATION",
    "description": "Délai expiration réservation (heures)",
    "estModifiable": true
  }
]
```

---

### 2.2 GET `/api/parameters/{cle}`
**Récupérer un paramètre spécifique**

**Rôles requis :** `ADMIN`, `PUBLIC` (certains paramètres)

---

### 2.3 POST `/api/parameters`
**Créer un nouveau paramètre**

**Rôles requis :** `ADMIN`

**Body :**
```json
{
  "cle": "NOUVEAU_PARAM",
  "valeur": "valeur_par_defaut",
  "type": "STRING",
  "categorie": "GENERAL",
  "description": "Description du paramètre",
  "estModifiable": true
}
```

---

### 2.4 PUT `/api/parameters/{cle}`
**Modifier un paramètre**

**Rôles requis :** `ADMIN`

---

### 2.5 DELETE `/api/parameters/{cle}`
**Supprimer un paramètre**

**Rôles requis :** `ADMIN`

---

### 2.6 GET `/api/parameters/category/{categorie}`
**Paramètres par catégorie**

**Rôles requis :** `ADMIN`

---

## 🎁 3. PROMOTIONS (4 endpoints)

### 3.1 GET `/api/promotions`
**Lister les promotions actives**

**Rôles requis :** `PUBLIC` (pour affichage frontend)

**Paramètres :**
- `page`, `size`
- `actif=true` (par défaut)

**Réponse (200) :**
```json
{
  "content": [
    {
      "id": 1,
      "code": "WELCOME20",
      "nom": "Bienvenue -20%",
      "description": "Réduction de bienvenue pour nouveaux clients",
      "reductionPourcentage": 20.0,
      "reductionMontant": null,
      "dateDebut": "2026-01-01T00:00:00",
      "dateFin": "2026-12-31T23:59:59",
      "utilisationsMax": 1000,
      "utilisationsActuelles": 45,
      "estActif": true,
      "conditions": "Nouveaux clients uniquement"
    }
  ]
}
```

---

### 3.2 POST `/api/promotions`
**Créer une promotion**

**Rôles requis :** `ADMIN`

**Body :**
```json
{
  "code": "BLACKFRIDAY",
  "nom": "Black Friday 2026",
  "description": "Réduction exceptionnelle",
  "reductionPourcentage": 30.0,
  "dateDebut": "2026-11-25T00:00:00",
  "dateFin": "2026-11-30T23:59:59",
  "utilisationsMax": 500,
  "serviceId": null, // null = tous services
  "conditions": "Une utilisation par client"
}
```

---

### 3.3 PUT `/api/promotions/{id}`
**Modifier une promotion**

**Rôles requis :** `ADMIN`

---

### 3.4 DELETE `/api/promotions/{id}`
**Supprimer une promotion**

**Rôles requis :** `ADMIN`

---

## 🔐 4. AUTORISATIONS PHASE 4

| Endpoint | Méthode | Rôles Requis | Description |
|----------|---------|--------------|-------------|
| **Administration** | | | |
| `/api/admins` | GET | ADMIN (super) | Liste admins |
| `/api/admins` | POST | ADMIN (super) | Créer admin |
| `/api/admins/{id}` | PUT | ADMIN | Modifier admin |
| `/api/admins/{id}` | DELETE | ADMIN (super) | Supprimer admin |
| **Paramètres** | | | |
| `/api/parameters` | GET | ADMIN | Liste paramètres |
| `/api/parameters/{cle}` | GET | ADMIN/PUBLIC* | Paramètre spécifique |
| `/api/parameters` | POST | ADMIN | Créer paramètre |
| `/api/parameters/{cle}` | PUT | ADMIN | Modifier paramètre |
| `/api/parameters/{cle}` | DELETE | ADMIN | Supprimer paramètre |
| `/api/parameters/category/{cat}` | GET | ADMIN | Par catégorie |
| **Promotions** | | | |
| `/api/promotions` | GET | PUBLIC | Promotions actives |
| `/api/promotions` | POST | ADMIN | Créer promotion |
| `/api/promotions/{id}` | PUT | ADMIN | Modifier promotion |
| `/api/promotions/{id}` | DELETE | ADMIN | Supprimer promotion |

**(*)** Certains paramètres publics (ex: numéro support)

---

## 📋 5. EXEMPLES D'USAGE

### **Configuration système :**
```bash
# Modifier taux commission
curl -X PUT "http://localhost:8099/api/parameters/TAUX_COMMISSION_AGENT" \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"valeur": "18.0"}'
```

### **Créer promotion :**
```bash
curl -X POST "http://localhost:8099/api/promotions" \
  -H "Authorization: Bearer ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "ETE2026",
    "nom": "Soldes été",
    "reductionPourcentage": 15.0,
    "dateDebut": "2026-06-01T00:00:00",
    "dateFin": "2026-08-31T23:59:59"
  }'
```

---

## 🎯 6. STATUS PHASE 4

**🚧 PHASE 4 - ADMINISTRATION À IMPLÉMENTER**

- ⏳ **Administration** : 0/4 endpoints
- ⏳ **Paramètres** : 0/6 endpoints
- ⏳ **Promotions** : 0/4 endpoints

**Phase 4 finalisera l'application avec la gestion administrative complète !** 👑⚙️🎁
