# Spark Console - User Guide

## Overview
The Spark Console provides an interactive command-line interface within the web browser. Execute Spark SQL commands, manipulate DataFrames, create views, and explore data - just like using the Spark shell.

## Access
Navigate to: **http://localhost:8086/console**

Or click **"Console"** from the navigation menu.

## Features

### 🎯 Command Execution
- **Ctrl+Enter** - Execute command
- **Ctrl+Up/Down** - Navigate command history
- Terminal-style output with syntax highlighting
- Real-time execution time display

### 📝 Command Types

#### 1. SQL Queries
```sql
SELECT * FROM employees WHERE salary > 80000
SELECT dept, AVG(salary) as avg_sal FROM employees GROUP BY dept
SELECT COUNT(*) as total FROM employees
```

#### 2. Show Tables
```sql
SHOW TABLES
```
Lists all available datasets/tables in the Spark session.

#### 3. Describe Table
```sql
DESCRIBE employees
DESCRIBE test_employee_dept
```
Shows the schema (columns and data types) of a table.

#### 4. Create Temporary Views
```sql
CREATE TEMP VIEW high_earners AS 
SELECT * FROM employees WHERE salary > 100000

CREATE OR REPLACE TEMP VIEW dept_summary AS
SELECT dept, COUNT(*) as count, AVG(salary) as avg_salary
FROM employees 
GROUP BY dept
```

#### 5. Complex Queries
```sql
-- Joins
SELECT e.name, e.salary, d.dept_name 
FROM test_employee_dept e 
JOIN test_departments d ON e.dept_id = d.dept_id

-- Aggregations with HAVING
SELECT city, AVG(salary) as avg_salary, COUNT(*) as count
FROM test_employee_dept
GROUP BY city
HAVING COUNT(*) > 1
ORDER BY avg_salary DESC

-- Subqueries
SELECT * FROM test_employee_dept
WHERE salary > (SELECT AVG(salary) FROM test_employee_dept)

-- Window Functions
SELECT name, salary,
       RANK() OVER (ORDER BY salary DESC) as salary_rank
FROM test_employee_dept
```

## Quick Start

### Step 1: Load Data
Use the "Load Data" page to upload or load files into Spark.

### Step 2: Verify Tables
```sql
SHOW TABLES
```

### Step 3: Explore Data
```sql
DESCRIBE your_table_name
SELECT * FROM your_table_name LIMIT 10
```

### Step 4: Query & Analyze
Write and execute your queries!

## Command Templates

The console includes pre-built templates:
- **SQL Query** - Basic SELECT statement
- **DataFrame Operation** - DataFrame commands (future feature)
- **Create View** - Template for creating views
- **Show Tables** - List all tables
- **Describe Table** - Show table schema

Select a template from the dropdown to auto-populate the command area.

## Output Format

Results are displayed in a formatted table:
```
+------------+----------+------------+
| name       | age      | salary     |
+============+==========+============+
| John Doe   | 35       | 75000      |
| Jane Smith | 28       | 68000      |
+------------+----------+------------+
2 row(s) returned
Time taken: 245 ms
```

## Tips & Best Practices

### Performance
- Use `LIMIT` clause for large datasets to avoid long wait times
- Create temporary views for frequently used queries
- Column width is auto-adjusted (max 30 characters)

### Data Exploration
1. Start with `SHOW TABLES` to see available datasets
2. Use `DESCRIBE table` to understand structure
3. Run `SELECT * FROM table LIMIT 10` to see sample data
4. Build complex queries incrementally

### Error Handling
- Errors are displayed in red with descriptive messages
- Check table names are correct (case-sensitive)
- Verify column names match the schema
- Use backticks for names with special characters: `` `my-table` ``

## Examples

### Example 1: Basic Query
```sql
SELECT * FROM test_employee_dept LIMIT 5
```

### Example 2: Aggregation
```sql
SELECT 
    dept_id,
    COUNT(*) as employee_count,
    AVG(salary) as avg_salary,
    MAX(salary) as max_salary
FROM test_employee_dept
GROUP BY dept_id
ORDER BY avg_salary DESC
```

### Example 3: Create and Query View
```sql
-- Step 1: Create view
CREATE TEMP VIEW senior_employees AS
SELECT * FROM test_employee_dept WHERE age >= 40

-- Step 2: Query the view
SELECT name, age, salary FROM senior_employees ORDER BY salary DESC
```

### Example 4: Complex Analysis
```sql
SELECT 
    city,
    COUNT(*) as employees,
    ROUND(AVG(salary), 2) as avg_salary,
    CASE 
        WHEN AVG(salary) > 80000 THEN 'High'
        WHEN AVG(salary) > 60000 THEN 'Medium'
        ELSE 'Low'
    END as salary_category
FROM test_employee_dept
GROUP BY city
HAVING COUNT(*) >= 1
ORDER BY avg_salary DESC
```

## Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| Ctrl+Enter | Execute command |
| Ctrl+↑ | Previous command in history |
| Ctrl+↓ | Next command in history |
| Clear Output button | Clear console output |
| Examples button | Show command examples |

## Supported SQL Features

✅ SELECT, FROM, WHERE, GROUP BY, HAVING, ORDER BY, LIMIT
✅ JOINs (INNER, LEFT, RIGHT, FULL)
✅ Aggregations (COUNT, SUM, AVG, MAX, MIN)
✅ Window Functions (RANK, ROW_NUMBER, etc.)
✅ Subqueries
✅ CASE statements
✅ Temporary views (CREATE TEMP VIEW)
✅ SHOW TABLES, DESCRIBE
✅ UNION, INTERSECT, EXCEPT
✅ Common Table Expressions (WITH clause)

## Limitations

- Maximum 100 rows displayed (full dataset processed)
- Column width limited to 30 characters in display
- DataFrame API operations require SQL translation
- Long-running queries may timeout

## Troubleshooting

### "Table not found" Error
- Verify table name with `SHOW TABLES`
- Check if data was loaded successfully
- Table names are case-sensitive

### "Column does not exist" Error
- Use `DESCRIBE table_name` to see available columns
- Check for typos in column names

### Slow Queries
- Add `LIMIT` clause to restrict result size
- Check if dataset is very large
- Consider creating filtered views for subsets

## Integration

The console works seamlessly with:
- **Load Data** page - Upload/load files
- **Datasets** page - View loaded datasets
- **Query** page - Alternative query interface
- **REST API** - All tables accessible via API

## Future Enhancements

🔮 Planned features:
- DataFrame API support (Python/Scala-style)
- Query auto-completion
- Syntax highlighting in input
- Export query results
- Save query history
- Multi-line query formatting
- Query execution plans

---

**Version:** 1.0.0  
**Last Updated:** February 10, 2026
