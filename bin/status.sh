#!/bin/bash
# ============================================
# Java Spark Wrapper - Status Script
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
PID_FILE="$PROJECT_DIR/bin/.app.pid"
APP_PORT="${APP_PORT:-8086}"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

echo "============================================"
echo "  Java Spark Wrapper - Status"
echo "============================================"
echo ""

# Check PID
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then
        echo -e "Status:  ${GREEN}RUNNING${NC}"
        echo -e "PID:     ${GREEN}$PID${NC}"
    else
        echo -e "Status:  ${RED}STOPPED${NC} (stale PID file)"
    fi
else
    echo -e "Status:  ${RED}STOPPED${NC}"
fi

# Check port
if curl -s "http://localhost:$APP_PORT" > /dev/null 2>&1; then
    echo -e "URL:     ${GREEN}http://localhost:$APP_PORT${NC}"
    
    # Get Spark status
    SPARK_STATUS=$(curl -s "http://localhost:$APP_PORT/api/spark/status" 2>/dev/null)
    if [ -n "$SPARK_STATUS" ]; then
        echo -e "Spark:   ${GREEN}Active${NC}"
    fi
else
    echo -e "URL:     ${RED}Not responding${NC}"
fi

# System info
echo ""
echo -e "${CYAN}System Info:${NC}"
echo -e "Java:    $(java -version 2>&1 | head -1 | cut -d'"' -f2)"
echo -e "OS:      $(uname -s) $(uname -m)"
echo -e "Memory:  $(free -h 2>/dev/null | awk '/^Mem:/{print $3 "/" $2}' || echo 'N/A')"

# Disk usage
echo ""
echo -e "${CYAN}Disk Usage:${NC}"
if [ -d "$PROJECT_DIR/uploads" ]; then
    echo -e "Uploads: $(du -sh "$PROJECT_DIR/uploads" 2>/dev/null | cut -f1)"
fi
if [ -d "$PROJECT_DIR/exports" ]; then
    echo -e "Exports: $(du -sh "$PROJECT_DIR/exports" 2>/dev/null | cut -f1)"
fi
if [ -d "$PROJECT_DIR/logs" ]; then
    echo -e "Logs:    $(du -sh "$PROJECT_DIR/logs" 2>/dev/null | cut -f1)"
fi
