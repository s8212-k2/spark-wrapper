# Architecture Overview

## High-Level Architecture

```
┌─────────────────────────────────────────────────────┐
│                    Client Layer                      │
│  ┌─────────────┐  ┌─────────┐  ┌────────────────┐  │
│  │ Vaadin UI   │  │ REST API│  │ cURL/Postman   │  │
│  │ (Browser)   │  │ Clients │  │ Scripts        │  │
│  └──────┬──────┘  └────┬────┘  └───────┬────────┘  │
└─────────┼──────────────┼───────────────┼────────────┘
          │              │               │
┌─────────▼──────────────▼───────────────▼────────────┐
│                 Presentation Layer                    │
│  ┌──────────────────┐  ┌─────────────────────────┐  │
│  │   Vaadin Views   │  │    REST Controllers     │  │
│  │ - DashboardView  │  │ - SparkController       │  │
│  │ - FileUploadView │  │ - FileController        │  │
│  │ - DatasetMgmtView│  │ - DatasetController     │  │
│  │ - QueryView      │  │ - QueryController       │  │
│  │ - ConsoleView    │  │ - ExportController      │  │
│  │ - VisualizationV │  │                         │  │
│  └────────┬─────────┘  └────────────┬────────────┘  │
└───────────┼─────────────────────────┼───────────────┘
            │                         │
┌───────────▼─────────────────────────▼───────────────┐
│                  Service Layer                       │
│  ┌───────────────┐  ┌──────────────┐  ┌──────────┐ │
│  │DataFrameService│  │ QueryService │  │ExportSvc │ │
│  │ - loadFile()   │  │ - execute()  │  │ - csv()  │ │
│  │ - getPreview() │  │ - validate() │  │ - json() │ │
│  │ - getSchema()  │  │ - history()  │  │ - excel()│ │
│  └───────┬───────┘  └──────┬───────┘  └──────────┘ │
│  ┌───────┴───────┐  ┌──────┴───────┐  ┌──────────┐ │
│  │  FileService   │  │ConsoleSvc   │  │Validation│ │
│  │ - upload()     │  │ - execute() │  │ - paths   │ │
│  │ - list()       │  │ - format()  │  │ - names   │ │
│  └───────────────┘  └─────────────┘  │ - queries │ │
│                                       └──────────┘ │
└──────────────────────────┬──────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────┐
│                 Data Access Layer                     │
│  ┌────────────────────┐  ┌────────────────────────┐ │
│  │ SparkSessionManager│  │     SparkConfig        │ │
│  │ - init()           │  │ - master, memory       │ │
│  │ - getSession()     │  │ - warehouse dir        │ │
│  │ - shutdown()       │  │ - upload settings      │ │
│  │ - restart()        │  │                        │ │
│  └────────┬───────────┘  └────────────────────────┘ │
└───────────┼─────────────────────────────────────────┘
            │
┌───────────▼─────────────────────────────────────────┐
│              Apache Spark Engine                     │
│  ┌─────────────┐  ┌────────────┐  ┌─────────────┐  │
│  │ SparkSession │  │ DataFrames │  │ Spark SQL   │  │
│  │ (local[*])   │  │ (cached)   │  │ (temp views)│  │
│  └─────────────┘  └────────────┘  └─────────────┘  │
└─────────────────────────────────────────────────────┘
```

## Package Structure

```
com.sparkwrapper/
├── SparkWrapperApplication.java    # Spring Boot entry point
├── api/                            # REST Controllers
│   ├── SparkController.java        #   Spark session management
│   ├── FileController.java         #   File upload/load
│   ├── DatasetController.java      #   Dataset CRUD
│   ├── QueryController.java        #   SQL execution
│   └── ExportController.java       #   Data export
├── config/                         # Configuration
│   └── SparkConfig.java            #   Spark & app config beans
├── exception/                      # Custom exceptions
├── model/                          # Data models
│   ├── DatasetInfo.java            #   Dataset metadata
│   └── QueryHistory.java           #   Query history entry
├── service/                        # Business logic
│   ├── SparkSessionManager.java    #   Spark lifecycle
│   ├── DataFrameService.java       #   DataFrame operations
│   ├── QueryService.java           #   SQL execution
│   ├── FileService.java            #   File handling
│   ├── ExportService.java          #   Export to CSV/JSON/Excel
│   └── SparkConsoleService.java    #   Interactive console
├── ui/                             # Vaadin UI
│   ├── MainLayout.java             #   App shell & navigation
│   └── views/
│       ├── DashboardView.java      #   Home / status
│       ├── FileUploadView.java     #   File loading
│       ├── DatasetManagementView.java  # Dataset grid
│       ├── QueryView.java          #   SQL editor
│       ├── SparkConsoleView.java   #   Interactive console
│       └── VisualizationView.java  #   Charts & stats
└── util/                           # Utilities
    └── ValidationUtil.java         #   Input validation
```

## Data Flow

### File Upload → Query → Export

```
User uploads CSV
    ↓
FileService.saveUploadedFile()
    ↓
DataFrameService.loadFile()
    ↓
Spark reads file → DataFrame created → cached in memory
    ↓
createOrReplaceTempView("dataset_name")
    ↓
User writes SQL query
    ↓
QueryService.executeQuery()
    ↓
spark.sql("SELECT ...") → DataFrame result
    ↓
Convert to List<Map<String, Object>>
    ↓
Display in Vaadin Grid / Return via REST API
    ↓
ExportService.exportToCsv() / exportToJson() / exportToExcel()
```

## Technology Decisions

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Framework | Spring Boot 3.2 | Production-ready, dependency injection, REST support |
| UI | Vaadin 24 | Server-side Java UI, no separate frontend needed |
| Data Engine | Spark 3.5 | Powerful SQL, handles large files, in-memory processing |
| Build | Maven | Mature ecosystem, dependency management |
| Java | 21 LTS | Latest LTS, modern language features |
| Export | Apache POI | Industry standard for Excel generation |
| Serialization | Jackson 2.15 | Spark-compatible version for JSON |
