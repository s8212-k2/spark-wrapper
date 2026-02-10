# Development Guide

## Prerequisites
- Java 21 (LTS)
- Maven 3.6+
- IDE: IntelliJ IDEA or VS Code

## Project Setup

```bash
# Clone and setup
cd java-spark-wrapper
./scripts/setup.sh

# Or manual setup
mvn clean compile -DskipTests
```

## Build Commands

```bash
# Quick compile
./bin/build.sh compile

# Build JAR
./bin/build.sh package

# Run tests
./bin/build.sh test

# Full build with tests
./bin/build.sh full

# Build Vaadin frontend (one-time)
./bin/build.sh frontend

# Clean
./bin/build.sh clean
```

## Running in Development

```bash
# Start with hot-reload
mvn spring-boot:run

# Start with custom port
APP_PORT=9090 ./bin/start.sh

# Check status
./bin/status.sh
```

## Project Structure

```
java-spark-wrapper/
├── bin/               # Start/stop/build scripts
├── config/            # Configuration templates
├── docs/              # Documentation
├── scripts/           # Utility scripts (setup, cleanup, backup)
├── testing/           # Test data and test scripts
│   └── data/          # Sample CSV/JSON files
├── src/
│   ├── main/
│   │   ├── java/      # Application source code
│   │   └── resources/ # Spring Boot config
│   └── test/
│       └── java/      # Unit tests
├── uploads/           # Uploaded files (gitignored)
├── exports/           # Exported files (gitignored)
├── logs/              # Application logs (gitignored)
├── temp/              # Temporary files (gitignored)
├── docker/            # Docker configuration
├── .env               # Environment variables (gitignored)
├── pom.xml            # Maven configuration
└── README.md          # Project overview
```

## Adding a New Feature

### 1. New Service
Create in `src/main/java/com/sparkwrapper/service/`:
```java
@Service
@Slf4j
public class MyNewService {
    // Business logic here
}
```

### 2. New REST Endpoint
Create in `src/main/java/com/sparkwrapper/api/`:
```java
@RestController
@RequestMapping("/api/myfeature")
public class MyFeatureController {
    
    @Autowired
    private MyNewService myService;
    
    @GetMapping
    public ResponseEntity<?> getData() {
        return ResponseEntity.ok(myService.getData());
    }
}
```

### 3. New UI View
Create in `src/main/java/com/sparkwrapper/ui/views/`:
```java
@Route(value = "myview", layout = MainLayout.class)
@PageTitle("My View")
public class MyView extends VerticalLayout {
    // Vaadin components here
}
```

Then add navigation in `MainLayout.java`.

### 4. New Test
Create in `src/test/java/com/sparkwrapper/`:
```java
class MyServiceTest {
    @Test
    void testMyFeature() {
        // Test code
    }
}
```

## Code Conventions

- **Services**: Business logic only, no HTTP concerns
- **Controllers**: Thin layer, delegate to services
- **Views**: UI code only, delegate to services
- **Models**: POJOs with Lombok annotations
- **Validation**: Use `ValidationUtil` for all input validation
- **Logging**: Use `@Slf4j` annotation, log at appropriate levels
- **Error Handling**: Always catch exceptions, return meaningful messages

## Testing

```bash
# Unit tests
mvn test

# API integration tests
./testing/test-api.sh

# JOIN tests
./testing/test-joins.sh

# Quick smoke test
./testing/test-smoke.sh

# Health check
./scripts/health-check.sh
```

## Configuration

### Environment Variables
Copy `config/application.env` to `.env` and customize:
```bash
cp config/application.env .env
```

### Key Settings
| Variable | Default | Description |
|----------|---------|-------------|
| APP_PORT | 8086 | Server port |
| SPARK_DRIVER_MEMORY | 2g | Spark memory |
| UPLOAD_DIR | ./uploads | Upload directory |
| LOG_LEVEL_APP | DEBUG | Application log level |

## Deployment

### JAR Deployment
```bash
./bin/build.sh package
java -jar target/java-spark-wrapper-1.0.0-SNAPSHOT.jar
```

### Docker Deployment
```bash
cd docker
docker-compose up -d
```

### Production Config
```bash
cp config/application-prod.env .env
cp config/application-prod.properties src/main/resources/application.properties
./bin/build.sh package
```
