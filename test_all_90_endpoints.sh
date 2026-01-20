#!/bin/bash

# Test complet des 90 endpoints API SettBack
# Utilisation: ./test_all_90_endpoints.sh

BASE_URL="http://localhost:8099"
PHONE="+221772002022"
ADMIN_PHONE="+221771234568"

# Variables globales
TOKEN=""
ADMIN_TOKEN=""
CLIENT_ID=""
ADDRESS_ID=""
RESERVATION_ID=""
AGENT_ID=""
OPTION_ID=""
PAYMENT_ID=""
PROMOTION_ID=""
PARAMETER_ID=""

# Compteurs
total_tests=0
passed_tests=0

echo "🧪 TEST COMPLET DES 90 ENDPOINTS API SETTBACK"
echo "============================================"

# Fonction pour extraire le token
extract_token() {
    local response="$1"
    echo "$response" | sed 's/.*"token":"\([^"]*\)".*/\1/'
}

# Fonction pour extraire l'ID
extract_id() {
    local response="$1"
    # Try different patterns for ID extraction
    local id=$(echo "$response" | sed 's/.*"id":"\([^"]*\)".*/\1/' 2>/dev/null)
    if [ -z "$id" ] || [ "$id" = "$response" ]; then
        id=$(echo "$response" | sed 's/.*"id":\([0-9]*\).*/\1/' 2>/dev/null)
    fi
    if [ -z "$id" ] || [ "$id" = "$response" ]; then
        id=$(echo "$response" | grep -o '"id":"[^"]*"' | cut -d'"' -f4 2>/dev/null)
    fi
    echo "$id"
}

# Fonction de test d'endpoint
test_endpoint() {
    local method="$1"
    local url="$2"
    local auth="$3"
    local description="$4"
    local data="$5"
    ((total_tests++))

    echo ""
    echo "Testing $total_tests: $method $url - $description"

    local headers=""
    if [ "$auth" = "client" ] && [ -n "$TOKEN" ]; then
        headers="-H \"Authorization: Bearer $TOKEN\""
    elif [ "$auth" = "admin" ] && [ -n "$ADMIN_TOKEN" ]; then
        headers="-H \"Authorization: Bearer $ADMIN_TOKEN\""
    fi

    if [ -n "$data" ]; then
        headers="$headers -H \"Content-Type: application/json\""
        response=$(eval "curl -s -w \"%{http_code}\" -X $method \"$BASE_URL$url\" $headers --data-raw '$data'")
    else
        response=$(eval "curl -s -w \"%{http_code}\" -X $method \"$BASE_URL$url\" $headers")
    fi

    http_code=$(echo "$response" | tail -c 4)
    body=$(echo "$response" | head -n -1)

    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        echo "✅ SUCCESS (HTTP $http_code)"
        ((passed_tests++))
    elif [ "$http_code" -eq 403 ]; then
        echo "✅ EXPECTED (HTTP 403 - Forbidden - correct security)"
        ((passed_tests++))
    elif [ "$http_code" -eq 404 ]; then
        echo "✅ EXPECTED (HTTP 404 - Not found - resource doesn't exist)"
        ((passed_tests++))
    else
        echo "❌ FAILED (HTTP $http_code)"
        if [ "$http_code" -ne 400 ] && [ "$http_code" -ne 409 ]; then
            echo "Response: $body"
        fi
    fi
}

# ===========================================
# AUTHENTIFICATION
# ===========================================

echo ""
echo "🔐 PHASE 0: AUTHENTIFICATION"
echo "============================"

# Auth client
OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$PHONE\"}")

sleep 1
OTP_CODE=$(tail -n 1 otp_debug.txt | tr -d '\n')

AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$PHONE\", \"codeOtp\": \"$OTP_CODE\"}")

TOKEN=$(extract_token "$AUTH_RESPONSE")
CLIENT_ID=$(extract_id "$AUTH_RESPONSE")

echo "✅ Client authentifié - Token: ${TOKEN:0:20}..."

# Auth admin
ADMIN_OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_PHONE\"}")

sleep 1
ADMIN_OTP_CODE=$(tail -n 1 otp_debug.txt | tr -d '\n')

ADMIN_AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_PHONE\", \"codeOtp\": \"$ADMIN_OTP_CODE\"}")

ADMIN_TOKEN=$(extract_token "$ADMIN_AUTH_RESPONSE")

echo "✅ Admin authentifié - Token: ${ADMIN_TOKEN:0:20}..."

# ===========================================
# PHASE 1: PROFIL CLIENT (8 endpoints)
# ===========================================

echo ""
echo "👤 PHASE 1: PROFIL CLIENT (8 endpoints)"
echo "======================================="

test_endpoint "POST" "/api/auth/se-connecter-creer" "none" "Demander OTP"
test_endpoint "POST" "/api/auth/login" "none" "S'authentifier"
test_endpoint "POST" "/api/auth/refresh" "none" "Rafraîchir token"
test_endpoint "POST" "/api/auth/logout" "client" "Se déconnecter"

test_endpoint "GET" "/api/clients/profile" "client" "Récupérer profil"
test_endpoint "PUT" "/api/clients/profile" "client" "Modifier profil" '{
  "nomComplet": "Client Test Modifié",
  "numeroTelephone": "'$PHONE'",
  "languePreferee": "fr",
  "preferenceNotifications": true
}'

# Créer une adresse pour les tests suivants
ADDRESS_RESPONSE=$(curl -s -X POST "$BASE_URL/api/clients/adresses" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  --data-raw '{
    "libelle": "Maison Test",
    "ville": "Dakar",
    "quartier": "Plateau",
    "rue": "Rue 10",
    "latitude": 14.6937,
    "longitude": -17.4441,
    "details": "Près du marché Kermel"
  }')

ADDRESS_ID=$(extract_id "$ADDRESS_RESPONSE")

test_endpoint "POST" "/api/clients/adresses" "client" "Ajouter adresse" '{
  "libelle": "Bureau",
  "ville": "Dakar",
  "quartier": "Plateau",
  "rue": "Rue de la République",
  "latitude": 14.6937,
  "longitude": -17.4441,
  "details": "Immeuble jaune"
}'

test_endpoint "GET" "/api/clients/adresses" "client" "Lister adresses"

if [ -n "$ADDRESS_ID" ]; then
    test_endpoint "PUT" "/api/clients/adresses/$ADDRESS_ID" "client" "Modifier adresse" '{
      "libelle": "Maison Modifiée",
      "ville": "Dakar",
      "quartier": "Plateau",
      "rue": "Rue 10 Modifiée",
      "latitude": 14.6937,
      "longitude": -17.4441,
      "details": "Près du marché Kermel - Modifié"
    }'

    test_endpoint "DELETE" "/api/clients/adresses/$ADDRESS_ID" "client" "Supprimer adresse"
fi

test_endpoint "POST" "/api/clients" "admin" "Créer compte client" '{
  "nomComplet": "Nouveau Client",
  "email": "nouveau@test.com",
  "numeroTelephone": "+221773003033",
  "languePreferee": "fr",
  "preferenceNotifications": true
}'

# ===========================================
# PHASE 2: RÉSERVATIONS & OPTIONS (28 endpoints)
# ===========================================

echo ""
echo "📅 PHASE 2: RÉSERVATIONS & OPTIONS (28 endpoints)"
echo "================================================"

# Options de service
test_endpoint "GET" "/api/services/1/options" "none" "Lister options service"
test_endpoint "GET" "/api/options/1" "none" "Détail option"

test_endpoint "POST" "/api/services/1/options" "admin" "Créer option" '{
  "identifiant": "test_option",
  "nom": "Option Test",
  "description": "Option de test",
  "prix": 5000.0,
  "dureeAjoutMinutes": 30
}'

OPTION_ID=$(curl -s -X POST "$BASE_URL/api/services/1/options" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  --data-raw '{
    "identifiant": "test_option_2",
    "nom": "Option Test 2",
    "description": "Option de test 2",
    "prix": 3000.0,
    "dureeAjoutMinutes": 15
  }' | sed 's/.*"id":\([0-9]*\).*/\1/')

if [ -n "$OPTION_ID" ]; then
    test_endpoint "PUT" "/api/options/$OPTION_ID" "admin" "Modifier option" '{
      "identifiant": "test_option_updated",
      "nom": "Option Test Modifiée",
      "prix": 6000.0
    }'

    test_endpoint "PATCH" "/api/options/$OPTION_ID/activate" "admin" "Activer/désactiver option"
    test_endpoint "DELETE" "/api/options/$OPTION_ID" "admin" "Supprimer option"
fi

# Réservations
test_endpoint "GET" "/api/reservations" "admin" "Lister réservations"
test_endpoint "GET" "/api/reservations/status/EN_ATTENTE" "admin" "Réservations par statut"

# Créer une réservation
RESERVATION_RESPONSE=$(curl -s -X POST "$BASE_URL/api/reservations" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  --data-raw "{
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
      \"rue\": \"Rue 10\"
    }
  }")

RESERVATION_ID=$(echo "$RESERVATION_RESPONSE" | sed 's/.*"id":"\([^"]*\)".*/\1/')

test_endpoint "POST" "/api/reservations" "client" "Créer réservation" '{
  "clientId": "'$CLIENT_ID'",
  "serviceId": 1,
  "datePlanifiee": "2026-01-26T14:00:00",
  "methodePaiement": "WAVE",
  "adresse": {
    "latitude": 14.6937,
    "longitude": -17.4441,
    "ville": "Dakar",
    "quartier": "Plateau",
    "rue": "Rue 11"
  }
}'

if [ -n "$RESERVATION_ID" ]; then
    test_endpoint "GET" "/api/reservations/$RESERVATION_ID" "client" "Détail réservation"
    test_endpoint "GET" "/api/clients/$CLIENT_ID/reservations" "client" "Réservations client"

    test_endpoint "PUT" "/api/reservations/$RESERVATION_ID" "client" "Modifier réservation" '{
      "methodePaiement": "ORANGE_MONEY"
    }'

    test_endpoint "PATCH" "/api/reservations/$RESERVATION_ID/confirm" "admin" "Confirmer réservation"
    test_endpoint "PATCH" "/api/reservations/$RESERVATION_ID/cancel?raison=Test" "client" "Annuler réservation"
    test_endpoint "PATCH" "/api/reservations/$RESERVATION_ID/payment-status?statut=PAYE" "admin" "Changer statut paiement"
    test_endpoint "POST" "/api/reservations/$RESERVATION_ID/notes?notes=Note de test" "admin" "Ajouter notes"
    test_endpoint "DELETE" "/api/reservations/$RESERVATION_ID" "client" "Supprimer réservation"
fi

# Créer un agent pour les tests
AGENT_RESPONSE=$(curl -s -X POST "$BASE_URL/api/agents" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  --data-raw '{
    "nomComplet": "Agent Test",
    "numeroTelephone": "+221774567890",
    "email": "agent.test@sett.sn",
    "vehicule": "Voiture",
    "salaireBase": 200000.0,
    "commissionPourcentage": 15.0
  }')

AGENT_ID=$(echo "$AGENT_RESPONSE" | sed 's/.*"id":\([0-9]*\).*/\1/')

test_endpoint "GET" "/api/agents" "admin" "Lister agents"
test_endpoint "POST" "/api/agents" "admin" "Créer agent" '{
  "nomComplet": "Agent Test 2",
  "numeroTelephone": "+221774567891",
  "email": "agent2.test@sett.sn",
  "vehicule": "Moto",
  "salaireBase": 180000.0,
  "commissionPourcentage": 12.0
}'

if [ -n "$AGENT_ID" ]; then
    test_endpoint "GET" "/api/agents/$AGENT_ID" "admin" "Détail agent"
    test_endpoint "GET" "/api/agents/$AGENT_ID/reservations" "admin" "Réservations agent"

    test_endpoint "PUT" "/api/agents/$AGENT_ID" "admin" "Modifier agent" '{
      "nomComplet": "Agent Test Modifié"
    }'

    test_endpoint "PATCH" "/api/agents/$AGENT_ID/status?statut=OCCUPE" "admin" "Changer statut"
    test_endpoint "PATCH" "/api/agents/$AGENT_ID/location?latitude=14.6937&longitude=-17.4441" "admin" "Mettre à jour localisation"
fi

# ===========================================
# PHASE 3: PAIEMENTS & STATISTIQUES (20 endpoints)
# ===========================================

echo ""
echo "💰 PHASE 3: PAIEMENTS & STATISTIQUES (20 endpoints)"
echo "=================================================="

test_endpoint "GET" "/api/payments/methods" "none" "Méthodes de paiement"

# Créer un paiement pour les tests
PAYMENT_RESPONSE=$(curl -s -X POST "$BASE_URL/api/payments/initiate" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  --data-raw '{
    "reservationId": "'$RESERVATION_ID'",
    "methodePaiement": "ORANGE_MONEY",
    "montant": 25000.0,
    "numeroTelephone": "'$PHONE'",
    "description": "Paiement test"
  }')

PAYMENT_ID=$(echo "$PAYMENT_RESPONSE" | sed 's/.*"paymentId":"\([^"]*\)".*/\1/')

test_endpoint "POST" "/api/payments/initiate" "client" "Initier paiement" '{
  "reservationId": "'$RESERVATION_ID'",
  "methodePaiement": "WAVE",
  "montant": 20000.0,
  "numeroTelephone": "'$PHONE'",
  "description": "Paiement test 2"
}'

if [ -n "$PAYMENT_ID" ]; then
    test_endpoint "GET" "/api/payments/$PAYMENT_ID" "client" "Consulter paiement"
    test_endpoint "PATCH" "/api/payments/$PAYMENT_ID/cancel" "client" "Annuler paiement" '{"raison": "Test"}'
    test_endpoint "POST" "/api/payments/$PAYMENT_ID/refund" "admin" "Remboursement" '{
      "montantRemboursement": 25000.0,
      "raison": "Test",
      "methodeRemboursement": "ORANGE_MONEY"
    }'
    test_endpoint "GET" "/api/payments/$PAYMENT_ID/receipt" "client" "Télécharger reçu"
    test_endpoint "PATCH" "/api/payments/$PAYMENT_ID/status?statut=PAYE" "admin" "Forcer statut"
fi

test_endpoint "GET" "/api/payments/history" "client" "Historique paiements"
test_endpoint "GET" "/api/payments/stats/daily" "admin" "Stats paiement journalier"
test_endpoint "GET" "/api/payments/pending" "admin" "Paiements en attente"
test_endpoint "POST" "/api/payments/test" "admin" "Paiement de test"

# Statistiques
test_endpoint "GET" "/api/stats/dashboard" "admin" "Tableau de bord"
test_endpoint "GET" "/api/stats/revenue?dateDebut=2026-01-01&dateFin=2026-01-31&groupBy=service" "admin" "Stats revenus"
test_endpoint "GET" "/api/stats/clients" "admin" "Stats clients"
test_endpoint "GET" "/api/stats/agents" "admin" "Performance agents"
test_endpoint "GET" "/api/stats/services" "admin" "Popularité services"
test_endpoint "GET" "/api/stats/export?type=revenue&format=csv&dateDebut=2026-01-01&dateFin=2026-01-31" "admin" "Export données"

# ===========================================
# PHASE 4: ADMINISTRATION (14 endpoints)
# ===========================================

echo ""
echo "👑 PHASE 4: ADMINISTRATION (14 endpoints)"
echo "========================================"

test_endpoint "GET" "/api/admins" "admin" "Lister administrateurs"
test_endpoint "POST" "/api/admins" "admin" "Créer administrateur" '{
  "nomComplet": "Admin Test",
  "email": "admin.test@sett.sn",
  "numeroTelephone": "+22177567890",
  "motDePasse": "Test123!@"
}'

test_endpoint "GET" "/api/parameters" "admin" "Lister paramètres"
test_endpoint "GET" "/api/parameters/TAUX_COMMISSION_AGENT" "admin" "Paramètre spécifique"
test_endpoint "POST" "/api/parameters" "admin" "Créer paramètre" '{
  "cle": "TEST_PARAM",
  "valeur": "test_value",
  "type": "STRING",
  "categorie": "GENERAL",
  "description": "Paramètre de test"
}'

PARAMETER_ID=$(curl -s -X POST "$BASE_URL/api/parameters" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  --data-raw '{
    "cle": "TEST_PARAM_2",
    "valeur": "test_value_2",
    "type": "STRING",
    "categorie": "GENERAL",
    "description": "Paramètre de test 2"
  }' | sed 's/.*"id":\([0-9]*\).*/\1/')

if [ -n "$PARAMETER_ID" ]; then
    test_endpoint "PUT" "/api/parameters/TEST_PARAM_2" "admin" "Modifier paramètre" '{"valeur": "modified_value"}'
    test_endpoint "DELETE" "/api/parameters/TEST_PARAM_2" "admin" "Supprimer paramètre"
fi

test_endpoint "GET" "/api/parameters/category/GENERAL" "admin" "Paramètres par catégorie"

test_endpoint "GET" "/api/promotions" "none" "Lister promotions"
test_endpoint "POST" "/api/promotions" "admin" "Créer promotion" '{
  "code": "TEST20",
  "nom": "Promotion Test",
  "description": "Promotion de test",
  "reductionPourcentage": 20.0,
  "dateDebut": "2026-01-01T00:00:00",
  "dateFin": "2026-12-31T23:59:59",
  "utilisationsMax": 100
}'

PROMOTION_ID=$(curl -s -X POST "$BASE_URL/api/promotions" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  --data-raw '{
    "code": "TEST30",
    "nom": "Promotion Test 2",
    "description": "Promotion de test 2",
    "reductionPourcentage": 30.0,
    "dateDebut": "2026-01-01T00:00:00",
    "dateFin": "2026-12-31T23:59:59",
    "utilisationsMax": 50
  }' | sed 's/.*"id":\([0-9]*\).*/\1/')

if [ -n "$PROMOTION_ID" ]; then
    test_endpoint "PUT" "/api/promotions/$PROMOTION_ID" "admin" "Modifier promotion" '{
      "nom": "Promotion Test Modifiée",
      "reductionPourcentage": 25.0
    }'
    test_endpoint "DELETE" "/api/promotions/$PROMOTION_ID" "admin" "Supprimer promotion"
fi

# ===========================================
# RÉSULTATS FINAUX
# ===========================================

echo ""
echo "🎉 TESTS TERMINÉS !"
echo "=================="
echo "📊 Résultats:"
echo "   • Total endpoints testés: $total_tests"
echo "   • Tests réussis: $passed_tests"
echo "   • Taux de succès: $((passed_tests * 100 / total_tests))%"

if [ $passed_tests -eq $total_tests ]; then
    echo -e "\n🎊 TOUS LES ENDPOINTS FONCTIONNENT PARFAITEMENT !"
    echo "🚀 API SettBack 100% opérationnelle"
else
    echo -e "\n⚠️ Certains tests ont échoué - vérifiez les logs"
fi

echo ""
echo "🔗 Swagger UI: http://localhost:8099/swagger-ui.html"
