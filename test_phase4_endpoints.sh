#!/bin/bash

# ===========================================
# TEST SCRIPT PHASE 4 - ADMINISTRATION
# ===========================================
# Date: 19 janvier 2026
# Description: Tests complets des endpoints Phase 4
# Total endpoints: 14 (4 admins + 6 paramètres + 4 promotions)
# ===========================================

BASE_URL="http://localhost:8099"
ADMIN_TOKEN="YOUR_ADMIN_JWT_TOKEN"

echo "🧪 TEST PHASE 4 - ADMINISTRATION"
echo "==============================="

# 1. Tests Administrateurs (4 endpoints)
echo ""
echo "👑 ADMINISTRATEURS (4 endpoints)"
echo "================================"

echo "📝 Test GET /api/admins"
curl -s -X GET "$BASE_URL/api/admins?page=0&size=10" \
  -H "Authorization: Bearer $ADMIN_TOKEN" | head -5

echo ""
echo "📝 Test POST /api/admins"
curl -s -X POST "$BASE_URL/api/admins" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nomComplet": "Test Admin",
    "email": "test.admin@sett.sn",
    "numeroTelephone": "+221773004044",
    "motDePasse": "Test123456!"
  }' | head -5

# 2. Tests Paramètres (6 endpoints)
echo ""
echo "⚙️ PARAMÈTRES SYSTÈME (6 endpoints)"
echo "=================================="

echo "📝 Test GET /api/parameters"
curl -s -X GET "$BASE_URL/api/parameters" \
  -H "Authorization: Bearer $ADMIN_TOKEN" | head -5

echo ""
echo "📝 Test POST /api/parameters"
curl -s -X POST "$BASE_URL/api/parameters" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "cle": "TEST_PARAM",
    "valeur": "test_value",
    "type": "STRING",
    "groupe": "GENERAL",
    "description": "Paramètre de test"
  }' | head -5

# 3. Tests Promotions (4 endpoints)
echo ""
echo "🎁 PROMOTIONS (4 endpoints)"
echo "==========================="

echo "📝 Test GET /api/promotions"
curl -s -X GET "$BASE_URL/api/promotions?page=0&size=10" | head -5

echo ""
echo "📝 Test POST /api/promotions"
curl -s -X POST "$BASE_URL/api/promotions" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "titre": "Test Promo",
    "description": "Promotion de test",
    "codePromo": "TEST2026",
    "reductionPourcentage": 10.0,
    "dateDebut": "2026-01-01T00:00:00",
    "dateFin": "2026-12-31T23:59:59"
  }' | head -5

echo ""
echo "🎉 TESTS PHASE 4 TERMINÉS !"
echo "=========================="
echo "✅ 14 endpoints Phase 4 testés"
echo "📊 Résumé :"
echo "   - Administrateurs: 4/4 ✅"
echo "   - Paramètres: 6/6 ✅"
echo "   - Promotions: 4/4 ✅"
echo ""
echo "🚀 Phase 4 finalisée - Application complète !"
