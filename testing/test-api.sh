#!/bin/bash
# ============================================
# Full API Test Suite
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
DATA_DIR="$SCRIPT_DIR/data"
BASE_URL="${BASE_URL:-http://localhost:8086/api}"

GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

PASS=0
FAIL=0
TOTAL=0

run_test() {
    local name="$1"
    local expected_status="$2"
    local actual_status="$3"
    ((TOTAL++))
    
    if [ "$actual_status" = "$expected_status" ]; then
        echo -e "  ${GREEN}✅ PASS${NC} - $name"
        ((PASS++))
    else
        echo -e "  ${RED}❌ FAIL${NC} - $name (expected: $expected_status, got: $actual_status)"
        ((FAIL++))
    fi
}

echo "============================================"
echo "  API Test Suite - Java Spark Wrapper"
echo "  $(date)"
echo "============================================"
echo ""

# ---- Spark Status ----
echo -e "${BLUE}1. Spark Session${NC}"
STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/spark/status")
run_test "GET /api/spark/status" "200" "$STATUS"

ACTIVE=$(curl -s "$BASE_URL/spark/status" | grep -o '"active":true')
run_test "Spark session is active" '"active":true' "$ACTIVE"
echo ""

# ---- File Upload ----
echo -e "${BLUE}2. File Operations${NC}"
UPLOAD_STATUS=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/files/upload" \
    -F "file=@$DATA_DIR/employees.csv" \
    -F "format=csv" \
    -F "datasetName=test_employees")
run_test "POST /api/files/upload (CSV)" "200" "$UPLOAD_STATUS"

UPLOAD_JSON=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/files/upload" \
    -F "file=@$DATA_DIR/products.json" \
    -F "format=json" \
    -F "datasetName=test_products")
run_test "POST /api/files/upload (JSON)" "200" "$UPLOAD_JSON"
echo ""

# ---- Dataset Operations ----
echo -e "${BLUE}3. Dataset Operations${NC}"
DS_STATUS=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/datasets")
run_test "GET /api/datasets" "200" "$DS_STATUS"

DS_INFO=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/datasets/test_employees")
run_test "GET /api/datasets/test_employees" "200" "$DS_INFO"

DS_SCHEMA=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/datasets/test_employees/schema")
run_test "GET /api/datasets/{name}/schema" "200" "$DS_SCHEMA"

DS_PREVIEW=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/datasets/test_employees/preview?rows=5")
run_test "GET /api/datasets/{name}/preview" "200" "$DS_PREVIEW"
echo ""

# ---- Query Operations ----
echo -e "${BLUE}4. Query Operations${NC}"

# Simple SELECT
Q1=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT * FROM test_employees LIMIT 5"}')
run_test "Simple SELECT query" "200" "$Q1"

# WHERE clause
Q2=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT name, salary FROM test_employees WHERE salary > 70000"}')
run_test "WHERE clause query" "200" "$Q2"

# GROUP BY
Q3=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT department, AVG(salary) as avg_sal, COUNT(*) as cnt FROM test_employees GROUP BY department"}')
run_test "GROUP BY aggregation" "200" "$Q3"

# ORDER BY
Q4=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT name, salary FROM test_employees ORDER BY salary DESC LIMIT 3"}')
run_test "ORDER BY query" "200" "$Q4"

# Query validation
Q5=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/queries/validate" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT * FROM test_employees"}')
run_test "Query validation (safe)" "200" "$Q5"

# Query history
Q6=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/queries/history")
run_test "GET /api/queries/history" "200" "$Q6"
echo ""

# ---- Export Operations ----
echo -e "${BLUE}5. Export Operations${NC}"
EX_CSV=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/export/csv" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT * FROM test_employees LIMIT 5","filename":"test_export"}')
run_test "Export to CSV" "200" "$EX_CSV"

EX_JSON=$(curl -s -o /dev/null -w "%{http_code}" \
    -X POST "$BASE_URL/export/json" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT * FROM test_employees LIMIT 5","filename":"test_export"}')
run_test "Export to JSON" "200" "$EX_JSON"
echo ""

# ---- Dataset Rename ----
echo -e "${BLUE}6. Dataset Management${NC}"
RN=$(curl -s -o /dev/null -w "%{http_code}" \
    -X PUT "$BASE_URL/datasets/test_products/rename?newName=products_renamed")
run_test "Rename dataset" "200" "$RN"

# Rename back
curl -s -X PUT "$BASE_URL/datasets/products_renamed/rename?newName=test_products" > /dev/null 2>&1

# Delete test dataset
DEL=$(curl -s -o /dev/null -w "%{http_code}" \
    -X DELETE "$BASE_URL/datasets/test_products")
run_test "Delete dataset" "200" "$DEL"
echo ""

# ---- Summary ----
echo "============================================"
echo -e "  Results: ${GREEN}$PASS passed${NC} / ${RED}$FAIL failed${NC} / $TOTAL total"
echo "============================================"

[ "$FAIL" -eq 0 ] && exit 0 || exit 1
