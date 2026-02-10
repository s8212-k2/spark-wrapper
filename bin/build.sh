#!/bin/bash
# ============================================
# Java Spark Wrapper - Build Script
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

cd "$PROJECT_DIR"

BUILD_MODE="${1:-compile}"

echo "============================================"
echo "  Java Spark Wrapper - Build"
echo "============================================"
echo ""

case "$BUILD_MODE" in
    compile)
        echo -e "${YELLOW}Compiling...${NC}"
        mvn clean compile -DskipTests
        ;;
    package)
        echo -e "${YELLOW}Packaging JAR...${NC}"
        mvn clean package -DskipTests
        ;;
    test)
        echo -e "${YELLOW}Running tests...${NC}"
        mvn clean test
        ;;
    full)
        echo -e "${YELLOW}Full build with tests...${NC}"
        mvn clean install
        ;;
    frontend)
        echo -e "${YELLOW}Building Vaadin frontend...${NC}"
        mvn vaadin:build-frontend
        ;;
    clean)
        echo -e "${YELLOW}Cleaning build artifacts...${NC}"
        mvn clean
        ;;
    *)
        echo "Usage: $0 {compile|package|test|full|frontend|clean}"
        echo ""
        echo "  compile   - Compile source code (default)"
        echo "  package   - Build JAR file"
        echo "  test      - Run unit tests"
        echo "  full      - Full build with tests"
        echo "  frontend  - Build Vaadin frontend"
        echo "  clean     - Remove build artifacts"
        exit 1
        ;;
esac

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✅ Build successful!${NC}"
else
    echo ""
    echo -e "${RED}❌ Build failed!${NC}"
    exit 1
fi
