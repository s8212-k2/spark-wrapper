#!/bin/bash
# ============================================
# Java Spark Wrapper - Start Script
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

# Load environment variables if .env exists
if [ -f "$PROJECT_DIR/.env" ]; then
    export $(grep -v '^#' "$PROJECT_DIR/.env" | xargs)
fi

# Default values
APP_PORT="${APP_PORT:-8086}"
JAVA_OPTS="${JAVA_OPTS:--Xmx4g -Xms1g}"
SPARK_DRIVER_MEMORY="${SPARK_DRIVER_MEMORY:-2g}"
LOG_DIR="$PROJECT_DIR/logs"
PID_FILE="$PROJECT_DIR/bin/.app.pid"

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

# Create required directories
mkdir -p "$PROJECT_DIR/uploads" "$PROJECT_DIR/exports" "$PROJECT_DIR/temp" "$LOG_DIR"

echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}  Java Spark Wrapper - Starting...${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""

# Check Java
if ! command -v java &> /dev/null; then
    echo -e "${RED}ERROR: Java is not installed or not in PATH${NC}"
    echo "Please install Java 21 or higher"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
echo -e "Java version: ${GREEN}$(java -version 2>&1 | head -1)${NC}"

# Check if already running
if [ -f "$PID_FILE" ]; then
    OLD_PID=$(cat "$PID_FILE")
    if kill -0 "$OLD_PID" 2>/dev/null; then
        echo -e "${YELLOW}Application is already running (PID: $OLD_PID)${NC}"
        echo "Use bin/stop.sh to stop it first"
        exit 1
    else
        rm -f "$PID_FILE"
    fi
fi

# Check if port is available
if ss -ltnp 2>/dev/null | grep -q ":$APP_PORT " || netstat -tlnp 2>/dev/null | grep -q ":$APP_PORT "; then
    echo -e "${RED}ERROR: Port $APP_PORT is already in use${NC}"
    echo "Change APP_PORT in .env or stop the other process"
    exit 1
fi

cd "$PROJECT_DIR"

# Build if needed
if [ ! -f "target/java-spark-wrapper-1.0.0-SNAPSHOT.jar" ]; then
    echo -e "${YELLOW}Building application...${NC}"
    mvn clean package -DskipTests -q
    if [ $? -ne 0 ]; then
        echo -e "${RED}Build failed!${NC}"
        exit 1
    fi
fi

# Start application
echo ""
echo -e "Port:    ${GREEN}$APP_PORT${NC}"
echo -e "Memory:  ${GREEN}$JAVA_OPTS${NC}"
echo -e "Spark:   ${GREEN}$SPARK_DRIVER_MEMORY driver memory${NC}"
echo -e "Logs:    ${GREEN}$LOG_DIR/application.log${NC}"
echo ""

java $JAVA_OPTS \
    -Dserver.port=$APP_PORT \
    -Dspark.driver.memory=$SPARK_DRIVER_MEMORY \
    -jar target/java-spark-wrapper-1.0.0-SNAPSHOT.jar \
    > "$LOG_DIR/startup.log" 2>&1 &

APP_PID=$!
echo "$APP_PID" > "$PID_FILE"

# Wait for startup
echo -n "Waiting for application to start"
for i in $(seq 1 30); do
    sleep 1
    echo -n "."
    if curl -s "http://localhost:$APP_PORT" > /dev/null 2>&1; then
        echo ""
        echo -e "${GREEN}✅ Application started successfully!${NC}"
        echo -e "   URL: ${GREEN}http://localhost:$APP_PORT${NC}"
        echo -e "   PID: ${GREEN}$APP_PID${NC}"
        exit 0
    fi
done

echo ""
echo -e "${RED}Application may not have started properly. Check logs:${NC}"
echo "  tail -f $LOG_DIR/startup.log"
