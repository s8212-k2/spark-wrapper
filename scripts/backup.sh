#!/bin/bash
# ============================================
# Database/Dataset Backup Script
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
BACKUP_DIR="$PROJECT_DIR/backups"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "============================================"
echo "  Backup - Java Spark Wrapper"
echo "============================================"
echo ""

mkdir -p "$BACKUP_DIR"

BACKUP_FILE="$BACKUP_DIR/backup_${TIMESTAMP}.tar.gz"

echo -e "${YELLOW}Creating backup...${NC}"

# Backup uploads, exports, config, and test data
tar -czf "$BACKUP_FILE" \
    -C "$PROJECT_DIR" \
    --ignore-failed-read \
    uploads/ \
    exports/ \
    config/ \
    logs/ \
    .env \
    2>/dev/null

if [ $? -eq 0 ]; then
    SIZE=$(du -h "$BACKUP_FILE" | cut -f1)
    echo -e "${GREEN}✅ Backup created: $BACKUP_FILE ($SIZE)${NC}"
else
    echo -e "${YELLOW}⚠️  Backup created with warnings (some dirs may not exist)${NC}"
fi

# List existing backups
echo ""
echo "Existing backups:"
ls -lh "$BACKUP_DIR"/*.tar.gz 2>/dev/null | awk '{print "  " $NF " (" $5 ")"}'

# Cleanup old backups (keep last 10)
BACKUP_COUNT=$(ls -1 "$BACKUP_DIR"/*.tar.gz 2>/dev/null | wc -l)
if [ "$BACKUP_COUNT" -gt 10 ]; then
    echo ""
    echo -e "${YELLOW}Removing old backups (keeping last 10)...${NC}"
    ls -1t "$BACKUP_DIR"/*.tar.gz | tail -n +11 | xargs rm -f
fi
