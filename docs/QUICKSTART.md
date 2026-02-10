# Quick Start Guide

## Getting Started in 5 Minutes

### Step 1: Build and Run
```bash
mvn clean install
mvn spring-boot:run
```

### Step 2: Access Application
Open browser: `http://localhost:8080`

### Step 3: Load Sample Data

Create a sample CSV file (`sample.csv`):
```csv
name,age,department,salary
John,30,Engineering,75000
Jane,25,Marketing,65000
Bob,35,Engineering,85000
Alice,28,Sales,70000
```

### Step 4: Load Data
1. Go to "Load Data" tab
2. Enter file path: `/path/to/sample.csv`
3. Select format: `csv`
4. Enter dataset name: `employees`
5. Click "Load Data"

### Step 5: Run Query
1. Go to "Query" tab
2. Enter query:
   ```sql
   SELECT department, COUNT(*) as count, AVG(salary) as avg_salary
   FROM employees
   GROUP BY department
   ```
3. Click "Execute Query"

### Step 6: Export Results
Click "Export CSV" to save results.

## Common Commands

### Build
```bash
mvn clean package
```

### Run
```bash
mvn spring-boot:run
```

### Test
```bash
mvn test
```

### Production Build
```bash
mvn clean package -Pproduction
java -jar target/java-spark-wrapper-1.0.0-SNAPSHOT.jar
```

## Troubleshooting

**Port Already in Use**
```bash
# Change port in application.properties
server.port=8081
```

**Memory Issues**
```bash
# Increase memory
export MAVEN_OPTS="-Xmx4g"
```

**Spark Won't Start**
- Check Java version: `java -version` (should be 11+)
- Check available memory
- Stop other Spark instances

## Next Steps

- Load your own data files
- Explore query templates
- View dataset schemas
- Export analysis results
