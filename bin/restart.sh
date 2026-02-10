#!/bin/bash
# ============================================
# Java Spark Wrapper - Restart Script
# ============================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "Restarting Java Spark Wrapper..."
echo ""

"$SCRIPT_DIR/stop.sh"
sleep 2
"$SCRIPT_DIR/start.sh"
