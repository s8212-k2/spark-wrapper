#!/bin/bash
# ============================================
# Health Check Script
# ============================================

APP_PORT="${APP_PORT:-8086}"
BASE_URL="http://localhost:$APP_PORT"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "============================================"
echo "  Health Check - Java Spark Wrapper"
echo "============================================"
echo ""

PASS=0
FAIL=0

check() {
    local name="$1"
    local result="$2"
    if [ "$result" -eq 0 ]; then
        echo -e "  ${GREEN}✅ PASS${NC} - $name"
        ((PASS++))
    else
        echo -e "  ${RED}❌ FAIL${NC} - $name"
        ((FAIL++))
    fi
}

# 1. Web UI accessible
echo "1. Web Application"
curl -s -o /dev/null -w "%{http_code}" "$BASE_URL" | grep -q "200"
check "Web UI accessible" $?

# 2. Spark status
echo ""
echo "2. Spark Engine"
SPARK_RESP=$(curl -s "$BASE_URL/api/spark/status")
echo "$SPARK_RESP" | grep -q '"active":true'
check "Spark session active" $?

echo "$SPARK_RESP" | grep -q '"version"'
check "Spark version available" $?

# 3. API endpoints
echo ""
echo "3. REST API Endpoints"

curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/api/datasets" | grep -q "200"
check "GET /api/datasets" $?

curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/api/spark/status" | grep -q "200"
check "GET /api/spark/status" $?

curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/api/queries/history" | grep -q "200"
check "GET /api/queries/history" $?

# 4. File system
echo ""
echo "4. File System"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

[ -d "$PROJECT_DIR/uploads" ]
check "uploads/ directory exists" $?

[ -d "$PROJECT_DIR/exports" ]
check "exports/ directory exists" $?

[ -d "$PROJECT_DIR/logs" ]
check "logs/ directory exists" $?

[ -w "$PROJECT_DIR/uploads" ]
check "uploads/ is writable" $?

# 5. Java
echo ""
echo "5. Runtime"
java -version > /dev/null 2>&1
check "Java available" $?

JAVA_VER=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
[ "$JAVA_VER" -ge 17 ] 2>/dev/null
check "Java 17+ (found: $JAVA_VER)" $?

# Summary
echo ""
echo "============================================"
TOTAL=$((PASS + FAIL))
echo -e "  Results: ${GREEN}$PASS passed${NC} / ${RED}$FAIL failed${NC} / $TOTAL total"
echo "============================================"

[ "$FAIL" -eq 0 ] && exit 0 || exit 1
