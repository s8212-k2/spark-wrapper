# API Documentation

## Base URL
```
http://localhost:8086/api
```

## Endpoints

### 1. Spark Session Management

#### GET /api/spark/status
Returns Spark session status.

**Response:**
```json
{
    "active": true,
    "appName": "Java Spark Wrapper",
    "master": "local[*]",
    "version": "3.5.0",
    "applicationId": "local-xxx"
}
```

#### POST /api/spark/restart
Restarts the Spark session.

---

### 2. File Operations

#### POST /api/files/upload
Upload and load a file into Spark.

**Parameters (multipart/form-data):**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| file | File | Yes | The file to upload |
| format | String | Yes | File format: csv, json, parquet, orc, text |
| datasetName | String | No | Name for the dataset (auto-generated from filename if omitted) |

**Example:**
```bash
curl -X POST http://localhost:8086/api/files/upload \
  -F "file=@data.csv" \
  -F "format=csv" \
  -F "datasetName=my_data"
```

#### POST /api/files/load
Load a file from server filesystem.

**Parameters (form-data):**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| filePath | String | Yes | Absolute path to file on server |
| format | String | Yes | File format |
| datasetName | String | No | Name for the dataset |

---

### 3. Dataset Operations

#### GET /api/datasets
List all loaded datasets.

**Response:**
```json
{
    "count": 2,
    "datasets": [
        {
            "name": "employees",
            "rowCount": 100,
            "columnCount": 5,
            "columns": [...]
        }
    ]
}
```

#### GET /api/datasets/{name}
Get dataset metadata.

#### GET /api/datasets/{name}/schema
Get column schema (names and types).

#### GET /api/datasets/{name}/preview?rows=20
Preview first N rows (default: 20).

#### PUT /api/datasets/{oldName}/rename?newName=newName
Rename a dataset.

#### DELETE /api/datasets/{name}
Remove dataset from memory.

---

### 4. Query Operations

#### POST /api/queries/execute
Execute a Spark SQL query.

**Request Body:**
```json
{
    "sql": "SELECT * FROM employees WHERE salary > 50000"
}
```

**Response:**
```json
{
    "success": true,
    "data": [...],
    "columns": ["id", "name", "salary"],
    "rowCount": 15,
    "executionTime": 234
}
```

#### POST /api/queries/validate
Validate a query without executing.

#### GET /api/queries/history
Get query execution history.

---

### 5. Export Operations

#### POST /api/export/csv
Execute query and download results as CSV.

**Request Body:**
```json
{
    "sql": "SELECT * FROM employees",
    "filename": "export_employees"
}
```

#### POST /api/export/json
Execute query and download results as JSON.

#### POST /api/export/excel
Execute query and download results as XLSX.

---

## Error Responses

All error responses follow this format:
```json
{
    "success": false,
    "error": "Error description message"
}
```

## Common SQL Examples

```sql
-- Basic select
SELECT * FROM dataset_name LIMIT 100

-- Filter
SELECT * FROM employees WHERE salary > 60000 AND city = 'New York'

-- Aggregation
SELECT department, COUNT(*) as cnt, AVG(salary) as avg_sal
FROM employees GROUP BY department ORDER BY avg_sal DESC

-- JOIN
SELECT e.name, d.dept_name
FROM employees e JOIN departments d ON e.dept_id = d.dept_id

-- Subquery
SELECT * FROM employees
WHERE salary > (SELECT AVG(salary) FROM employees)
```
