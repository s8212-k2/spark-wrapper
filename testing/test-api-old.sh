#!/bin/bash

# API Test Script for Java Spark Wrapper
BASE_URL="http://localhost:8086/api"

echo "======================================"
echo "Java Spark Wrapper API Test Suite"
echo "======================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Test 1: Check Spark Status
echo -e "${BLUE}Test 1: Checking Spark Session Status${NC}"
curl -s "$BASE_URL/spark/status" | json_pp
echo ""
echo ""

# Test 2: Load Test Data
echo -e "${BLUE}Test 2: Loading test CSV file${NC}"
curl -s -X POST "$BASE_URL/files/load" \
  -F "filePath=/_mydocs/_mydocs/14_small_own_peojects/041_java-spark-wrapper/test-data.csv" \
  -F "datasetName=employees" \
  -F "format=csv" | json_pp
echo ""
echo ""

# Test 3: List All Datasets
echo -e "${BLUE}Test 3: Listing all datasets${NC}"
curl -s "$BASE_URL/datasets" | json_pp
echo ""
echo ""

# Test 4: Get Dataset Info
echo -e "${BLUE}Test 4: Getting dataset info for 'employees'${NC}"
curl -s "$BASE_URL/datasets/employees" | json_pp
echo ""
echo ""

# Test 5: Get Dataset Schema
echo -e "${BLUE}Test 5: Getting schema for 'employees' dataset${NC}"
curl -s "$BASE_URL/datasets/employees/schema" | json_pp
echo ""
echo ""

# Test 6: Preview Dataset
echo -e "${BLUE}Test 6: Previewing first 5 rows of 'employees' dataset${NC}"
curl -s "$BASE_URL/datasets/employees/preview?rows=5" | json_pp
echo ""
echo ""

# Test 7: Execute Simple SELECT Query
echo -e "${BLUE}Test 7: Executing simple SELECT query${NC}"
curl -s -X POST "$BASE_URL/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT * FROM employees LIMIT 3"}' | json_pp
echo ""
echo ""

# Test 8: Execute Aggregation Query
echo -e "${BLUE}Test 8: Executing aggregation query (average salary by city)${NC}"
curl -s -X POST "$BASE_URL/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT city, AVG(salary) as avg_salary, COUNT(*) as emp_count FROM employees GROUP BY city ORDER BY avg_salary DESC"}' | json_pp
echo ""
echo ""

# Test 9: Validate Query
echo -e "${BLUE}Test 9: Validating a safe query${NC}"
curl -s -X POST "$BASE_URL/queries/validate" \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT name, age FROM employees WHERE age > 30"}' | json_pp
echo ""
echo ""

# Test 10: Validate Dangerous Query
echo -e "${BLUE}Test 10: Validating a dangerous query (should fail)${NC}"
curl -s -X POST "$BASE_URL/queries/validate" \
  -H "Content-Type: application/json" \
  -d '{"query":"DROP TABLE employees"}' | json_pp
echo ""
echo ""

# Test 11: Execute Filter Query
echo -e "${BLUE}Test 11: Filtering employees by age > 35${NC}"
curl -s -X POST "$BASE_URL/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT name, age, city, salary FROM employees WHERE age > 35 ORDER BY salary DESC"}' | json_pp
echo ""
echo ""

# Test 12: Get Query History
echo -e "${BLUE}Test 12: Getting query history${NC}"
curl -s "$BASE_URL/queries/history" | json_pp
echo ""
echo ""

# Test 13: Export to CSV
echo -e "${BLUE}Test 13: Exporting query results to CSV${NC}"
curl -s -X POST "$BASE_URL/export/csv" \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT * FROM employees LIMIT 5"}' \
  -o export_test.csv
echo "CSV file saved as export_test.csv"
ls -lh export_test.csv
head export_test.csv
echo ""
echo ""

# Test 14: Export to JSON
echo -e "${BLUE}Test 14: Exporting query results to JSON${NC}"
curl -s -X POST "$BASE_URL/export/json" \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT name, city, salary FROM employees WHERE city='New York'"}' \
  -o export_test.json
echo "JSON file saved as export_test.json"
ls -lh export_test.json
head export_test.json
echo ""
echo ""

# Test 15: Rename Dataset
echo -e "${BLUE}Test 15: Renaming dataset${NC}"
curl -s -X PUT "$BASE_URL/datasets/employees/rename?newName=staff" | json_pp
echo ""
echo ""

# Test 16: Verify Renamed Dataset
echo -e "${BLUE}Test 16: Verifying renamed dataset${NC}"
curl -s "$BASE_URL/datasets" | json_pp
echo ""
echo ""

# Test 17: Query with Renamed Dataset
echo -e "${BLUE}Test 17: Querying renamed dataset${NC}"
curl -s -X POST "$BASE_URL/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT COUNT(*) as total_employees FROM staff"}' | json_pp
echo ""
echo ""

# Test 18: Delete Dataset
echo -e "${BLUE}Test 18: Deleting dataset${NC}"
curl -s -X DELETE "$BASE_URL/datasets/staff" | json_pp
echo ""
echo ""

# Test 19: Verify Deletion
echo -e "${BLUE}Test 19: Verifying dataset deletion${NC}"
curl -s "$BASE_URL/datasets" | json_pp
echo ""
echo ""

echo -e "${GREEN}======================================"
echo "All API tests completed!"
echo "======================================${NC}"
