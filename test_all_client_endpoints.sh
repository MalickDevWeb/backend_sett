#!/bin/bash

echo "🧪 TEST COMPLET DE TOUS LES ENDPOINTS CLIENTS"
echo "============================================"

BASE_URL="http://localhost:8099"
PHONE="+221772002022"
OTP_CODE=""

# Fonction pour demander l'OTP à l'utilisateur
get_otp_from_user() {
    echo "🔍 Veuillez vérifier les logs de l'application et entrer l'OTP généré:"
    echo "   (Regardez dans le terminal où l'application Spring Boot tourne)"
    echo "   Cherchez la ligne: 🔐 OTP généré: XXXXXX"
    read -p "Entrez l'OTP (6 chiffres): " OTP_CODE
    if [ -z "$OTP_CODE" ] || ! [[ "$OTP_CODE" =~ ^[0-9]{6}$ ]]; then
        echo "❌ OTP invalide (doit être 6 chiffres)"
        return 1
    fi
    echo "✅ OTP saisi: $OTP_CODE"
    return 0
}

# Fonction pour extraire le token JWT
extract_token() {
    local response="$1"
    TOKEN=$(echo "$response" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
    if [ -z "$TOKEN" ]; then
        echo "❌ Impossible d'extraire le token"
        return 1
    fi
    echo "✅ Token extrait"
    return 0
}

echo ""
echo "1️⃣ TEST AUTHENTIFICATION"
echo "========================"

# 1.1 Demander OTP
echo "📱 Demande d'OTP pour $PHONE..."
OTP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/se-connecter-creer" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$PHONE\"}")

if echo "$OTP_RESPONSE" | grep -q "OTP envoyé"; then
    echo "✅ OTP demandé avec succès"
else
    echo "❌ Échec de la demande OTP: $OTP_RESPONSE"
    exit 1
fi

# 1.2 Récupérer l'OTP automatiquement
sleep 1
OTP_CODE=$(tail -n 1 otp_debug.txt | tr -d '\n')
echo "🔑 OTP extrait automatiquement: $OTP_CODE"

# 1.3 S'authentifier
echo "🔐 Authentification avec OTP..."
AUTH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$PHONE\", \"codeOtp\": \"$OTP_CODE\"}")

if echo "$AUTH_RESPONSE" | grep -q "token"; then
    echo "✅ Authentification réussie"
    if ! extract_token "$AUTH_RESPONSE"; then
        exit 1
    fi
else
    echo "❌ Échec de l'authentification: $AUTH_RESPONSE"
    exit 1
fi

echo ""
echo "2️⃣ TEST ENDPOINTS PROFIL CLIENT"
echo "==============================="

# 2.1 Obtenir le profil
echo "👤 Récupération du profil..."
PROFILE_RESPONSE=$(curl -s -X GET "$BASE_URL/api/clients/profile" \
  -H "Authorization: Bearer $TOKEN")

if echo "$PROFILE_RESPONSE" | grep -q "nomComplet"; then
    echo "✅ Profil récupéré avec succès"
else
    echo "❌ Échec récupération profil: $PROFILE_RESPONSE"
fi

# 2.2 Modifier le profil
echo "✏️ Modification du profil..."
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
    echo "✅ Profil modifié avec succès"
else
    echo "❌ Échec modification profil: $UPDATE_PROFILE"
fi

echo ""
echo "3️⃣ TEST ENDPOINTS ADRESSES"
echo "==========================="

# 3.1 Ajouter une adresse
echo "📍 Ajout d'une adresse..."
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
    "details": "Près du marché Kermel",
    "estPrincipale": true
  }')

if echo "$ADD_ADDRESS" | grep -q "libelle"; then
    echo "✅ Adresse ajoutée avec succès"
    ADDRESS_ID=$(echo "$ADD_ADDRESS" | grep -o '"id":[0-9]*' | cut -d':' -f2)
else
    echo "❌ Échec ajout adresse: $ADD_ADDRESS"
fi

# 3.2 Lister les adresses
echo "📋 Liste des adresses..."
LIST_ADDRESSES=$(curl -s -X GET "$BASE_URL/api/clients/adresses" \
  -H "Authorization: Bearer $TOKEN")

if echo "$LIST_ADDRESSES" | grep -q "libelle"; then
    echo "✅ Adresses listées avec succès"
else
    echo "❌ Échec listage adresses: $LIST_ADDRESSES"
fi

# 3.3 Modifier l'adresse (si ID récupéré)
if [ -n "$ADDRESS_ID" ]; then
    echo "🔄 Modification de l'adresse..."
    UPDATE_ADDRESS=$(curl -s -X PUT "$BASE_URL/api/clients/adresses/$ADDRESS_ID" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "libelle": "Maison Test Modifiée",
        "ville": "Dakar",
        "quartier": "Plateau",
        "rue": "Rue de Test Modifiée",
        "latitude": 14.6937,
        "longitude": -17.4441,
        "details": "Près du marché Kermel - Modifié",
        "estPrincipale": true
      }')

    if echo "$UPDATE_ADDRESS" | grep -q "libelle"; then
        echo "✅ Adresse modifiée avec succès"
    else
        echo "❌ Échec modification adresse: $UPDATE_ADDRESS"
    fi

    # 3.4 Supprimer l'adresse
    echo "🗑️ Suppression de l'adresse..."
    DELETE_ADDRESS=$(curl -s -X DELETE "$BASE_URL/api/clients/adresses/$ADDRESS_ID" \
      -H "Authorization: Bearer $TOKEN")

    if [ $? -eq 0 ]; then
        echo "✅ Adresse supprimée avec succès"
    else
        echo "❌ Échec suppression adresse: $DELETE_ADDRESS"
    fi
fi

echo ""
echo "4️⃣ TEST CRÉATION COMPTE"
echo "========================"

# 4.1 Créer un nouveau compte
echo "👤 Création d'un nouveau compte..."
NEW_PHONE="+221773003033"
CREATE_ACCOUNT=$(curl -s -X POST "$BASE_URL/api/clients" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nomComplet": "Nouveau Client Test",
    "email": "nouveau_client@test.com",
    "numeroTelephone": "'$NEW_PHONE'",
    "languePreferee": "fr",
    "preferenceNotifications": true
  }')

if echo "$CREATE_ACCOUNT" | grep -q "nomComplet"; then
    echo "✅ Nouveau compte créé avec succès"
else
    echo "❌ Échec création compte: $CREATE_ACCOUNT"
fi

echo ""
echo "5️⃣ TEST REFRESH TOKEN"
echo "======================"

# 5.1 Rafraîchir le token
echo "🔄 Rafraîchissement du token..."
REFRESH_TOKEN=$(echo "$AUTH_RESPONSE" | grep -o '"refreshToken":"[^"]*"' | cut -d'"' -f4)
REFRESH_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/refresh?refreshToken=$REFRESH_TOKEN")

if echo "$REFRESH_RESPONSE" | grep -q "token"; then
    echo "✅ Token rafraîchi avec succès"
else
    echo "❌ Échec rafraîchissement token: $REFRESH_RESPONSE"
fi

echo ""
echo "6️⃣ TEST DÉCONNEXION"
echo "===================="

# 6.1 Déconnexion
echo "👋 Déconnexion..."
LOGOUT_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/logout" \
  -H "Authorization: Bearer $TOKEN")

if [ $? -eq 0 ]; then
    echo "✅ Déconnexion réussie"
else
    echo "❌ Échec déconnexion: $LOGOUT_RESPONSE"
fi

echo ""
echo "🎉 TESTS TERMINÉS !"
echo "==================="
echo "✅ Tous les endpoints clients ont été testés"
echo "📋 Voir CLIENT_ENDPOINTS.md pour la documentation complète"
echo "🔗 Swagger UI: http://localhost:8099/swagger-ui.html"
