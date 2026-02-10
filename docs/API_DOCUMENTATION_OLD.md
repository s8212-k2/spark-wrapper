# REST API Documentation - Java Spark Wrapper

## Base URL
```
http://localhost:8086/api
```

## Authentication
Currently, no authentication is required.

## API Endpoints

### 1. Spark Session Management

#### Get Spark Session Status
- **URL:** `GET /spark/status`
- **Description:** Get current Spark session information
- **Response:**
  ```json
  {
    "success": true,
    "active": true,
    "appName": "Java Spark Wrapper",
    "master": "local[*]",
    "sparkVersion": "3.5.0",
    "applicationId": "local-1770693272361"
  }
  ```

#### Restart Spark Session
- **URL:** `POST /spark/restart`
- **Description:** Restart the Spark session
- **Response:**
  ```json
  {
    "success": true,
    "message": "Spark session restarted successfully"
  }
  ```

### 2. File Operations

#### Upload and Load File
- **URL:** `POST /files/upload`
- **Description:** Upload a file and load it as a dataset
- **Content-Type:** `multipart/form-data`
- **Parameters:**
  - `file` (required): File to upload
  - `datasetName` (required): Name for the dataset
  - `format` (required): File format (csv, json, parquet, orc, text)
- **Example:**
  ```bash
  curl -X POST http://localhost:8086/api/files/upload \
    -F "file=@data.csv" \
    -F "datasetName=mydata" \
    -F "format=csv"
  ```

#### Load File from Path
- **URL:** `POST /files/load`
- **Description:** Load a file from filesystem path
- **Parameters:**
  - `filePath` (required): Absolute path to the file
  - `datasetName` (required): Name for the dataset
  - `format` (required): File format (csv, json, parquet, orc, text)
- **Example:**
  ```bash
  curl -X POST "http://localhost:8086/api/files/load?filePath=/path/to/file.csv&datasetName=employees&format=csv"
  ```
- **Response:**
  ```json
  {
    "success": true,
    "message": "File loaded successfully",
    "datasetName": "employees"
  }
  ```

### 3. Dataset Management

#### List All Datasets
- **URL:** `GET /datasets`
- **Description:** Get list of all loaded datasets
- **Response:**
  ```json
  {
    "success": true,
    "count": 1,
    "datasets": [
      {
        "name": "employees",
        "path": "/path/to/file.csv",
        "format": "csv",
        "rowCount": 10,
        "columnCount": 5,
        "sizeInBytes": 351,
        "loadedAt": "2026-02-09T22:16:47",
        "schema": [
          {
            "name": "id",
            "dataType": "int",
            "nullable": true
          }
        ]
      }
    ]
  }
  ```

#### Get Dataset Info
- **URL:** `GET /datasets/{datasetName}`
- **Description:** Get detailed information about a specific dataset
- **Response:**
  ```json
  {
    "success": true,
    "dataset": { /* DatasetInfo object */ }
  }
  ```

#### Get Dataset Schema
- **URL:** `GET /datasets/{datasetName}/schema`
- **Description:** Get schema of a dataset
- **Response:**
  ```json
  {
    "success": true,
    "datasetName": "employees",
    "schema": [
      {
        "name": "id",
        "dataType": "int",
        "nullable": true
      },
      {
        "name": "name",
        "dataType": "string",
        "nullable": true
      }
    ]
  }
  ```

#### Preview Dataset
- **URL:** `GET /datasets/{datasetName}/preview`
- **Description:** Preview first N rows of a dataset
- **Parameters:**
  - `rows` (optional, default=20): Number of rows to preview
- **Example:**
  ```bash
  curl http://localhost:8086/api/datasets/employees/preview?rows=5
  ```
- **Response:**
  ```json
  {
    "success": true,
    "datasetName": "employees",
    "rowCount": 5,
    "data": [
      {
        "id": 1,
        "name": "John Smith",
        "age": 28,
        "city": "New York",
        "salary": 75000
      }
    ]
  }
  ```

#### Rename Dataset
- **URL:** `PUT /datasets/{oldName}/rename`
- **Description:** Rename a dataset
- **Parameters:**
  - `newName` (required): New name for the dataset
- **Example:**
  ```bash
  curl -X PUT "http://localhost:8086/api/datasets/employees/rename?newName=staff"
  ```

#### Delete Dataset
- **URL:** `DELETE /datasets/{datasetName}`
- **Description:** Remove a dataset from memory
- **Response:**
  ```json
  {
    "success": true,
    "message": "Dataset deleted successfully",
    "datasetName": "employees"
  }
  ```

### 4. Query Execution

#### Execute SQL Query
- **URL:** `POST /queries/execute`
- **Description:** Execute a Spark SQL query
- **Content-Type:** `application/json`
- **Request Body:**
  ```json
  {
    "query": "SELECT * FROM employees WHERE age > 30"
  }
  ```
- **Response:**
  ```json
  {
    "success": true,
    "query": "SELECT * FROM employees WHERE age > 30",
    "rowCount": 7,
    "executionTimeMs": 202,
    "data": [
      {
        "id": 2,
        "name": "Jane Doe",
        "age": 32,
        "city": "Los Angeles",
        "salary": 85000
      }
    ]
  }
  ```

#### Validate Query
- **URL:** `POST /queries/validate`
- **Description:** Validate a SQL query without executing it
- **Content-Type:** `application/json`
- **Request Body:**
  ```json
  {
    "query": "SELECT * FROM employees"
  }
  ```
- **Response:**
  ```json
  {
    "success": true,
    "valid": true,
    "message": "Query is valid"
  }
  ```

#### Get Query History
- **URL:** `GET /queries/history`
- **Description:** Get list of previously executed queries
- **Response:**
  ```json
  {
    "success": true,
    "count": 3,
    "queries": [
      {
        "query": "SELECT * FROM employees LIMIT 3",
        "executedAt": "2026-02-09T22:16:48",
        "success": true,
        "resultCount": 3,
        "executionTime": 202
      }
    ]
  }
  ```

### 5. Data Export

#### Export to CSV
- **URL:** `POST /export/csv`
- **Description:** Execute query and export results to CSV
- **Content-Type:** `application/json`
- **Request Body:**
  ```json
  {
    "query": "SELECT * FROM employees"
  }
  ```
- **Response:** CSV file download
- **Example:**
  ```bash
  curl -X POST http://localhost:8086/api/export/csv \
    -H "Content-Type: application/json" \
    -d '{"query":"SELECT * FROM employees"}' \
    -o results.csv
  ```

#### Export to JSON
- **URL:** `POST /export/json`
- **Description:** Execute query and export results to JSON
- **Content-Type:** `application/json`
- **Request Body:**
  ```json
  {
    "query": "SELECT * FROM employees"
  }
  ```
- **Response:** JSON file download
- **Example:**
  ```bash
  curl -X POST http://localhost:8086/api/export/json \
    -H "Content-Type: application/json" \
    -d '{"query":"SELECT * FROM employees"}' \
    -o results.json
  ```

#### Export to Excel
- **URL:** `POST /export/excel`
- **Description:** Execute query and export results to Excel
- **Content-Type:** `application/json`
- **Request Body:**
  ```json
  {
    "query": "SELECT * FROM employees"
  }
  ```
- **Response:** Excel file download (.xlsx)
- **Example:**
  ```bash
  curl -X POST http://localhost:8086/api/export/excel \
    -H "Content-Type: application/json" \
    -d '{"query":"SELECT * FROM employees"}' \
    -o results.xlsx
  ```

## Error Responses

All endpoints return error responses in the following format:

```json
{
  "success": false,
  "message": "Error description"
}
```

Or for server errors:

```json
{
  "timestamp": "2026-02-10T03:12:59.381+00:00",
  "status": 500,
  "error": "Internal Server Error",
  "path": "/api/endpoint"
}
```

## Query Restrictions

The following SQL operations are not allowed for security:
- `DROP TABLE`
- `DROP DATABASE`
- `TRUNCATE`

## Example Use Cases

### 1. Load Data and Query
```bash
# Load CSV file
curl -X POST "http://localhost:8086/api/files/load?filePath=/data/sales.csv&datasetName=sales&format=csv"

# Query the data
curl -X POST http://localhost:8086/api/queries/execute \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT product, SUM(revenue) FROM sales GROUP BY product"}'
```

### 2. Data Analysis Pipeline
```bash
# Load multiple datasets
curl -X POST "http://localhost:8086/api/files/load?filePath=/data/users.csv&datasetName=users&format=csv"
curl -X POST "http://localhost:8086/api/files/load?filePath=/data/orders.json&datasetName=orders&format=json"

# Join and analyze
curl -X POST http://localhost:8086/api/queries/execute \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT u.name, COUNT(o.id) as order_count FROM users u JOIN orders o ON u.id = o.user_id GROUP BY u.name"}'

# Export results
curl -X POST http://localhost:8086/api/export/excel \
  -H "Content-Type: application/json" \
  -d '{"query":"SELECT * FROM users JOIN orders ON users.id = orders.user_id"}' \
  -o user_orders.xlsx
```

### 3. Dataset Management
```bash
# List all datasets
curl http://localhost:8086/api/datasets

# Get dataset schema
curl http://localhost:8086/api/datasets/sales/schema

# Preview data
curl http://localhost:8086/api/datasets/sales/preview?rows=10

# Rename dataset
curl -X PUT "http://localhost:8086/api/datasets/sales/rename?newName=sales_2026"

# Delete dataset
curl -X DELETE http://localhost:8086/api/datasets/old_data
```

## Testing

Use the provided `test_api.sh` script to run comprehensive API tests:

```bash
chmod +x test_api.sh
./test_api.sh
```

## Notes

- All timestamps are in ISO-8601 format
- File paths must be absolute paths
- Query execution time is returned in milliseconds
- Supported file formats: CSV, JSON, Parquet, ORC, Text
- Maximum query history: 100 entries
