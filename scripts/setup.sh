#!/bin/bash
# ============================================
# Setup Script - First-time project setup
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

echo "============================================"
echo "  Java Spark Wrapper - Initial Setup"
echo "============================================"
echo ""

ERRORS=0

# 1. Check prerequisites
echo -e "${CYAN}1. Checking prerequisites...${NC}"

# Java
if command -v java &> /dev/null; then
    JAVA_VER=$(java -version 2>&1 | head -1 | cut -d'"' -f2)
    echo -e "   ${GREEN}✅ Java $JAVA_VER${NC}"
else
    echo -e "   ${RED}❌ Java not found - install JDK 21${NC}"
    ((ERRORS++))
fi

# Maven
if command -v mvn &> /dev/null; then
    MVN_VER=$(mvn -version 2>&1 | head -1 | awk '{print $3}')
    echo -e "   ${GREEN}✅ Maven $MVN_VER${NC}"
else
    echo -e "   ${RED}❌ Maven not found - install Maven 3.6+${NC}"
    ((ERRORS++))
fi

# curl
if command -v curl &> /dev/null; then
    echo -e "   ${GREEN}✅ curl available${NC}"
else
    echo -e "   ${YELLOW}⚠️  curl not found (needed for testing)${NC}"
fi

echo ""

# 2. Create directories
echo -e "${CYAN}2. Creating directories...${NC}"
DIRS=("uploads" "exports" "temp" "logs" "backups" "spark-warehouse")
for dir in "${DIRS[@]}"; do
    mkdir -p "$PROJECT_DIR/$dir"
    echo -e "   ${GREEN}✅ $dir/${NC}"
done
echo ""

# 3. Create .env if not exists
echo -e "${CYAN}3. Configuration...${NC}"
if [ ! -f "$PROJECT_DIR/.env" ]; then
    cp "$PROJECT_DIR/config/application.env" "$PROJECT_DIR/.env"
    echo -e "   ${GREEN}✅ Created .env from template${NC}"
else
    echo -e "   ${YELLOW}⚠️  .env already exists (skipped)${NC}"
fi
echo ""

# 4. Make scripts executable
echo -e "${CYAN}4. Setting permissions...${NC}"
chmod +x "$PROJECT_DIR/bin/"*.sh 2>/dev/null
chmod +x "$PROJECT_DIR/scripts/"*.sh 2>/dev/null
chmod +x "$PROJECT_DIR/testing/"*.sh 2>/dev/null
echo -e "   ${GREEN}✅ Scripts made executable${NC}"
echo ""

# 5. Build application
if [ "$ERRORS" -eq 0 ]; then
    echo -e "${CYAN}5. Building application...${NC}"
    cd "$PROJECT_DIR"
    mvn clean compile -DskipTests -q
    if [ $? -eq 0 ]; then
        echo -e "   ${GREEN}✅ Build successful${NC}"
    else
        echo -e "   ${RED}❌ Build failed${NC}"
        ((ERRORS++))
    fi
else
    echo -e "${YELLOW}5. Skipping build (prerequisites missing)${NC}"
fi

echo ""
echo "============================================"
if [ "$ERRORS" -eq 0 ]; then
    echo -e "${GREEN}  ✅ Setup complete!${NC}"
    echo ""
    echo "  Quick start:"
    echo "    ./bin/start.sh     - Start application"
    echo "    ./bin/stop.sh      - Stop application"
    echo "    ./bin/status.sh    - Check status"
    echo "    ./bin/build.sh     - Build project"
    echo ""
    echo "  Open: http://localhost:8086"
else
    echo -e "${RED}  ❌ Setup had $ERRORS error(s)${NC}"
    echo "  Fix the issues above and re-run this script."
fi
echo "============================================"
