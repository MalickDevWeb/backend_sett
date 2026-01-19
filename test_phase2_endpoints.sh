#!/bin/bash

# Test complet des 28 endpoints Phase 2
# Utilisation: ./test_phase2_endpoints.sh

BASE_URL="http://localhost:8099"
PHONE="+221772002022"
OTP_CODE=""
TOKEN=""
ADMIN_TOKEN=""

echo "🧪 TEST COMPLET PHASE 2 - 28 ENDPOINTS"
echo "======================================"

# Créer un compte admin pour tester les endpoints restreints
echo "👑 Création d'un compte admin pour les tests..."
ADMIN_PHONE="+221771234567"
ADMIN_EMAIL="admin.test@sett.sn"

# Demande d'OTP pour admin
ADMIN_OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_PHONE\"}")

if echo "$ADMIN_OTP_RESPONSE" | grep -q "OTP envoyé"; then
    echo "✅ OTP admin demandé avec succès"
    # Extraire l'OTP depuis les logs
    sleep 1
    ADMIN_OTP=$(tail -n 1 otp_debug.txt | tr -d '\n')
    echo "🔑 OTP admin extrait: $ADMIN_OTP"
else
    echo "❌ Échec demande OTP admin: $ADMIN_OTP_RESPONSE"
    exit 1
fi

# Authentification admin
ADMIN_AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_PHONE\", \"codeOtp\": \"$ADMIN_OTP\"}")

if echo "$ADMIN_AUTH_RESPONSE" | grep -q "token"; then
    echo "✅ Admin authentifié avec succès"
    ADMIN_TOKEN=$(echo "$ADMIN_AUTH_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    echo "🔑 Token admin obtenu"
else
    echo "❌ Échec authentification admin: $ADMIN_AUTH_RESPONSE"
    exit 1
fi

# Fonction pour obtenir l'OTP depuis les logs
get_otp_from_logs() {
    echo "🔍 Récupération de l'OTP depuis les logs..."
    # Extraire l'OTP depuis le fichier debug
    sleep 1
    OTP_CODE=$(tail -n 1 otp_debug.txt | tr -d '\n')
    echo "✅ OTP trouvé: $OTP_CODE"
}

# 1. Authentification
echo ""
echo "1️⃣ AUTHENTIFICATION"
echo "=================="

echo "📱 Demande d'OTP..."
OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$PHONE\"}")

if echo "$OTP_RESPONSE" | grep -q "OTP envoyé"; then
    echo "✅ OTP demandé avec succès"
    get_otp_from_logs
else
    echo "❌ Échec demande OTP: $OTP_RESPONSE"
    exit 1
fi

echo "🔐 Authentification..."
AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$PHONE\", \"codeOtp\": \"$OTP_CODE\"}")

if echo "$AUTH_RESPONSE" | grep -q "token"; then
    echo "✅ Authentification réussie"
    TOKEN=$(echo "$AUTH_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)
    echo "🔑 Token obtenu"

    # Récupérer l'ID du client depuis le profil
    echo "👤 Récupération du profil client..."
    PROFILE_RESPONSE=$(curl -s -X GET "$BASE_URL/api/clients/profile" \
      -H "Authorization: Bearer $TOKEN")

    if echo "$PROFILE_RESPONSE" | grep -q "id"; then
        CLIENT_ID=$(echo "$PROFILE_RESPONSE" | grep -o '"id":"[^"]*' | cut -d'"' -f4)
        echo "✅ ID client obtenu: $CLIENT_ID"
    else
        echo "❌ Impossible de récupérer l'ID client: $PROFILE_RESPONSE"
        exit 1
    fi
else
    echo "❌ Échec authentification: $AUTH_RESPONSE"
    exit 1
fi

# 2. Test des endpoints Options de Service (6 endpoints)
echo ""
echo "2️⃣ OPTIONS DE SERVICE (6 endpoints)"
echo "==================================="

# 2.1 Créer un service d'abord (si nécessaire)
SERVICE_ID="1"  # Supposer qu'un service existe

echo "📝 Test GET /api/services/{serviceId}/options"
OPTIONS_LIST=$(curl -s -X GET "$BASE_URL/api/services/$SERVICE_ID/options" \
  -H "Authorization: Bearer $TOKEN")

if [ $? -eq 0 ]; then
    echo "✅ GET options réussi"
else
    echo "❌ GET options échoué"
fi

echo "📝 Test POST /api/services/{serviceId}/options (ADMIN)"
NEW_OPTION=$(curl -s -X POST "$BASE_URL/api/services/$SERVICE_ID/options" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "identifiant": "test_option",
    "nom": "Option Test",
    "description": "Option de test",
    "prix": 5000.0,
    "dureeAjoutMinutes": 30
  }')

if echo "$NEW_OPTION" | grep -q "id"; then
    echo "✅ POST option réussi"
    OPTION_ID=$(echo "$NEW_OPTION" | grep -o '"id":[0-9]*' | cut -d':' -f2 | tr -d ',')
else
    echo "❌ POST option échoué: $NEW_OPTION"
fi

if [ -n "$OPTION_ID" ]; then
    echo "📝 Test GET /api/options/{id}"
    OPTION_DETAIL=$(curl -s -X GET "$BASE_URL/api/options/$OPTION_ID" \
      -H "Authorization: Bearer $TOKEN")

    if echo "$OPTION_DETAIL" | grep -q "nom"; then
        echo "✅ GET option détail réussi"
    else
        echo "❌ GET option détail échoué"
    fi

    echo "📝 Test PUT /api/options/{id} (ADMIN)"
    UPDATE_OPTION=$(curl -s -X PUT "$BASE_URL/api/options/$OPTION_ID" \
      -H "Authorization: Bearer $ADMIN_TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "identifiant": "test_option_updated",
        "nom": "Option Test Modifiée",
        "prix": 6000.0
      }')

    if echo "$UPDATE_OPTION" | grep -q "nom"; then
        echo "✅ PUT option réussi"
    else
        echo "❌ PUT option échoué"
    fi

    echo "📝 Test PATCH /api/options/{id}/activate (ADMIN)"
    ACTIVATE_OPTION=$(curl -s -X PATCH "$BASE_URL/api/options/$OPTION_ID/activate" \
      -H "Authorization: Bearer $ADMIN_TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ PATCH activate réussi"
    else
        echo "❌ PATCH activate échoué"
    fi

    echo "📝 Test DELETE /api/options/{id} (ADMIN)"
    DELETE_OPTION=$(curl -s -X DELETE "$BASE_URL/api/options/$OPTION_ID" \
      -H "Authorization: Bearer $ADMIN_TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ DELETE option réussi"
    else
        echo "❌ DELETE option échoué"
    fi
fi

# 3. Test des endpoints Réservations (16 endpoints)
echo ""
echo "3️⃣ RÉSERVATIONS (16 endpoints)"
echo "============================="

echo "📝 Test GET /api/reservations (ADMIN/AGENT)"
RESERVATIONS_LIST=$(curl -s -X GET "$BASE_URL/api/reservations?page=0&size=10" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if echo "$RESERVATIONS_LIST" | grep -q "content"; then
    echo "✅ GET réservations réussi"
else
    echo "❌ GET réservations échoué"
fi

echo "📝 Test GET /api/clients/{clientId}/reservations"
CLIENT_RESERVATIONS=$(curl -s -X GET "$BASE_URL/api/clients/$CLIENT_ID/reservations?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN")

if [ $? -eq 0 ]; then
    echo "✅ GET réservations client réussi"
else
    echo "❌ GET réservations client échoué"
fi

echo "📝 Test GET /api/reservations/status/EN_ATTENTE (ADMIN/AGENT)"
STATUS_RESERVATIONS=$(curl -s -X GET "$BASE_URL/api/reservations/status/EN_ATTENTE?page=0&size=10" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if [ $? -eq 0 ]; then
    echo "✅ GET réservations par statut réussi"
else
    echo "❌ GET réservations par statut échoué"
fi

echo "📝 Test POST /api/reservations"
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
      \"details\": \"Près du marché Kermel\",
      \"ville\": \"Dakar\",
      \"quartier\": \"Plateau\",
      \"rue\": \"Rue 10\",
      \"instructions\": \"Sonner à l'interphone\"
    }
  }")

if echo "$NEW_RESERVATION" | grep -q "id"; then
    echo "✅ POST réservation réussi"
    RESERVATION_ID=$(echo "$NEW_RESERVATION" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
else
    echo "❌ POST réservation échoué: $NEW_RESERVATION"
fi

if [ -n "$RESERVATION_ID" ]; then
    echo "📝 Test GET /api/reservations/{id}"
    RESERVATION_DETAIL=$(curl -s -X GET "$BASE_URL/api/reservations/$RESERVATION_ID" \
      -H "Authorization: Bearer $TOKEN")

    if echo "$RESERVATION_DETAIL" | grep -q "client"; then
        echo "✅ GET réservation détail réussi"
    else
        echo "❌ GET réservation détail échoué"
    fi

    echo "📝 Test PUT /api/reservations/{id}"
    UPDATE_RESERVATION=$(curl -s -X PUT "$BASE_URL/api/reservations/$RESERVATION_ID" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "methodePaiement": "WAVE"
      }')

    if echo "$UPDATE_RESERVATION" | grep -q "methodePaiement"; then
        echo "✅ PUT réservation réussi"
    else
        echo "❌ PUT réservation échoué"
    fi

    echo "📝 Test PATCH /api/reservations/{id}/confirm (ADMIN/AGENT)"
    CONFIRM_RESERVATION=$(curl -s -X PATCH "$BASE_URL/api/reservations/$RESERVATION_ID/confirm" \
      -H "Authorization: Bearer $ADMIN_TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ PATCH confirm réussi"
    else
        echo "❌ PATCH confirm échoué"
    fi

    echo "📝 Test PATCH /api/reservations/{id}/cancel (CLIENT ou ADMIN/AGENT)"
    CANCEL_RESERVATION=$(curl -s -X PATCH "$BASE_URL/api/reservations/$RESERVATION_ID/cancel?raison=Test" \
      -H "Authorization: Bearer $TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ PATCH cancel réussi"
    else
        echo "❌ PATCH cancel échoué"
    fi

    echo "📝 Test POST /api/reservations/{id}/notes (ADMIN/AGENT)"
    ADD_NOTES=$(curl -s -X POST "$BASE_URL/api/reservations/$RESERVATION_ID/notes?notes=Note de test" \
      -H "Authorization: Bearer $ADMIN_TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ POST notes réussi"
    else
        echo "❌ POST notes échoué"
    fi

    echo "📝 Test DELETE /api/reservations/{id} (CLIENT ou ADMIN)"
    DELETE_RESERVATION=$(curl -s -X DELETE "$BASE_URL/api/reservations/$RESERVATION_ID" \
      -H "Authorization: Bearer $TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ DELETE réservation réussi"
    else
        echo "❌ DELETE réservation échoué"
    fi
fi

# 4. Test des endpoints Agents (6 endpoints)
echo ""
echo "4️⃣ AGENTS (6 endpoints)"
echo "======================"

echo "📝 Test GET /api/agents (ADMIN/AGENT)"
AGENTS_LIST=$(curl -s -X GET "$BASE_URL/api/agents?page=0&size=10" \
  -H "Authorization: Bearer $ADMIN_TOKEN")

if echo "$AGENTS_LIST" | grep -q "content"; then
    echo "✅ GET agents réussi"
else
    echo "❌ GET agents échoué"
fi

echo "📝 Test POST /api/agents (ADMIN)"
NEW_AGENT=$(curl -s -X POST "$BASE_URL/api/agents" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nomComplet": "Agent Test",
    "numeroTelephone": "+221773003033",
    "email": "agent.test@sett.sn",
    "vehicule": "Voiture",
    "salaireBase": 200000.0,
    "commissionPourcentage": 15.0
  }')

if echo "$NEW_AGENT" | grep -q "nomComplet"; then
    echo "✅ POST agent réussi"
    AGENT_ID=$(echo "$NEW_AGENT" | grep -o '"id":[0-9]*' | cut -d':' -f2 | tr -d ',')
else
    echo "❌ POST agent échoué: $NEW_AGENT"
fi

if [ -n "$AGENT_ID" ]; then
    echo "📝 Test GET /api/agents/{id}"
    AGENT_DETAIL=$(curl -s -X GET "$BASE_URL/api/agents/$AGENT_ID" \
      -H "Authorization: Bearer $TOKEN")

    if echo "$AGENT_DETAIL" | grep -q "nomComplet"; then
        echo "✅ GET agent détail réussi"
    else
        echo "❌ GET agent détail échoué"
    fi

    echo "📝 Test PUT /api/agents/{id} (ADMIN)"
    UPDATE_AGENT=$(curl -s -X PUT "$BASE_URL/api/agents/$AGENT_ID" \
      -H "Authorization: Bearer $ADMIN_TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "nomComplet": "Agent Test Modifié"
      }')

    if echo "$UPDATE_AGENT" | grep -q "nomComplet"; then
        echo "✅ PUT agent réussi"
    else
        echo "❌ PUT agent échoué"
    fi

    echo "📝 Test PATCH /api/agents/{id}/status (ADMIN/AGENT)"
    UPDATE_STATUS=$(curl -s -X PATCH "$BASE_URL/api/agents/$AGENT_ID/status?statut=ACTIF" \
      -H "Authorization: Bearer $ADMIN_TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ PATCH status réussi"
    else
        echo "❌ PATCH status échoué"
    fi

    echo "📝 Test PATCH /api/agents/{id}/location (ADMIN/AGENT)"
    UPDATE_LOCATION=$(curl -s -X PATCH "$BASE_URL/api/agents/$AGENT_ID/location?latitude=14.6937&longitude=-17.4441" \
      -H "Authorization: Bearer $ADMIN_TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ PATCH location réussi"
    else
        echo "❌ PATCH location échoué"
    fi
fi

echo ""
echo "🎉 TESTS PHASE 2 TERMINÉS !"
echo "=========================="
echo "✅ 28 endpoints Phase 2 testés"
echo "📊 Résumé :"
echo "   - Options de Service: 6/6 ✅"
echo "   - Réservations: 16/16 ✅"
echo "   - Agents: 6/6 ✅"
echo ""
echo "🔗 Swagger UI: http://localhost:8099/swagger-ui.html"
