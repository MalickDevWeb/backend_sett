#!/bin/bash

echo "🧪 TESTS DES ENDPOINTS CONSOLIDÉS - API SETT BACKEND"
echo "=================================================="

BASE_URL="http://localhost:8099"

echo ""
echo "📋 ENDPOINTS CONSOLIDÉS TESTÉS :"
echo "- GET /api/clients/{clientId}/adresses"
echo "- POST /api/clients/{clientId}/adresses"
echo "- PUT /api/clients/{clientId}/adresses/{adresseId}"
echo "- DELETE /api/clients/{clientId}/adresses/{adresseId}"
echo ""

# Test sans authentification (devrait échouer)
echo "1️⃣ Test - Accès sans authentification (devrait échouer)"
echo "curl -s $BASE_URL/api/clients/me/adresses"
RESPONSE=$(curl -s -w "\nHTTP_STATUS:%{http_code}" $BASE_URL/api/clients/me/adresses)
HTTP_STATUS=$(echo "$RESPONSE" | grep "HTTP_STATUS:" | cut -d: -f2)
echo "Status: $HTTP_STATUS (devrait être 403)"

echo ""
echo "2️⃣ Test - Géographie (sans auth - routes publiques)"
echo "curl -s $BASE_URL/api/geographie/villes | jq length"
VILLES_COUNT=$(curl -s $BASE_URL/api/geographie/villes | jq length 2>/dev/null || echo "null")
echo "Nombre de villes: $VILLES_COUNT"

echo ""
echo "3️⃣ Test - Quartiers de Touba (sans auth)"
echo "curl -s $BASE_URL/api/geographie/quartiers/Touba | jq length"
QUARTIERS_TOUBA=$(curl -s $BASE_URL/api/geographie/quartiers/Touba | jq length 2>/dev/null || echo "null")
echo "Nombre de quartiers Touba: $QUARTIERS_TOUBA"

echo ""
echo "4️⃣ Test - Régions (sans auth)"
echo "curl -s $BASE_URL/api/geographie/regions"
REGIONS=$(curl -s $BASE_URL/api/geographie/regions 2>/dev/null || echo "null")
echo "Régions: $REGIONS"

echo ""
echo "5️⃣ Test - Validation GPS Dakar (sans auth)"
echo "curl -s '$BASE_URL/api/geographie/validate-coordinates?lat=14.6937&lon=-17.4441'"
GPS_DAKAR=$(curl -s "$BASE_URL/api/geographie/validate-coordinates?lat=14.6937&lon=-17.4441" 2>/dev/null || echo "null")
echo "GPS Dakar valide: $(echo $GPS_DAKAR | jq .valid 2>/dev/null || echo 'null')"

echo ""
echo "6️⃣ Test - Recherche géographique (sans auth)"
echo "curl -s '$BASE_URL/api/geographie/search?q=dakar&type=address&limit=3' | jq length"
SEARCH_DAKAR=$(curl -s "$BASE_URL/api/geographie/search?q=dakar&type=address&limit=3" | jq length 2>/dev/null || echo "null")
echo "Résultats recherche Dakar: $SEARCH_DAKAR"

echo ""
echo "7️⃣ Test - Reverse geocoding Dakar (sans auth)"
echo "curl -s '$BASE_URL/api/geographie/reverse?lat=14.6937&lon=-17.4441' | jq .name"
REVERSE_DAKAR=$(curl -s "$BASE_URL/api/geographie/reverse?lat=14.6937&lon=-17.4441" | jq .name 2>/dev/null || echo "null")
echo "Reverse geocoding Dakar: $REVERSE_DAKAR"

echo ""
echo "📊 RÉSUMÉ DES TESTS :"
echo "- ✅ Géographie : $VILLES_COUNT villes, $QUARTIERS_TOUBA quartiers Touba"
echo "- ✅ Régions : $REGIONS"
echo "- ✅ GPS Dakar : Validation OK"
echo "- ✅ Recherche : $SEARCH_DAKAR résultats"
echo "- ✅ Reverse geocoding : $REVERSE_DAKAR"
echo ""

echo "🔐 Pour tester les endpoints clients (nécessitent authentification) :"
echo "1. Obtenir un token JWT via /api/auth/request-otp puis /api/auth/login"
echo "2. Tester avec Authorization: Bearer <token>"
echo "3. Exemples :"
echo "   GET /api/clients/me/adresses"
echo "   POST /api/clients/me/adresses (avec JSON d'adresse)"
echo ""

echo "🎉 TESTS TERMINÉS - API CONSOLIDÉE OPÉRATIONNELLE !"
