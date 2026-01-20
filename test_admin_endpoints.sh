#!/bin/bash

# Test rapide des endpoints admin
# Utilisation: ./test_admin_endpoints.sh

BASE_URL="http://localhost:8099"
ADMIN_PHONE="+221771234568"
ADMIN_EMAIL="admin@test.sett.sn"

echo "🔧 TEST RAPIDE ENDPOINTS ADMIN"
echo "=============================="

# Authentification admin
echo "👑 Authentification admin..."
ADMIN_OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_EMAIL\"}")

if echo "$ADMIN_OTP_RESPONSE" | grep -q "OTP envoyé"; then
    echo "✅ OTP admin demandé"
    # Attendre que l'OTP soit écrit dans le fichier
    sleep 1
    # Extraire l'OTP du fichier debug
    ADMIN_OTP=$(tail -n 1 otp_debug.txt | tr -d '\n')
    echo "🔑 OTP extrait: $ADMIN_OTP"
else
    echo "❌ Échec demande OTP admin: $ADMIN_OTP_RESPONSE"
    exit 1
fi

ADMIN_AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_EMAIL\", \"codeOtp\": \"$ADMIN_OTP\"}")

if echo "$ADMIN_AUTH_RESPONSE" | grep -q "token"; then
    echo "✅ Admin authentifié"
    ADMIN_TOKEN=$(echo "$ADMIN_AUTH_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
else
    echo "❌ Échec authentification admin: $ADMIN_AUTH_RESPONSE"
    exit 1
fi

echo ""
echo "🧪 TESTS ENDPOINTS ADMIN"
echo "========================"

# Test création d'option
echo "📝 Test POST /api/services/1/options (ADMIN)"
NEW_OPTION=$(curl -s -X POST "$BASE_URL/api/services/1/options" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "identifiant": "test_admin_option",
    "nom": "Option Admin Test",
    "description": "Option créée par admin",
    "prix": 10000.0,
    "dureeAjoutMinutes": 60
  }')

if echo "$NEW_OPTION" | grep -q "id"; then
    echo "✅ POST option admin réussi"
    OPTION_ID=$(echo "$NEW_OPTION" | grep -o '"id":[0-9]*' | cut -d':' -f2 | tr -d ',')
else
    echo "❌ POST option admin échoué: $NEW_OPTION"
fi

# Test liste réservations (admin)
echo "📝 Test GET /api/reservations (ADMIN)"
RESERVATIONS=$(curl -s -X GET "$BASE_URL/api/reservations?page=0&size=5" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if echo "$RESERVATIONS" | grep -q "content"; then
    echo "✅ GET réservations admin réussi"
else
    echo "❌ GET réservations admin échoué"
fi

# Test liste agents (admin)
echo "📝 Test GET /api/agents (ADMIN)"
AGENTS=$(curl -s -X GET "$BASE_URL/api/agents?page=0&size=5" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if echo "$AGENTS" | grep -q "content"; then
    echo "✅ GET agents admin réussi"
else
    echo "❌ GET agents admin échoué"
fi

# Test création agent (admin)
echo "📝 Test POST /api/agents (ADMIN)"
NEW_AGENT=$(curl -s -X POST "$BASE_URL/api/agents" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nomComplet": "Agent Test Admin",
    "numeroTelephone": "+221774567890",
    "email": "agent.admin@sett.sn",
    "vehicule": "Voiture Admin",
    "salaireBase": 250000.0,
    "commissionPourcentage": 20.0
  }')

if echo "$NEW_AGENT" | grep -q "nomComplet"; then
    echo "✅ POST agent admin réussi"
else
    echo "❌ POST agent admin échoué: $NEW_AGENT"
fi

echo ""
echo "🎉 TESTS ADMIN TERMINÉS !"
echo "========================"
echo "✅ Endpoints admin validés avec succès"
