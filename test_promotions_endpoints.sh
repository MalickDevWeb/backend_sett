#!/bin/bash

# 🎁 TEST ENDPOINTS PROMOTIONS
# ============================

echo "🎁 TEST ENDPOINTS PROMOTIONS"
echo "============================"

# Couleurs pour les logs
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Fonction de log
log() {
    echo -e "${BLUE}[$(date +'%H:%M:%S')]${NC} $1"
}

success() {
    echo -e "${GREEN}✅ $1${NC}"
}

error() {
    echo -e "${RED}❌ $1${NC}"
}

warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

# Configuration
BASE_URL="http://localhost:8099"
ADMIN_EMAIL="admin.test@sett.sn"

# Fonction pour extraire l'OTP du fichier debug
extract_otp() {
    if [ -f "otp_debug.txt" ]; then
        OTP=$(tail -1 otp_debug.txt | tr -d '\n')
        echo $OTP
    else
        echo ""
    fi
}

# 1. Authentification admin
log "Authentification admin..."
OTP_RESPONSE=$(curl -s -X POST $BASE_URL/api/auth/se-connecter-creer \
  -H "Content-Type: application/json" \
  -d "{\"identifiant\": \"$ADMIN_EMAIL\"}")

if [ $? -eq 0 ]; then
    success "OTP admin demandé"

    # Attendre un peu pour que l'OTP soit écrit
    sleep 2

    # Extraire l'OTP
    OTP=$(extract_otp)
    if [ -n "$OTP" ]; then
        success "OTP extrait: $OTP"

        # Se connecter
        AUTH_RESPONSE=$(curl -s -X POST $BASE_URL/api/auth/login \
          -H "Content-Type: application/json" \
          -d "{\"identifiant\": \"$ADMIN_EMAIL\", \"codeOtp\": \"$OTP\"}")

        # Extraire le token JWT
        TOKEN=$(echo $AUTH_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

        if [ -n "$TOKEN" ]; then
            success "Admin authentifié"
            log "Token JWT obtenu"

            # 2. Test GET /api/promotions
            log "Test GET /api/promotions"
            PROMOTIONS_RESPONSE=$(curl -s -X GET "$BASE_URL/api/promotions?page=0&size=10" \
              -H "Authorization: Bearer $TOKEN")

            if echo "$PROMOTIONS_RESPONSE" | grep -q "content\|totalElements"; then
                success "GET promotions réussi"
            else
                error "GET promotions échoué: $PROMOTIONS_RESPONSE"
            fi

            # 3. Test POST /api/promotions
            log "Test POST /api/promotions"
            PROMOTION_DATA='{
                "titre": "Promotion Test",
                "description": "Promotion créée par test automatique",
                "codePromo": "TEST2026",
                "reductionPourcentage": 20.0,
                "typeReduction": "POURCENTAGE",
                "dateDebut": "2026-01-20T00:00:00",
                "dateFin": "2026-12-31T23:59:59",
                "utilisationMaximale": 100,
                "montantMinimum": 5000.0,
                "imageUrl": "https://example.com/promo.jpg",
                "ordreAffichage": 1
            }'

            CREATE_RESPONSE=$(curl -s -X POST $BASE_URL/api/promotions \
              -H "Authorization: Bearer $TOKEN" \
              -H "Content-Type: application/json" \
              -d "$PROMOTION_DATA")

            if echo "$CREATE_RESPONSE" | grep -q '"id"\|"titre"'; then
                success "POST promotion réussi"
                PROMOTION_ID=$(echo $CREATE_RESPONSE | grep -o '"id":[0-9]*' | cut -d':' -f2)

                # 4. Test PUT /api/promotions/{id}
                log "Test PUT /api/promotions/$PROMOTION_ID"
                UPDATE_DATA='{
                    "titre": "Promotion Test Modifiée",
                    "description": "Promotion modifiée par test automatique",
                    "codePromo": "TEST2026MOD",
                    "reductionPourcentage": 25.0,
                    "typeReduction": "POURCENTAGE",
                    "dateDebut": "2026-01-20T00:00:00",
                    "dateFin": "2026-12-31T23:59:59",
                    "utilisationMaximale": 150,
                    "montantMinimum": 7500.0,
                    "imageUrl": "https://example.com/promo-mod.jpg",
                    "ordreAffichage": 2
                }'

                UPDATE_RESPONSE=$(curl -s -X PUT $BASE_URL/api/promotions/$PROMOTION_ID \
                  -H "Authorization: Bearer $TOKEN" \
                  -H "Content-Type: application/json" \
                  -d "$UPDATE_DATA")

                if echo "$UPDATE_RESPONSE" | grep -q '"titre".*"Promotion Test Modifiée"'; then
                    success "PUT promotion réussi"
                else
                    error "PUT promotion échoué: $UPDATE_RESPONSE"
                fi

                # 5. Test DELETE /api/promotions/{id}
                log "Test DELETE /api/promotions/$PROMOTION_ID"
                DELETE_RESPONSE=$(curl -s -X DELETE $BASE_URL/api/promotions/$PROMOTION_ID \
                  -H "Authorization: Bearer $TOKEN")

                if [ $? -eq 0 ]; then
                    success "DELETE promotion réussi"
                else
                    error "DELETE promotion échoué: $DELETE_RESPONSE"
                fi

            else
                error "POST promotion échoué: $CREATE_RESPONSE"
            fi

        else
            error "Échec authentification admin: $AUTH_RESPONSE"
        fi
    else
        error "Impossible d'extraire l'OTP"
    fi
else
    error "Échec demande OTP admin"
fi

echo ""
echo "🎉 TESTS PROMOTIONS TERMINÉS !"
echo "=============================="
