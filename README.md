# Java Spark Wrapper

A web-based Apache Spark data processing application built with Java 21, Spring Boot, and Vaadin.

## Features

- **Apache Spark Integration** — Seamless Spark 3.5 with managed lifecycle
- **File Loading** — CSV, JSON, Parquet, ORC, Text (upload or server path)
- **Dataset Management** — Load, preview, rename, delete datasets
- **SQL Query Editor** — Execute Spark SQL with templates and history
- **Interactive Console** — Terminal-style Spark SQL shell in browser
- **Data Visualization** — Bar, line, pie charts and statistics
- **Data Export** — CSV, JSON, Excel (XLSX)
- **REST API** — 14+ endpoints for programmatic access
- **Responsive UI** — Modern Vaadin interface with keyboard shortcuts

## Tech Stack

| Component | Version |
|-----------|---------|
| Java | 21 LTS |
| Spring Boot | 3.2.0 |
| Vaadin | 24.3.0 |
| Apache Spark | 3.5.0 |
| Apache POI | 5.2.5 |
| Maven | 3.6+ |

## Quick Start

```bash
# First-time setup
./scripts/setup.sh

# Start
./bin/start.sh

# Open browser
http://localhost:8086
```

### Manual Start
```bash
mvn clean compile -DskipTests
mvn spring-boot:run
```

-- Join datasets
SELECT a.*, b.department_name
FROM employees a
JOIN departments b ON a.dept_id = b.id

-- Limit results
SELECT * FROM my_dataset LIMIT 100
```

## Project Structure

```
java-spark-wrapper/
├── bin/                    # Application lifecycle scripts
│   ├── start.sh            #   Start application
│   ├── stop.sh             #   Stop application
│   ├── restart.sh          #   Restart application
│   ├── status.sh           #   Check status
│   └── build.sh            #   Build project
├── config/                 # Configuration templates
│   ├── application.env     #   Default env variables
│   ├── application-prod.env        # Production env
│   ├── application-prod.properties # Production Spring config
│   └── logback-prod.xml    #   Production logging
├── docs/                   # Documentation
│   ├── API_REFERENCE.md    #   REST API reference
│   ├── ARCHITECTURE.md     #   System architecture
│   ├── USER_GUIDE.md       #   End-user guide
│   └── DEVELOPMENT.md      #   Developer guide
├── scripts/                # Utility scripts
│   ├── setup.sh            #   First-time setup
│   ├── cleanup.sh          #   Clean temp files
│   ├── health-check.sh     #   Health check
│   └── backup.sh           #   Backup data
├── testing/                # Test resources
│   ├── data/               #   Sample CSV/JSON files
│   ├── test-api.sh         #   API test suite
│   ├── test-joins.sh       #   JOIN test suite
│   └── test-smoke.sh       #   Quick smoke test
├── docker/                 # Docker configuration
│   ├── Dockerfile          #   Multi-stage build
│   ├── docker-compose.yml  #   Compose setup
│   └── .dockerignore       #   Docker ignore
├── src/                    # Application source
│   ├── main/java/com/sparkwrapper/
│   │   ├── api/            #     REST controllers (5)
│   │   ├── config/         #     Spring configuration
│   │   ├── model/          #     Data models
│   │   ├── service/        #     Business logic (6)
│   │   ├── ui/views/       #     Vaadin views (6)
│   │   └── util/           #     Validation utilities
│   └── test/               #   Unit tests
├── .env                    # Environment variables (gitignored)
├── pom.xml                 # Maven configuration
├── requirement.md          # Requirements specification
└── README.md               # This file
```

## Scripts Reference

### bin/ — Lifecycle
| Script | Description |
|--------|-------------|
| `./bin/start.sh` | Start app (builds if needed, checks port) |
| `./bin/stop.sh` | Graceful stop with force-kill fallback |
| `./bin/restart.sh` | Stop + Start |
| `./bin/status.sh` | PID, port, Spark status, disk usage |
| `./bin/build.sh [mode]` | compile / package / test / full / frontend / clean |

### scripts/ — Utilities
| Script | Description |
|--------|-------------|
| `./scripts/setup.sh` | First-time setup (checks prereqs, creates dirs, builds) |
| `./scripts/health-check.sh` | Full health check (API, Spark, filesystem) |
| `./scripts/cleanup.sh [what]` | Clean temp / logs / uploads / exports / build / all |
| `./scripts/backup.sh` | Backup uploads, exports, config |

### testing/ — Tests
| Script | Description |
|--------|-------------|
| `./testing/test-smoke.sh` | Quick sanity check |
| `./testing/test-api.sh` | Full API test suite (20+ tests) |
| `./testing/test-joins.sh` | JOIN operations test suite |

## Configuration

Copy and customize environment:
```bash
cp config/application.env .env
```

Key settings in `.env`:
| Variable | Default | Description |
|----------|---------|-------------|
| `APP_PORT` | 8086 | Server port |
| `JAVA_OPTS` | -Xmx4g -Xms1g | JVM options |
| `SPARK_DRIVER_MEMORY` | 2g | Spark memory |
| `SPARK_MASTER` | local[*] | Spark mode |

## Docker

```bash
cd docker
docker-compose up -d
# Access: http://localhost:8086
```

## Documentation

| Document | Description |
|----------|-------------|
| [docs/USER_GUIDE.md](docs/USER_GUIDE.md) | How to use the application |
| [docs/API_REFERENCE.md](docs/API_REFERENCE.md) | REST API endpoints |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | System design & data flow |
| [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) | Developer setup & conventions |
| [docs/WINDOWS_SETUP_GUIDE.md](docs/WINDOWS_SETUP_GUIDE.md) | Windows-specific setup |
| [requirement.md](requirement.md) | Full requirements specification |

## License

This project is open source and available under the MIT License.
