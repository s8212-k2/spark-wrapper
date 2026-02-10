#!/bin/bash
# ============================================
# Java Spark Wrapper - Stop Script
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
PID_FILE="$PROJECT_DIR/bin/.app.pid"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${YELLOW}Stopping Java Spark Wrapper...${NC}"

if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then
        echo "Sending shutdown signal to PID $PID..."
        kill "$PID"
        
        # Wait for graceful shutdown
        for i in $(seq 1 15); do
            sleep 1
            if ! kill -0 "$PID" 2>/dev/null; then
                echo -e "${GREEN}✅ Application stopped gracefully${NC}"
                rm -f "$PID_FILE"
                exit 0
            fi
        done
        
        # Force kill if still running
        echo -e "${YELLOW}Force stopping...${NC}"
        kill -9 "$PID" 2>/dev/null
        rm -f "$PID_FILE"
        echo -e "${GREEN}✅ Application force stopped${NC}"
    else
        echo -e "${YELLOW}Application is not running (stale PID file)${NC}"
        rm -f "$PID_FILE"
    fi
else
    # Try to find and kill by port
    APP_PORT="${APP_PORT:-8086}"
    PID=$(lsof -t -i:$APP_PORT 2>/dev/null || ss -ltnp 2>/dev/null | grep ":$APP_PORT " | grep -oP 'pid=\K[0-9]+')
    if [ -n "$PID" ]; then
        echo "Found application on port $APP_PORT (PID: $PID)"
        kill "$PID"
        sleep 2
        echo -e "${GREEN}✅ Application stopped${NC}"
    else
        echo -e "${YELLOW}No running application found${NC}"
    fi
fi
