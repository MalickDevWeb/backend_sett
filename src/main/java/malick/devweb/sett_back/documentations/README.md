# 📚 Documentation Sett Backend

Bienvenue dans la documentation complète du système **Sett Backend**. Cette documentation est organisée de manière logique pour faciliter la compréhension et la maintenance du projet.

## 📋 Index des Documents

### 🔐 Authentification & Sécurité

- **[01_Authentification_System.md](01_Authentification_System.md)** - Système d'authentification complet (OTP + JWT)
- **[05_Swagger_Access_Fix.md](05_Swagger_Access_Fix.md)** - Corrections d'accès Swagger

### 🏗️ Architecture & Développement

- **[02_Coding_Patterns.md](02_Coding_Patterns.md)** - Patterns de codage utilisés
- **[06_Getting_Started.md](06_Getting_Started.md)** - Guide de démarrage rapide
- **[10_Entities_Documentation.md](10_Entities_Documentation.md)** - Documentation des entités
- **[11_Service_Notification.md](11_Service_Notification.md)** - Architecture modulaire des notifications

### 📡 API & Endpoints

- **[04_Endpoints_Implementation_Plan.md](04_Endpoints_Implementation_Plan.md)** - Plan d'implémentation des endpoints
- **[07_Phase1_Client_Implementation.md](07_Phase1_Client_Implementation.md)** - Implémentation Phase 1 (Client)
- **[08_Swagger_Documentation.md](08_Swagger_Documentation.md)** - Documentation Swagger générale
- **[configurationSwagger.md](configurationSwagger.md)** - Configuration détaillée de Swagger/OpenAPI

### 🗃️ Données & Seeders

- **[data.md](../data/data.md)** - Mécanisme des Seeders et Factories

### 📊 Suivi & Résumé

- **[03_Completion_Summary.md](03_Completion_Summary.md)** - Résumé d'achèvement du projet
- **[09_Agent_Faker_Documentation.md](09_Agent_Faker_Documentation.md)** - Documentation Faker pour les agents

## 🎯 Guide de Lecture Recommandé

### Pour les nouveaux développeurs :

1. **[06_Getting_Started.md](06_Getting_Started.md)** - Commencez ici
2. **[01_Authentification_System.md](01_Authentification_System.md)** - Comprendre l'authentification
3. **[02_Coding_Patterns.md](02_Coding_Patterns.md)** - Patterns utilisés
4. **[10_Entities_Documentation.md](10_Entities_Documentation.md)** - Structure des données

### Pour les développeurs API :

1. **[configurationSwagger.md](configurationSwagger.md)** - Configuration Swagger
2. **[04_Endpoints_Implementation_Plan.md](04_Endpoints_Implementation_Plan.md)** - Plan des endpoints
3. **[08_Swagger_Documentation.md](08_Swagger_Documentation.md)** - Utilisation de Swagger

### Pour les mainteneurs :

1. **[03_Completion_Summary.md](03_Completion_Summary.md)** - État du projet
2. **[data.md](../data/data.md)** - Système de données
3. **[09_Agent_Faker_Documentation.md](09_Agent_Faker_Documentation.md)** - Outils de test

## 🏷️ Convention de Nommage

Les fichiers suivent une convention de nommage numérique :

- **0X_Titre_Document.md** où X est le numéro d'ordre
- Les noms sont en anglais pour la cohérence
- Les underscores remplacent les espaces

## 📝 Structure du Projet

```
sett_back/
├── src/main/java/malick/devweb/sett_back/
│   ├── controller/          # Contrôleurs REST
│   ├── service/            # Logique métier
│   ├── entity/             # Entités JPA
│   ├── repository/         # Couche de données
│   ├── security/           # Configuration sécurité
│   ├── data/               # Seeders et Factories
│   │   └── data.md         # Documentation données
│   └── documentations/     # 📁 Cette documentation
│       ├── README.md       # Index (ce fichier)
│       ├── 01_*.md         # Authentification
│       ├── 02_*.md         # Patterns de code
│       ├── 03_*.md         # Résumé
│       ├── 04_*.md         # Endpoints
│       ├── 05_*.md         # Swagger Fix
│       ├── 06_*.md         # Démarrage
│       ├── 07_*.md         # Phase 1
│       ├── 08_*.md         # Swagger Docs
│       ├── 09_*.md         # Agent Faker
│       ├── 10_*.md         # Entities
│       └── configurationSwagger.md
├── src/main/resources/
│   ├── application.yml     # Config principale
│   └── application-dev.yml # Config développement
└── pom.xml                 # Dépendances Maven
```

## 🔗 Liens Utiles

- **Swagger UI** : http://localhost:8099/swagger-ui.html
- **API Docs JSON** : http://localhost:8099/v3/api-docs
- **H2 Console** : http://localhost:8099/h2-console (dev uniquement)
- **Health Check** : http://localhost:8099/api/health

## 📞 Support

Pour des questions sur la documentation :

- Vérifier d'abord le document approprié dans l'index
- Consulter les fichiers source pour les détails d'implémentation
- Les contrôleurs et services contiennent souvent des commentaires détaillés

---

**Dernière mise à jour** : Janvier 2026
**Version du projet** : Sett Backend v1.0.0
