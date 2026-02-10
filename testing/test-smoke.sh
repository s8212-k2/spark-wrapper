#!/bin/bash
# ============================================
# Quick Smoke Test - Basic sanity check
# ============================================

BASE_URL="${BASE_URL:-http://localhost:8086}"

GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

echo "Smoke Test - $(date)"
echo ""

# Check app is running
if ! curl -s "$BASE_URL" > /dev/null 2>&1; then
    echo -e "${RED}❌ Application not running on $BASE_URL${NC}"
    exit 1
fi

echo -e "${GREEN}✅ Application is running${NC}"

# Check Spark
SPARK=$(curl -s "$BASE_URL/api/spark/status")
if echo "$SPARK" | grep -q '"active":true'; then
    echo -e "${GREEN}✅ Spark is active${NC}"
else
    echo -e "${RED}❌ Spark is not active${NC}"
    exit 1
fi

# Quick query test (if any dataset exists)
DS=$(curl -s "$BASE_URL/api/datasets")
if echo "$DS" | grep -q '"count":0' || echo "$DS" | grep -q '"datasets":\[\]'; then
    echo -e "${GREEN}✅ API responding (no datasets loaded)${NC}"
else
    echo -e "${GREEN}✅ API responding with datasets${NC}"
fi

echo ""
echo -e "${GREEN}All smoke tests passed!${NC}"
