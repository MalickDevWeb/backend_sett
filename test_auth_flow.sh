#!/bin/bash

# Test du flow d'authentification unifié
# Utilisation: ./test_auth_flow.sh

BASE_URL="http://localhost:8099/api/auth"

echo "🚀 Test du flow d'authentification unifié"
echo "=========================================="

# Test 1: Inscription avec numéro de téléphone
echo ""
echo "📱 Test 1: Inscription avec numéro de téléphone"
echo "-----------------------------------------------"

RESPONSE=$(curl -s -X POST "$BASE_URL/init-auth" \
  -H "Content-Type: application/json" \
  -d '{"identifiant":"+221771234568"}')

echo "Réponse init-auth: $RESPONSE"

# Extraire le code OTP du log (simulation)
OTP_CODE="123456"  # En production, récupérer du log ou SMS réel

echo ""
echo "🔐 Test 2: Login avec OTP (devrait créer le compte)"
echo "---------------------------------------------------"

LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\":\"+221771234568\", \"codeOtp\":\"$OTP_CODE\"}")

echo "Réponse login: $LOGIN_RESPONSE"

# Test 3: Connexion d'un utilisateur existant
echo ""
echo "🔄 Test 3: Connexion d'utilisateur existant"
echo "------------------------------------------"

RESPONSE_EXISTING=$(curl -s -X POST "$BASE_URL/init-auth" \
  -H "Content-Type: application/json" \
  -d '{"identifiant":"+221771234568"}')

echo "Réponse init-auth (utilisateur existant): $RESPONSE_EXISTING"

echo ""
echo "✅ Tests terminés !"
echo ""
echo "📝 Note: En développement, les OTP sont simulés."
echo "    Vérifiez les logs de l'application pour voir les codes générés."
