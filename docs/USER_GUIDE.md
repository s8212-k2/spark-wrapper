# User Guide

## Getting Started

### First Launch
1. Run `./scripts/setup.sh` (first time only)
2. Run `./bin/start.sh`
3. Open http://localhost:8086

### Navigation
The sidebar has 6 sections:
- **Dashboard** — System status overview
- **Load Data** — Upload or load files
- **Datasets** — Manage loaded data
- **Query** — Write and run SQL
- **Console** — Interactive Spark terminal
- **Visualize** — Charts and statistics

---

## Loading Data

### Upload from Your Computer
1. Go to **Load Data**
2. Drag & drop a file or click to browse
3. Select format (CSV, JSON, Parquet, ORC, Text)
4. Optionally enter a dataset name
5. Click **Load**

### Load from Server Path
1. Go to **Load Data**
2. Enter full file path in the text field
3. Select format and dataset name
4. Click **Load File**

### Supported Formats
| Format | Extension | Features |
|--------|-----------|----------|
| CSV | .csv | Auto header detection, schema inference |
| JSON | .json | Multiline support |
| Parquet | .parquet | Columnar, compressed |
| ORC | .orc | Columnar, compressed |
| Text | .txt | Single column (value) |

---

## Managing Datasets

### View Datasets
Go to **Datasets** to see all loaded data with:
- Dataset name
- Row count
- Column count
- File source

### Available Actions
- **View Details** — See column names and data types
- **Preview Data** — Browse first 100 rows in a grid
- **Rename** — Change dataset name
- **Delete** — Remove from memory

---

## Writing Queries

### SQL Editor
1. Go to **Query**
2. Type SQL in the editor
3. Press **Ctrl+Enter** or click **Execute**
4. Results appear in the grid below

### Templates
Use the template dropdown for common patterns:
- SELECT all columns
- GROUP BY aggregation
- JOIN two tables
- WHERE filter

### Export Results
After running a query, click:
- **CSV** — Download as CSV file
- **JSON** — Download as JSON file
- **Excel** — Download as XLSX file

### Query History
- Previously run queries appear in the history panel
- Click any query to load it into the editor

---

## Interactive Console

### Usage
1. Go to **Console**
2. Type Spark SQL commands
3. Press **Ctrl+Enter** to execute

### Supported Commands
```sql
-- Show all tables/datasets
SHOW TABLES

-- Describe a table
DESCRIBE employees

-- SQL queries
SELECT * FROM employees WHERE salary > 60000

-- Create views
CREATE TEMP VIEW high_earners AS
SELECT * FROM employees WHERE salary > 80000

-- Show databases
SHOW DATABASES
```

### Keyboard Shortcuts
| Shortcut | Action |
|----------|--------|
| Ctrl+Enter | Execute command |
| Ctrl+↑ | Previous command |
| Ctrl+↓ | Next command |

---

## Visualization

### Creating Charts
1. Go to **Visualize**
2. Select a dataset from the dropdown
3. Choose chart type
4. Optionally enter a custom SQL query
5. Click **Generate Visualization**

### Chart Types
| Type | Best For |
|------|----------|
| Bar Chart | Comparing categories |
| Line Chart | Trends over time |
| Pie Chart | Distribution/proportions |
| Statistics | Data profiling |

### Tips
- Use GROUP BY queries for meaningful charts
- Bar charts work best with 5-15 categories
- Statistics summary shows min/max/avg for all numeric columns

---

## REST API

The application also provides a full REST API for programmatic access. See [API_REFERENCE.md](API_REFERENCE.md) for details.

Quick example:
```bash
# Upload a file
curl -X POST http://localhost:8086/api/files/upload \
  -F "file=@data.csv" -F "format=csv"

# Run a query
curl -X POST http://localhost:8086/api/queries/execute \
  -H "Content-Type: application/json" \
  -d '{"sql":"SELECT * FROM data LIMIT 10"}'
```

---

## Tips & Tricks

1. **Auto-naming**: If you don't specify a dataset name, it's generated from the filename
2. **Multiple datasets**: Load as many files as you need — they all stay in memory
3. **JOIN data**: Use SQL JOINs across any loaded datasets
4. **Large files**: Spark handles files up to 10GB efficiently
5. **Keyboard shortcuts**: Ctrl+Enter runs queries without clicking buttons
