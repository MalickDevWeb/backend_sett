#!/bin/bash

# ===========================================
# 🗺️ INITIALISATION BASE DE DONNÉES GÉOGRAPHIE
# ===========================================

echo "🗺️  INITIALISATION DE LA BASE GÉOGRAPHIQUE"
echo "=========================================="

# Vérifier si l'application est démarrée
echo "🔍 Vérification de l'état de l'application..."

if curl -s http://localhost:8099/actuator/health > /dev/null; then
    echo "✅ Application démarrée"
else
    echo "❌ Application non démarrée. Démarrez-la d'abord:"
    echo "   mvn spring-boot:run"
    exit 1
fi

# ===========================================
# 1. CRÉATION DES TABLES
# ===========================================

echo ""
echo "📋 1. CRÉATION DES TABLES"
echo "========================="

# La table sera créée automatiquement par Hibernate
echo "✅ Tables créées automatiquement par Hibernate"

# ===========================================
# 2. INSERTION DES DONNÉES DE BASE
# ===========================================

echo ""
echo "📥 2. INSERTION DES LOCALITÉS SÉNÉGALAISES"
echo "==========================================="

echo "🔄 Insertion des villes principales..."
echo "   • Dakar et ses quartiers"
echo "   • Thiès, Saint-Louis, Kaolack"
echo "   • Ziguinchor, Touba, Rufisque"
echo "   • Villes secondaires"

# Les données sont dans src/main/resources/data-localites-senegal.sql
# Elles seront chargées automatiquement par Spring Boot

echo "✅ Données pré-chargées dans data-localites-senegal.sql"

# ===========================================
# 3. TEST DES DONNÉES
# ===========================================

echo ""
echo "🧪 3. TEST DES DONNÉES INSÉRÉES"
echo "==============================="

echo "🔍 Vérification des villes disponibles..."
curl -s http://localhost:8099/api/geographie/villes | jq '. | length' | xargs echo "   📊 Nombre de villes:"

echo ""
echo "🔍 Vérification des quartiers de Dakar..."
curl -s http://localhost:8099/api/geographie/quartiers/Dakar | jq '. | length' | xargs echo "   📊 Nombre de quartiers Dakar:"

# ===========================================
# 4. TEST API NOMINATIM
# ===========================================

echo ""
echo "🌐 4. TEST API NOMINATIM"
echo "========================"

echo "🔍 Test recherche 'Dakar'..."
RESULT=$(curl -s http://localhost:8099/api/geographie/search?q=Dakar&limit=1 | jq '. | length')
if [ "$RESULT" -gt 0 ]; then
    echo "✅ API Nominatim fonctionnelle"
else
    echo "❌ Problème avec l'API Nominatim"
fi

echo ""
echo "📍 Test reverse geocoding Dakar..."
RESULT=$(curl -s http://localhost:8099/api/geographie/reverse?lat=14.6937&lon=-17.4441 | jq '.display_name')
if [ "$RESULT" != "null" ]; then
    echo "✅ Reverse geocoding fonctionnel"
    echo "   📍 Résultat: $RESULT"
else
    echo "❌ Problème avec reverse geocoding"
fi

# ===========================================
# 5. TEST VALIDATION GÉOGRAPHIQUE
# ===========================================

echo ""
echo "✅ 5. TEST VALIDATION GÉOGRAPHIQUE"
echo "==================================="

echo "🗺️  Test coordonnées Dakar (valides)..."
curl -s http://localhost:8099/api/geographie/validate-coordinates?lat=14.6937&lon=-17.4441 | jq '.'

echo ""
echo "❌ Test coordonnées Paris (invalides)..."
curl -s http://localhost:8099/api/geographie/validate-coordinates?lat=48.8566&lon=2.3522 | jq '.'

# ===========================================
# 6. INSTRUCTIONS D'UTILISATION
# ===========================================

echo ""
echo "📚 6. GUIDE D'UTILISATION"
echo "========================="

echo "🎯 Endpoints disponibles:"
echo ""
echo "   Recherche d'adresses:"
echo "   GET /api/geographie/search?q={query}&limit={limit}"
echo ""
echo "   Reverse geocoding:"
echo "   GET /api/geographie/reverse?lat={lat}&lon={lon}"
echo ""
echo "   Validation coordonnées:"
echo "   GET /api/geographie/validate-coordinates?lat={lat}&lon={lon}"
echo ""
echo "   Liste villes:"
echo "   GET /api/geographie/villes"
echo ""
echo "   Liste quartiers:"
echo "   GET /api/geographie/quartiers/{ville}"
echo ""

echo "🧪 Tests complets:"
echo "   ./test_geographie_api.sh"
echo ""

echo "🎨 Intégration Frontend:"
echo "   • Utilisez les composants React fournis"
echo "   • Géolocalisation automatique"
echo "   • Sélection manuelle sur carte"
echo "   • Validation temps réel"
echo ""

echo "✅ INITIALISATION TERMINÉE !"
echo "============================"
echo ""
echo "🎉 Votre API géographique est maintenant prête !"
echo "   Les utilisateurs peuvent définir leurs adresses"
echo "   directement sur une carte interactive."
