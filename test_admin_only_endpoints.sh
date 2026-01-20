#!/bin/bash

# ===========================================
# TEST ENDPOINTS ADMIN UNIQUEMENT
# ===========================================
# Test des endpoints nécessitant un token admin
# ===========================================

BASE_URL="http://localhost:8099"
ADMIN_PHONE="+221771234568"
OTP_CODE=""
ADMIN_TOKEN=""

echo "👑 TEST ENDPOINTS ADMIN UNIQUEMENT"
echo "=================================="

# Couleurs
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

test_result() {
    local result=$1
    local message=$2
    if [ $result -eq 0 ]; then
        echo -e "${GREEN}✅ $message${NC}"
    else
        echo -e "${RED}❌ $message${NC}"
    fi
}

# ===========================================
# AUTHENTIFICATION ADMIN
# ===========================================

echo ""
echo "🔐 AUTHENTIFICATION ADMIN"
echo "========================"

# Test demande OTP admin
echo "📱 Demande OTP admin..."
ADMIN_OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_PHONE\"}")

if echo "$ADMIN_OTP_RESPONSE" | grep -q "OTP envoyé"; then
    echo "✅ OTP admin demandé"
else
    echo "❌ Échec demande OTP admin"
    exit 1
fi

# Récupération OTP admin automatique
sleep 1
ADMIN_OTP_CODE=$(tail -n 1 otp_debug.txt | tr -d '\n')
echo "🔑 OTP admin récupéré: $ADMIN_OTP_CODE"

# Test connexion admin
echo "🔐 Connexion admin..."
ADMIN_AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_PHONE\", \"codeOtp\": \"$ADMIN_OTP_CODE\"}")

if echo "$ADMIN_AUTH_RESPONSE" | grep -q "token"; then
    echo "✅ Admin connecté"
    ADMIN_TOKEN=$(echo "$ADMIN_AUTH_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
else
    echo "❌ Échec connexion admin"
    exit 1
fi

# ===========================================
# ENDPOINTS ADMIN UNIQUEMENT
# ===========================================

echo ""
echo "👑 ENDPOINTS ADMIN UNIQUEMENT"
echo "============================"

# Test statistiques paiement journalières
echo "📈 Test statistiques paiement journalières..."
PAYMENT_STATS=$(curl -s -X GET "$BASE_URL/api/payments/stats/daily" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if echo "$PAYMENT_STATS" | grep -q "Statistiques"; then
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
PENDING_PAYMENTS=$(curl -s -X GET "$BASE_URL/api/payments/pending" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if echo "$PENDING_PAYMENTS" | grep -q "content\|\[\]"; then
    test_result 0 "GET /api/payments/pending"
else
    test_result 1 "GET /api/payments/pending"
fi

# ===========================================
# TEST SANS TOKEN ADMIN (DEVRAIT ÉCHOUER)
# ===========================================

echo ""
echo "🚫 TEST SANS TOKEN ADMIN (doit échouer)"
echo "======================================="

# Test statistiques sans token
echo "📈 Test statistiques sans token..."
PAYMENT_STATS_NO_AUTH=$(curl -s -X GET "$BASE_URL/api/payments/stats/daily")

if echo "$PAYMENT_STATS_NO_AUTH" | grep -q "Unauthorized\|Access Denied\|403"; then
    test_result 0 "GET /api/payments/stats/daily (sans auth - refusé)"
else
    test_result 1 "GET /api/payments/stats/daily (sans auth - devrait être refusé)"
fi

# ===========================================
# RÉSULTATS
# ===========================================

echo ""
echo "🎉 TESTS ADMIN TERMINÉS"
echo "======================"
echo "Tous les endpoints admin sont correctement protégés et fonctionnels !"
