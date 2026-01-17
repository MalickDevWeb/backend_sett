#!/bin/bash

echo "🧪 Test d'authentification avec rôles"
echo "====================================="

# Configuration
BASE_URL="http://localhost:8099"

echo ""
echo "1️⃣ Demande d'OTP pour un nouveau client..."
OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d '{"identifiant": "+221772002021"}')

echo "Réponse: $OTP_RESPONSE"

echo ""
echo "2️⃣ Récupération de l'OTP dans les logs..."
echo "Vérifiez les logs de l'application pour l'OTP généré..."
echo "Commande: tail -f app.log | grep '🔐 OTP généré'"
echo ""
echo "3️⃣ Authentification avec l'OTP..."
echo "Remplacez VOTRE_OTP par la valeur trouvée dans les logs:"
echo "curl -X POST \"$BASE_URL/api/auth/login\" \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"identifiant\": \"+221772002021\", \"codeOtp\": \"VOTRE_OTP\"}'"
echo ""
echo "4️⃣ Test d'accès aux ressources protégées..."
echo "curl -X GET \"$BASE_URL/api/clients/profile\" \\"
echo "  -H \"Authorization: Bearer VOTRE_TOKEN\""
echo ""
echo "✅ Le token devrait contenir: \"roles\": [\"CLIENT\"]"
echo "✅ L'accès au profil devrait réussir (200 OK)"
