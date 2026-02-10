#!/bin/bash
# ============================================
# JOIN Operations Test Suite
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DATA_DIR="$SCRIPT_DIR/data"
BASE_URL="${BASE_URL:-http://localhost:8086/api}"

GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

PASS=0
FAIL=0

run_test() {
    local name="$1"
    local expected="$2"
    local actual="$3"
    if [ "$actual" = "$expected" ]; then
        echo -e "  ${GREEN}✅ PASS${NC} - $name"
        ((PASS++))
    else
        echo -e "  ${RED}❌ FAIL${NC} - $name"
        ((FAIL++))
    fi
}

echo "============================================"
echo "  JOIN Test Suite"
echo "============================================"
echo ""

# Load datasets
echo -e "${BLUE}Loading datasets...${NC}"
for file in employees departments projects; do
    EXT="csv"
    curl -s -X POST "$BASE_URL/files/upload" \
        -F "file=@$DATA_DIR/${file}.csv" \
        -F "format=csv" \
        -F "datasetName=j_${file}" > /dev/null
    echo "  Loaded: j_${file}"
done
echo ""

# INNER JOIN
echo -e "${BLUE}Test 1: INNER JOIN${NC}"
R1=$(curl -s -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT e.name, d.dept_name FROM j_employees e INNER JOIN j_departments d ON e.department = d.dept_name"}')
echo "$R1" | grep -q '"success":true'
run_test "INNER JOIN employees-departments" "0" "$?"

# LEFT JOIN
echo -e "${BLUE}Test 2: LEFT JOIN${NC}"
R2=$(curl -s -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT p.project_name, e.name FROM j_projects p LEFT JOIN j_employees e ON p.employee_id = e.id"}')
echo "$R2" | grep -q '"success":true'
run_test "LEFT JOIN projects-employees" "0" "$?"

# Three-way JOIN
echo -e "${BLUE}Test 3: Three-Way JOIN${NC}"
R3=$(curl -s -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT e.name, d.dept_name, p.project_name FROM j_employees e JOIN j_departments d ON e.department = d.dept_name JOIN j_projects p ON e.id = p.employee_id"}')
echo "$R3" | grep -q '"success":true'
run_test "Three-way JOIN" "0" "$?"

# Aggregate JOIN
echo -e "${BLUE}Test 4: Aggregate JOIN${NC}"
R4=$(curl -s -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT d.dept_name, COUNT(e.id) as emp_count, SUM(p.budget) as total_budget FROM j_departments d LEFT JOIN j_employees e ON d.dept_name = e.department LEFT JOIN j_projects p ON e.id = p.employee_id GROUP BY d.dept_name"}')
echo "$R4" | grep -q '"success":true'
run_test "Aggregate JOIN with GROUP BY" "0" "$?"

# Self JOIN
echo -e "${BLUE}Test 5: Self JOIN${NC}"
R5=$(curl -s -X POST "$BASE_URL/queries/execute" \
    -H "Content-Type: application/json" \
    -d '{"sql":"SELECT a.name, b.name as colleague FROM j_employees a JOIN j_employees b ON a.department = b.department AND a.id < b.id"}')
echo "$R5" | grep -q '"success":true'
run_test "Self JOIN" "0" "$?"

echo ""

# Cleanup
echo -e "${BLUE}Cleaning up test datasets...${NC}"
for ds in j_employees j_departments j_projects; do
    curl -s -X DELETE "$BASE_URL/datasets/$ds" > /dev/null
done
echo "  Done."

echo ""
echo "============================================"
TOTAL=$((PASS + FAIL))
echo -e "  Results: ${GREEN}$PASS passed${NC} / ${RED}$FAIL failed${NC} / $TOTAL total"
echo "============================================"
