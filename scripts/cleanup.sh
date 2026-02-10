#!/bin/bash
# ============================================
# Cleanup Script - Remove temporary files
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "============================================"
echo "  Cleanup - Java Spark Wrapper"
echo "============================================"
echo ""

CLEANUP_MODE="${1:-temp}"

case "$CLEANUP_MODE" in
    temp)
        echo -e "${YELLOW}Cleaning temporary files...${NC}"
        rm -rf "$PROJECT_DIR/temp/"*
        rm -rf "$PROJECT_DIR/spark-warehouse/"*
        rm -f "$PROJECT_DIR/derby.log"
        rm -rf "$PROJECT_DIR/metastore_db"
        echo -e "${GREEN}✅ Temp files cleaned${NC}"
        ;;
    logs)
        echo -e "${YELLOW}Cleaning log files...${NC}"
        rm -f "$PROJECT_DIR/logs/"*.log
        rm -f "$PROJECT_DIR/app.log"
        echo -e "${GREEN}✅ Logs cleaned${NC}"
        ;;
    uploads)
        echo -e "${YELLOW}Cleaning uploaded files...${NC}"
        read -p "Are you sure? This will delete all uploaded files! (y/N): " confirm
        if [ "$confirm" = "y" ] || [ "$confirm" = "Y" ]; then
            rm -rf "$PROJECT_DIR/uploads/"*
            echo -e "${GREEN}✅ Uploads cleaned${NC}"
        else
            echo "Cancelled."
        fi
        ;;
    exports)
        echo -e "${YELLOW}Cleaning exported files...${NC}"
        rm -rf "$PROJECT_DIR/exports/"*
        echo -e "${GREEN}✅ Exports cleaned${NC}"
        ;;
    build)
        echo -e "${YELLOW}Cleaning build artifacts...${NC}"
        cd "$PROJECT_DIR" && mvn clean -q
        echo -e "${GREEN}✅ Build artifacts cleaned${NC}"
        ;;
    all)
        echo -e "${YELLOW}Cleaning everything...${NC}"
        "$0" temp
        "$0" logs
        "$0" exports
        "$0" build
        echo -e "${GREEN}✅ All cleaned${NC}"
        ;;
    *)
        echo "Usage: $0 {temp|logs|uploads|exports|build|all}"
        echo ""
        echo "  temp     - Remove temp files, derby, spark-warehouse (default)"
        echo "  logs     - Remove log files"
        echo "  uploads  - Remove uploaded files (with confirmation)"
        echo "  exports  - Remove exported files"
        echo "  build    - Maven clean"
        echo "  all      - Clean everything except uploads"
        exit 1
        ;;
esac
