#!/bin/bash

# Multi-File JOIN Testing Script
# Java Spark Wrapper Application
# Date: February 9, 2026

BASE_URL="http://localhost:8086"
DATA_DIR="/_mydocs/_mydocs/14_small_own_peojects/041_java-spark-wrapper"

echo "===================================="
echo "Multi-File JOIN Testing Script"
echo "===================================="
echo ""

# Load all datasets
echo "Loading datasets..."
echo ""

echo "1. Loading employees..."
curl -s -X POST "${BASE_URL}/api/files/load?filePath=${DATA_DIR}/test-employee-dept.csv&datasetName=employees&format=csv" | json_pp
echo ""

echo "2. Loading departments..."
curl -s -X POST "${BASE_URL}/api/files/load?filePath=${DATA_DIR}/test-departments.csv&datasetName=departments&format=csv" | json_pp
echo ""

echo "3. Loading projects..."
curl -s -X POST "${BASE_URL}/api/files/load?filePath=${DATA_DIR}/test-projects.csv&datasetName=projects&format=csv" | json_pp
echo ""

# List datasets
echo "===================================="
echo "Loaded Datasets"
echo "===================================="
curl -s "${BASE_URL}/api/datasets" | json_pp
echo ""

# Test 1: Simple INNER JOIN
echo "===================================="
echo "Test 1: INNER JOIN - Employees & Departments"
echo "===================================="
curl -s -X POST "${BASE_URL}/api/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "SELECT e.name, e.salary, d.dept_name, d.location FROM employees e INNER JOIN departments d ON e.dept_id = d.dept_id ORDER BY e.salary DESC LIMIT 5"
  }' | json_pp
echo ""

# Test 2: LEFT JOIN
echo "===================================="
echo "Test 2: LEFT JOIN - Projects & Employees"
echo "===================================="
curl -s -X POST "${BASE_URL}/api/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "SELECT p.project_name, p.budget, e.name as lead, p.status FROM projects p LEFT JOIN employees e ON p.employee_id = e.id ORDER BY p.budget DESC"
  }' | json_pp
echo ""

# Test 3: Three-Way JOIN
echo "===================================="
echo "Test 3: Three-Way JOIN"
echo "===================================="
curl -s -X POST "${BASE_URL}/api/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "SELECT e.name, d.dept_name, p.project_name, p.budget FROM employees e INNER JOIN departments d ON e.dept_id = d.dept_id INNER JOIN projects p ON e.id = p.employee_id ORDER BY p.budget DESC LIMIT 5"
  }' | json_pp
echo ""

# Test 4: Aggregate JOIN
echo "===================================="
echo "Test 4: Aggregate JOIN - Department Stats"
echo "===================================="
curl -s -X POST "${BASE_URL}/api/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "SELECT d.dept_name, COUNT(DISTINCT e.id) as employees, COUNT(p.project_id) as projects, SUM(p.budget) as total_budget FROM departments d LEFT JOIN employees e ON d.dept_id = e.dept_id LEFT JOIN projects p ON e.id = p.employee_id GROUP BY d.dept_name ORDER BY total_budget DESC"
  }' | json_pp
echo ""

# Test 5: Complex WHERE with JOIN
echo "===================================="
echo "Test 5: Complex JOIN with WHERE"
echo "===================================="
curl -s -X POST "${BASE_URL}/api/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "SELECT p.project_name, e.name, d.dept_name, p.budget, p.status FROM projects p INNER JOIN employees e ON p.employee_id = e.id INNER JOIN departments d ON e.dept_id = d.dept_id WHERE p.budget > 200000 AND p.status = '\''Active'\'' ORDER BY p.budget DESC"
  }' | json_pp
echo ""

# Test 6: Self-JOIN
echo "===================================="
echo "Test 6: Self-JOIN - Managers & Teams"
echo "===================================="
curl -s -X POST "${BASE_URL}/api/queries/execute" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "SELECT d.dept_name, m.name as manager, e.name as employee, e.salary FROM departments d INNER JOIN employees m ON d.manager_id = m.id INNER JOIN employees e ON d.dept_id = e.dept_id WHERE e.id != m.id ORDER BY d.dept_name, e.name"
  }' | json_pp
echo ""

echo "===================================="
echo "All JOIN tests completed!"
echo "===================================="
