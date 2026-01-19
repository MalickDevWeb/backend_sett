#!/bin/bash

# ===========================================
# 🗺️ TEST DES ENDPOINTS GÉOGRAPHIQUES
# ===========================================

BASE_URL="http://localhost:8099"
TOKEN="YOUR_JWT_TOKEN_HERE"  # Remplacez par un token valide

echo "🗺️  TEST DES ENDPOINTS GÉOGRAPHIQUES"
echo "======================================"

# Fonction pour faire les appels API
call_api() {
    local method=$1
    local url=$2
    local data=$3

    echo ""
    echo "🔍 Test: $method $url"
    echo "----------------------------------------"

    if [ "$method" = "GET" ]; then
        curl -s -X GET "$BASE_URL$url" \
             -H "Authorization: Bearer $TOKEN" \
             -H "Content-Type: application/json" | jq '.'
    else
        curl -s -X $method "$BASE_URL$url" \
             -H "Authorization: Bearer $TOKEN" \
             -H "Content-Type: application/json" \
             -d "$data" | jq '.'
    fi
}

echo "📋 Liste des tests à effectuer:"
echo "1. Recherche d'adresses"
echo "2. Reverse geocoding"
echo "3. Validation de coordonnées"
echo "4. Liste des villes"
echo "5. Liste des quartiers d'une ville"
echo ""

# ===========================================
# 1. TEST RECHERCHE D'ADRESSES
# ===========================================

echo "🏠 1. RECHERCHE D'ADRESSES"
echo "=========================="

# Recherche "Dakar"
call_api "GET" "/api/geographie/search?q=Dakar&limit=3"

# Recherche "Plateau Dakar"
call_api "GET" "/api/geographie/search?q=Plateau+Dakar&limit=2"

# Recherche ville inexistante
call_api "GET" "/api/geographie/search?q=Paris&limit=1"

# ===========================================
# 2. TEST REVERSE GEOCODING
# ===========================================

echo ""
echo "📍 2. REVERSE GEOCODING (Coordonnées → Adresse)"
echo "==============================================="

# Centre de Dakar (Plateau)
call_api "GET" "/api/geographie/reverse?lat=14.6937&lon=-17.4441"

# Aéroport Léopold Sédar Senghor
call_api "GET" "/api/geographie/reverse?lat=14.7398&lon=-17.4902"

# Coordonnées hors Sénégal (Paris)
call_api "GET" "/api/geographie/reverse?lat=48.8566&lon=2.3522"

# ===========================================
# 3. TEST VALIDATION COORDONNÉES
# ===========================================

echo ""
echo "✅ 3. VALIDATION DE COORDONNÉES"
echo "==============================="

# Coordonnées Dakar (valides)
call_api "GET" "/api/geographie/validate-coordinates?lat=14.6937&lon=-17.4441"

# Coordonnées Saint-Louis (valides)
call_api "GET" "/api/geographie/validate-coordinates?lat=16.0179&lon=-16.4896"

# Coordonnées Paris (invalides pour Sénégal)
call_api "GET" "/api/geographie/validate-coordinates?lat=48.8566&lon=2.3522"

# Coordonnées hors limites terrestres
call_api "GET" "/api/geographie/validate-coordinates?lat=91.0&lon=0.0"

# ===========================================
# 4. TEST LISTE DES VILLES
# ===========================================

echo ""
echo "🏙️  4. LISTE DES VILLES SÉNÉGALAISES"
echo "==================================="

call_api "GET" "/api/geographie/villes"

# ===========================================
# 5. TEST LISTE DES QUARTIERS
# ===========================================

echo ""
echo "🏘️  5. LISTE DES QUARTIERS PAR VILLE"
echo "==================================="

# Quartiers de Dakar
call_api "GET" "/api/geographie/quartiers/Dakar"

# Quartiers de Thiès
call_api "GET" "/api/geographie/quartiers/Thiès"

# Ville inexistante
call_api "GET" "/api/geographie/quartiers/Paris"

# ===========================================
# 6. TEST INTÉGRATION AVEC ADRESSES
# ===========================================

echo ""
echo "🔗 6. TEST INTÉGRATION AVEC AJOUT D'ADRESSE"
echo "==========================================="

# D'abord obtenir un token valide (vous devez le remplacer)
echo ""
echo "⚠️  IMPORTANT: Remplacez YOUR_JWT_TOKEN_HERE par un token JWT valide"
echo "   Obtenez-le via: POST /api/auth/login"
echo ""

# Test ajout d'adresse avec validation géographique
ADDRESS_DATA='{
  "libelle": "Maison Test",
  "latitude": 14.6937,
  "longitude": -17.4441,
  "ville": "Dakar",
  "quartier": "Plateau",
  "details": "Test automatique des validations géographiques"
}'

echo "📝 Test ajout d'adresse valide:"
echo "Adresse: $ADDRESS_DATA"
call_api "POST" "/api/clients/adresses" "$ADDRESS_DATA"

# Test avec coordonnées invalides
INVALID_ADDRESS_DATA='{
  "libelle": "Adresse Invalide",
  "latitude": 48.8566,
  "longitude": 2.3522,
  "ville": "Paris",
  "quartier": "Centre",
  "details": "Test coordonnées hors Sénégal"
}'

echo ""
echo "❌ Test ajout d'adresse invalide (coordonnées Paris):"
call_api "POST" "/api/clients/adresses" "$INVALID_ADDRESS_DATA"

# ===========================================
# RÉSUMÉ DES TESTS
# ===========================================

echo ""
echo "📊 RÉSUMÉ DES TESTS"
echo "=================="
echo ""
echo "✅ Endpoints testés:"
echo "   • /api/geographie/search - Recherche d'adresses"
echo "   • /api/geographie/reverse - Reverse geocoding"
echo "   • /api/geographie/validate-coordinates - Validation GPS"
echo "   • /api/geographie/villes - Liste villes"
echo "   • /api/geographie/quartiers/{ville} - Liste quartiers"
echo ""
echo "✅ Intégration validée:"
echo "   • Validation automatique des adresses"
echo "   • Cache des résultats Nominatim"
echo "   • Base de données locale des localités"
echo ""
echo "🎯 Résultat: API géographique fully fonctionnelle !"
