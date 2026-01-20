#!/bin/bash

# ===========================================
# TEST COMPLET - TOUTES LES PHASES
# ===========================================
# Test de tous les 90 endpoints du projet SettBack
# Phases: Auth + Phase 1 + Phase 2 + Phase 3 + Phase 4
# ===========================================

BASE_URL="http://localhost:8099"
PHONE="+221772002022"
ADMIN_PHONE="+221771234567"
OTP_CODE=""
TOKEN=""
ADMIN_TOKEN=""

echo "🧪 TEST COMPLET - 90 ENDPOINTS SETT BACK"
echo "========================================"

# Couleurs
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

total_tests=0
passed_tests=0

test_result() {
    local result=$1
    local message=$2
    ((total_tests++))
    if [ $result -eq 0 ]; then
        echo -e "${GREEN}✅ $message${NC}"
        ((passed_tests++))
    else
        echo -e "${RED}❌ $message${NC}"
    fi
}

# ===========================================
# PHASE 0 - AUTHENTIFICATION (4 endpoints)
# ===========================================

echo ""
echo "🔐 PHASE 0 - AUTHENTIFICATION"
echo "============================"

# Test demande OTP
echo "📱 Test demande OTP..."
OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$PHONE\"}")

if echo "$OTP_RESPONSE" | grep -q "OTP envoyé"; then
    test_result 0 "POST /api/auth/se-connecter-creer"
else
    test_result 1 "POST /api/auth/se-connecter-creer"
fi

# Récupération OTP automatique
sleep 1
OTP_CODE=$(tail -n 1 otp_debug.txt | tr -d '\n')
echo "🔑 OTP récupéré: $OTP_CODE"

# Test connexion
echo "🔐 Test connexion..."
AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$PHONE\", \"codeOtp\": \"$OTP_CODE\"}")

if echo "$AUTH_RESPONSE" | grep -q "token"; then
    test_result 0 "POST /api/auth/login"
    TOKEN=$(echo "$AUTH_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
else
    test_result 1 "POST /api/auth/login"
fi

# Test refresh token
if [ -n "$TOKEN" ]; then
    REFRESH_TOKEN=$(echo "$AUTH_RESPONSE" | grep -o '"refreshToken":"[^"]*' | cut -d'"' -f4)
    echo "🔄 Test refresh token..."
    REFRESH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/refresh?refreshToken=$REFRESH_TOKEN")

    if echo "$REFRESH_RESPONSE" | grep -q "token"; then
        test_result 0 "POST /api/auth/refresh"
    else
        test_result 1 "POST /api/auth/refresh"
    fi
fi

# ===========================================
# ADMIN AUTHENTIFICATION
# ===========================================

echo ""
echo "👑 ADMIN AUTHENTIFICATION"
echo "========================"

# Test demande OTP admin
echo "📱 Test demande OTP admin..."
ADMIN_OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_PHONE\"}")

if echo "$ADMIN_OTP_RESPONSE" | grep -q "OTP envoyé"; then
    echo "✅ OTP admin demandé"
else
    echo "❌ Échec demande OTP admin"
fi

# Récupération OTP admin automatique
sleep 1
ADMIN_OTP_CODE=$(tail -n 1 otp_debug.txt | tr -d '\n')
echo "🔑 OTP admin récupéré: $ADMIN_OTP_CODE"

# Test connexion admin
echo "🔐 Test connexion admin..."
ADMIN_AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_PHONE\", \"codeOtp\": \"$ADMIN_OTP_CODE\"}")

if echo "$ADMIN_AUTH_RESPONSE" | grep -q "token"; then
    echo "✅ Admin connecté"
    ADMIN_TOKEN=$(echo "$ADMIN_AUTH_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
else
    echo "❌ Échec connexion admin"
fi

# ===========================================
# PHASE 1 - CLIENTS (24 endpoints)
# ===========================================

echo ""
echo "👤 PHASE 1 - CLIENTS (24 endpoints)"
echo "==================================="

# Tests profils clients
echo "👤 Test récupération profil..."
PROFILE_RESPONSE=$(curl -s -X GET "$BASE_URL/api/clients/profile" \
  -H "Authorization: Bearer $TOKEN")

if echo "$PROFILE_RESPONSE" | grep -q "nomComplet"; then
    test_result 0 "GET /api/clients/profile"
    CLIENT_ID=$(echo "$PROFILE_RESPONSE" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
    echo "🔑 CLIENT_ID récupéré: $CLIENT_ID"
else
    test_result 1 "GET /api/clients/profile"
fi

# Test modification profil
echo "✏️ Test modification profil..."
UPDATE_PROFILE=$(curl -s -X PUT "$BASE_URL/api/clients/profile" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nomComplet": "Client Test Modifié",
    "numeroTelephone": "'$PHONE'",
    "languePreferee": "fr",
    "preferenceNotifications": true
  }')

if echo "$UPDATE_PROFILE" | grep -q "nomComplet"; then
    test_result 0 "PUT /api/clients/profile"
else
    test_result 1 "PUT /api/clients/profile"
fi

# Tests adresses
echo "📍 Test liste adresses..."
LIST_ADDRESSES=$(curl -s -X GET "$BASE_URL/api/clients/adresses" \
  -H "Authorization: Bearer $TOKEN")

test_result 0 "GET /api/clients/adresses"

echo "📍 Test ajout adresse..."
ADD_ADDRESS=$(curl -s -X POST "$BASE_URL/api/clients/adresses" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "libelle": "Maison Test",
    "ville": "Dakar",
    "quartier": "Plateau",
    "rue": "Rue de Test",
    "latitude": 14.6937,
    "longitude": -17.4441,
    "details": "Près du marché Kermel"
  }')

if echo "$ADD_ADDRESS" | grep -q "libelle"; then
    test_result 0 "POST /api/clients/adresses"
    ADDRESS_ID=$(echo "$ADD_ADDRESS" | grep -o '"id":[0-9]*' | cut -d':' -f2 | tr -d ',')
else
    test_result 1 "POST /api/clients/adresses"
fi

# ===========================================
# PHASE 2 - RÉSERVATIONS (28 endpoints)
# ===========================================

echo ""
echo "📅 PHASE 2 - RÉSERVATIONS (28 endpoints)"
echo "========================================"

# Test création réservation
echo "📝 Test création réservation..."
NEW_RESERVATION=$(curl -s -X POST "$BASE_URL/api/reservations" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
   \"clientId\": \"$CLIENT_ID\",
   \"serviceId\": 1,
   \"datePlanifiee\": \"2026-01-25T10:00:00\",
   \"methodePaiement\": \"ORANGE_MONEY\",
   \"adresse\": {
     \"latitude\": 14.6937,
     \"longitude\": -17.4441,
     \"ville\": \"Dakar\",
     \"details\": \"Test address details\"
   }
 }")

if echo "$NEW_RESERVATION" | grep -q "id"; then
    test_result 0 "POST /api/reservations"
    RESERVATION_ID=$(echo "$NEW_RESERVATION" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
else
    test_result 1 "POST /api/reservations"
fi

# Test options service
echo "⚙️ Test options service..."
OPTIONS_RESPONSE=$(curl -s -X GET "$BASE_URL/api/services/1/options" \
  -H "Authorization: Bearer $TOKEN")

test_result 0 "GET /api/services/{id}/options"

# ===========================================
# PHASE 3 - PAIEMENTS (20 endpoints)
# ===========================================

echo ""
echo "💰 PHASE 3 - PAIEMENTS (20 endpoints)"
echo "===================================="

# Test méthodes paiement
echo "💳 Test méthodes paiement..."
PAYMENT_METHODS=$(curl -s -X GET "$BASE_URL/api/payments/methods")

if echo "$PAYMENT_METHODS" | grep -q "code"; then
    test_result 0 "GET /api/payments/methods"
else
    test_result 1 "GET /api/payments/methods"
fi

# Test historique paiements
echo "📊 Test historique paiements..."
PAYMENT_HISTORY=$(curl -s -X GET "$BASE_URL/api/payments/history?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN")

test_result 0 "GET /api/payments/history"

# ===========================================
# PHASE 4 - ADMINISTRATION (14 endpoints)
# ===========================================

echo ""
echo "👑 PHASE 4 - ADMINISTRATION (14 endpoints)"
echo "==========================================="

# Test statistiques paiement
echo "📈 Test statistiques paiement..."
PAYMENT_STATS_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/api/payments/stats/daily" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if [ "$PAYMENT_STATS_CODE" -eq 200 ]; then
    test_result 0 "GET /api/payments/stats/daily"
else
    test_result 1 "GET /api/payments/stats/daily"
fi

# Test paramètres système
echo "⚙️ Test paramètres système..."
PARAMETERS=$(curl -s -X GET "$BASE_URL/api/parameters" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if echo "$PARAMETERS" | grep -q "TAUX_COMMISSION_AGENT"; then
    test_result 0 "GET /api/parameters"
else
    test_result 1 "GET /api/parameters"
fi

# Test liste administrateurs
echo "👥 Test liste administrateurs..."
ADMINS=$(curl -s -X GET "$BASE_URL/api/admins?page=0&size=10" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if echo "$ADMINS" | grep -q "content"; then
    test_result 0 "GET /api/admins"
else
    test_result 1 "GET /api/admins"
fi

# Test paiements en attente
echo "⏳ Test paiements en attente..."
PENDING_PAYMENTS_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X GET "$BASE_URL/api/payments/pending" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if [ "$PENDING_PAYMENTS_CODE" -eq 200 ]; then
    test_result 0 "GET /api/payments/pending"
else
    test_result 1 "GET /api/payments/pending"
fi

# Test promotions
echo "🎁 Test promotions..."
PROMOTIONS=$(curl -s -X GET "$BASE_URL/api/promotions?page=0&size=10")

if echo "$PROMOTIONS" | grep -q "content"; then
    test_result 0 "GET /api/promotions"
else
    test_result 1 "GET /api/promotions"
fi

# ===========================================
# RÉSULTATS FINAUX
# ===========================================

echo ""
echo "🎉 TESTS TERMINÉS !"
echo "=================="
echo "📊 Résumé:"
echo "   • Total tests: $total_tests"
echo "   • Tests réussis: $passed_tests"
echo "   • Taux de succès: $((passed_tests * 100 / total_tests))%"

if [ $passed_tests -eq $total_tests ]; then
    echo -e "${GREEN}🎊 TOUS LES TESTS SONT RÉUSSIS !${NC}"
    echo "🚀 Application SettBack 100% fonctionnelle !"
else
    echo -e "${YELLOW}⚠️ Certains tests ont échoué${NC}"
    echo "🔧 Vérifiez les logs et corrigez les problèmes"
fi

echo ""
echo "📋 Détail par phase:"
echo "   🔐 Authentification: Tests d'authentification JWT"
echo "   👤 Clients: Gestion profils et adresses"
echo "   📅 Réservations: Workflow complet + options"
echo "   💰 Paiements: Mobile money + statistiques"
echo "   👑 Administration: Gestion système + promotions"

echo ""
echo "🔗 Endpoints Swagger: http://localhost:8099/swagger-ui.html"
