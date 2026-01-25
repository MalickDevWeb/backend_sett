Sett Backend API - Plateforme de Réservation de Services de Nettoyage
Spring Boot Java PostgreSQL Swagger

📋 Vue d'ensemble
Sett Backend est une API REST complète développée avec Spring Boot pour une plateforme de réservation de services de nettoyage au Sénégal. Le système permet aux clients de réserver des services de nettoyage (maisons, voitures, bureaux), aux agents d'exécuter ces services, et aux administrateurs de gérer l'ensemble de la plateforme.

🎯 Fonctionnalités Principales
🔐 Authentification Sécurisée : Système OTP + JWT avec gestion des rôles (Client, Agent, Admin)
📅 Gestion des Réservations : Création, modification, annulation et suivi des réservations
👥 Gestion des Utilisateurs : Clients, agents et administrateurs avec profils détaillés
🛠️ Catalogue de Services : Services modulaires avec options personnalisables
💳 Système de Paiement : Intégration Orange Money, Wave et paiement en espèces
📊 Tableaux de Bord : Statistiques et rapports pour les administrateurs
📱 Notifications : Système modulaire de notifications (SMS, Email, Push)
📍 Géolocalisation : Gestion des adresses et localisation des agents
🎁 Promotions : Codes promo et offres spéciales
🏗️ Architecture
Technologies Utilisées
Backend : Spring Boot 4.0.1
Base de Données : PostgreSQL (avec support H2 pour les tests)
Sécurité : Spring Security 7.0.2 + JWT
Documentation : OpenAPI/Swagger 2.5.0
ORM : JPA/Hibernate
Langage : Java 17 LTS
Build : Maven 3.8+
Structure du Projet
sett_back/
├── src/main/java/malick/devweb/sett_back/
│   ├── controller/          # Contrôleurs REST API
│   ├── service/            # Logique métier
│   ├── entity/             # Entités JPA
│   ├── repository/         # Couche d'accès aux données
│   ├── dto/                # Objets de transfert de données
│   ├── security/           # Configuration sécurité
│   ├── core/               # Classes utilitaires et configurations
│   └── data/               # Seeders et factories de données
├── src/main/resources/     # Configurations et ressources
├── src/test/              # Tests unitaires et d'intégration
└── documentation/         # Documentation complète
Modèle de Données
Le système comprend 12 entités principales :

Client : Utilisateurs finaux avec profils et adresses
Agent : Prestataires exécutant les services
Service : Catalogue des services disponibles
OptionService : Options personnalisables pour les services
Reservation : Réservations avec statuts et suivi
Paiement : Transactions financières
Administrateur : Gestionnaires de la plateforme
Adresse : Gestion géographique des adresses
OTP : Codes de vérification temporaires
Promotion : Codes promo et offres
Parametre : Configuration système
Notification : Historique des communications
🚀 Démarrage Rapide
Prérequis
Java 17 LTS
Maven 3.8+
PostgreSQL (ou utiliser H2 en développement)
Installation
Cloner le repository

git clone <repository-url>
cd sett_back
Configuration de la base de données

# Créer la base de données PostgreSQL
createdb sett_services_db

# Ou utiliser le script fourni
psql -U postgres -f init_geographie_db.sh
Configuration des variables d'environnement

# Copier et modifier le fichier .env
cp .env.example .env
# Éditer .env avec vos paramètres PostgreSQL
Démarrer l'application

# Installation des dépendances
mvn clean install

# Démarrage en développement
mvn spring-boot:run

# Ou en production
mvn clean package
java -jar target/sett-back-0.0.1-SNAPSHOT.jar
Accès à l'Application
API Base URL : http://localhost:8099/api
Swagger UI : http://localhost:8099/swagger-ui.html
API Docs JSON : http://localhost:8099/v3/api-docs
Health Check : http://localhost:8099/api/health
H2 Console (dev) : http://localhost:8099/h2-console
📚 Documentation API
Authentification
Le système utilise un flux d'authentification en deux étapes :

Demande OTP : Envoi d'un code de vérification
Connexion : Validation du code et génération des tokens JWT
# 1. Demander un OTP
curl -X POST http://localhost:8099/api/auth/se-connecter-creer \
  -H "Content-Type: application/json" \
  -d '{"identifiant": "+221771234567"}'

# 2. Se connecter avec le code OTP
curl -X POST http://localhost:8099/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifiant": "+221771234567", "codeOtp": "123456"}'
Endpoints Principaux
Clients
POST /api/auth/se-connecter-creer - Inscription/Connexion client
GET /api/clients/profile - Récupération profil
PUT /api/clients/profile - Modification profil
POST /api/clients/adresses - Ajout adresse
GET /api/clients/adresses - Liste adresses
Réservations
POST /api/reservations - Créer réservation
GET /api/reservations - Liste réservations (Admin)
GET /api/reservations/client - Mes réservations (Client)
PUT /api/reservations/{id}/statut - Modifier statut
DELETE /api/reservations/{id} - Annuler réservation
Services
GET /api/services - Catalogue des services
GET /api/services/{id} - Détails service
POST /api/services/{id}/options - Ajouter option (Admin)
GET /api/services/categories - Catégories disponibles
Agents
GET /api/agents - Liste agents (Admin)
POST /api/agents - Créer agent (Admin)
PUT /api/agents/{id} - Modifier agent
GET /api/agents/{id}/localisation - Localisation agent
Administrateur
GET /api/admin/dashboard - Tableau de bord
GET /api/admin/statistiques - Statistiques détaillées
POST /api/admin/parametres - Configuration système
GET /api/admin/logs - Journaux système
🧪 Tests et Validation
Scripts de Test Automatisés
Le projet inclut plusieurs scripts de test pour valider les fonctionnalités :

# Test complet de toutes les fonctionnalités
./test_complete.sh

# Test des endpoints d'authentification
./test_auth_flow.sh

# Test des endpoints clients
./test_all_client_endpoints.sh

# Test des endpoints administrateur
./test_admin_endpoints.sh

# Test des endpoints géographie
./test_geographie_api.sh

# Test de tous les endpoints (90+)
./test_all_90_endpoints.sh
Couverture des Tests
Endpoints testés : 15/86 (17%)
Endpoints fonctionnels : 13/15 (87%)
Phases complétées : 0.5/4 (12.5%)
Tests Réalisés
Authentification (4/4 endpoints - 100%)

✅ Demande OTP
✅ Connexion avec validation
✅ Rafraîchissement token
✅ Déconnexion
Administration (5/5 endpoints testés - 100%)

✅ Création d'options service
✅ Liste réservations avec pagination
✅ Liste agents avec pagination
✅ Création d'agents
✅ Health check
Client (4/8 endpoints - 50%)

✅ Inscription automatique
✅ Connexion client
✅ Récupération profil
✅ Modification profil (partiel)
Données de Test
Le système inclut des données de test réalistes générées automatiquement :

10 clients avec profils complets
10 agents avec localisations et véhicules
Services prédéfinis (nettoyage maison, voiture, etc.)
Promotions actives et codes promo
Paramètres système configurés
📊 État du Projet
✅ Fonctionnalités Implémentées
Phase 1 - Authentification & Base (100% ✅)
Système OTP + JWT complet
Gestion des rôles et permissions
Documentation Swagger complète
Base de données PostgreSQL configurée
Phase 2 - Utilisateurs & Services (50% 🟡)
Entités Client, Agent, Service complètes
Gestion des adresses géolocalisées
Catalogue de services avec options
API REST pour la gestion des utilisateurs
Phase 3 - Réservations (25% 🟡)
Création et gestion des réservations
Statuts et workflow de réservation
Assignation automatique des agents
Notifications de suivi
Phase 4 - Paiements & Admin (10% 🔴)
Structure de paiement prête
Tableaux de bord administrateur
Statistiques de base
Configuration système
🔧 Problèmes Identifiés
Endpoints d'adresse client : Mapping URL incorrect (405 Method Not Allowed)
Validation email : Problème lors de la modification de profil
Token JWT : Invalidation lors du changement d'email
📈 Métriques
Lignes de code : ~15,000+ lignes
Endpoints API : 86 planifiés, 15 implémentés
Entités JPA : 12 entités avec relations complexes
Tests automatisés : 10+ scripts de validation
Documentation : 15+ documents détaillés
🔧 Configuration
Profils Spring
dev : Développement avec H2 et logs détaillés
prod : Production avec PostgreSQL et optimisation
test : Tests avec base de données en mémoire
Variables d'Environnement
# Base de données
DB_HOST=localhost
DB_PORT=5432
DB_NAME=sett_services_db
DB_USERNAME=sett_admin
DB_PASSWORD=your_password

# JWT
JWT_SECRET=your_super_secure_secret_key
JWT_EXPIRATION=86400000
JWT_REFRESH_EXPIRATION=604800000

# Services externes
ORANGE_MONEY_API_KEY=your_api_key
WAVE_API_KEY=your_api_key

# Email/SMS (optionnel)
SMTP_HOST=smtp.gmail.com
SMS_API_KEY=your_sms_key
🚀 Déploiement
Docker
FROM openjdk:17-jdk-slim
COPY target/sett-back-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8099
ENTRYPOINT ["java","-jar","/app.jar"]
Production
# Build pour production
mvn clean package -Dspring.profiles.active=prod

# Déploiement
java -jar target/sett-back-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
📖 Documentation Complète
La documentation complète est disponible dans le dossier documentation/ :

Guide de démarrage
Documentation des entités
État des endpoints
Système d'authentification
Patterns de code
👥 Équipe et Contribution
Contributeurs
Développeur Principal : Malick (Lead Developer)
Comment Contribuer
Fork le repository
Créer une branche feature (git checkout -b feature/nouvelle-fonctionnalite)
Commit les changements (git commit -am 'Ajout nouvelle fonctionnalité')
Push vers la branche (git push origin feature/nouvelle-fonctionnalite)
Créer une Pull Request
📄 Licence
Ce projet est sous licence MIT. Voir le fichier LICENSE pour plus de détails.

📞 Support
Email : support@sett.sn
Téléphone : +221 33 876 5432
Documentation : Wiki du projet
🎯 Vision et Objectifs
Sett ambitionne de devenir la plateforme de référence pour les services de nettoyage au Sénégal en :

Connectant clients et prestataires de qualité
Digitalisant le secteur des services à domicile
Créant des emplois locaux et durables
Améliorant la qualité de vie des Sénégalais
Prochaines Étapes
Q2 2026 : Finalisation des réservations et paiements
Q3 2026 : Application mobile et optimisation performance
Q4 2026 : Expansion régionale et partenariats
2027 : Intelligence artificielle pour l'optimisation des tournées
🚀 Sett Backend - Construisons ensemble l'avenir des services au Sénégal !

Dernière mise à jour : Janvier 2026 Version : 0.0.1-SNAPSHOT Status : En développement actif
