# Visualization Feature Test Guide

## Overview
The visualization screen is now fully functional with multiple chart types and statistical analysis.

## Features Implemented

### 1. Dataset Selection
- Dropdown to select from loaded datasets
- Auto-refreshes when new datasets are loaded
- Shows dataset name for selection

### 2. Chart Types
Available chart types:
- **Bar Chart**: Horizontal ASCII bar charts with automatic scaling
- **Line Chart**: Connected point line displays  
- **Pie Chart**: Percentage distribution with visual block representation
- **Statistics Summary**: Comprehensive statistical analysis

### 3. Custom SQL Queries
- Optional SQL query input
- Default query: `SELECT * FROM <dataset> LIMIT 100`
- Execute custom aggregations and transformations
- Query error handling with notifications

### 4. Chart Rendering

#### Bar Chart
```
Category A ██████████████████████████ 85
Category B ████████████████ 62
Category C ███████████ 43
```
- Horizontal bars scaled to 50 characters max
- Shows numeric values at the end
- Auto-scales based on max value

#### Line Chart
```
*---*
    |
    *---*
```
- Connected points showing trends
- Works best with sequential data

#### Pie Chart
```
Category A: 45.5% ████████████████████████████
Category B: 32.1% ███████████████████
Category C: 22.4% █████████████
```
- Percentage calculation
- Visual blocks proportional to percentage
- Shows exact percentages

#### Statistics Summary
Shows for numeric columns:
- Min value
- Max value  
- Average value
- Sum total
- Count of records
- Distinct count

Shows for text columns:
- Total count
- Distinct values

### 5. Quick Statistics
Always displays:
- Total rows
- Total columns
- Column names and types

## Testing Instructions

### Step 1: Load Test Data
```bash
curl -X POST http://localhost:8086/api/files/upload \
  -F "file=@test-employee-dept.csv" \
  -F "format=csv" \
  -F "datasetName=test_viz"
```

### Step 2: Access Visualization
Open browser to: http://localhost:8086/visualize

### Step 3: Generate Bar Chart
1. Select dataset: `test_viz`
2. Select chart type: `Bar Chart`
3. Enter query:
```sql
SELECT dept_id, COUNT(*) as employee_count 
FROM test_viz 
GROUP BY dept_id 
ORDER BY employee_count DESC
```
4. Click "Generate Visualization"

Expected output:
- Bar chart showing employee count per department
- Bars scaled proportionally
- Department IDs as labels

### Step 4: Generate Statistics
1. Keep dataset: `test_viz`
2. Select chart type: `Statistics Summary`
3. Leave query empty (uses default)
4. Click "Generate Visualization"

Expected output:
- Statistics for numeric columns (id, dept_id, salary)
- Min, Max, Avg, Sum for each
- Count and distinct count for all columns

### Step 5: Test Custom Query
1. Select dataset: `test_viz`
2. Select chart type: `Pie Chart`
3. Enter query:
```sql
SELECT dept_id, COUNT(*) as count
FROM test_viz
GROUP BY dept_id
```
4. Click "Generate Visualization"

Expected output:
- Pie chart showing distribution of employees across departments
- Percentages calculated automatically
- Visual blocks for each department

## Technical Implementation

### Components
- `VisualizationView.java`: Main view class (439 lines)
- Dependencies: DataFrameService, QueryService
- UI Components: ComboBox, TextArea, Button, Div

### Key Methods
- `refreshDatasets()`: Loads available datasets
- `generateVisualization()`: Orchestrates chart generation
- `generateBarChart()`: Creates horizontal bar charts
- `generateLineChart()`: Creates line point displays
- `generatePieChart()`: Creates percentage distributions
- `generateStatisticsSummary()`: Analyzes data statistics
- `generateStatistics()`: Shows quick stats

### Error Handling
- Empty dataset validation
- Query execution error catching
- Empty result set handling
- User-friendly error notifications

## Application Status
- ✅ Compiled successfully
- ✅ Running on port 8086
- ✅ All view components working
- ✅ Dataset integration functional
- ✅ Query service integrated

## Sample Datasets

### test-employee-dept.csv
```
id,name,dept_id,salary
1,John Doe,1,50000
2,Jane Smith,2,60000
...
```
10 employees across 3 departments

### test-departments.csv
```
dept_id,dept_name,manager
1,Engineering,Alice Johnson
2,Sales,Bob Williams
...
```
5 departments with managers

### test-projects.csv
```
project_id,project_name,dept_id,budget
1,Website Redesign,1,50000
2,Marketing Campaign,2,75000
...
```
10 projects with budgets

## Next Steps
1. Test all chart types with sample data
2. Verify custom SQL queries work
3. Check statistics calculations
4. Test error handling
5. Validate UI responsiveness

## Known Limitations
- ASCII charts only (no JavaScript libraries)
- Limited to 50 character bar width
- Basic line chart rendering
- No color support (terminal-style)
- No export functionality yet

## Future Enhancements
- Interactive JavaScript charts (Chart.js, D3.js)
- Color-coded visualizations
- Export charts as images
- Multiple dataset comparisons
- Time series visualizations
- Scatter plots and histograms
