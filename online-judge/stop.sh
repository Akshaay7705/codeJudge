#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
# Online Code Judge — Stop All Services
# ─────────────────────────────────────────────────────────────────────────────
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$SCRIPT_DIR/logs"

RED="\033[0;31m"; NC="\033[0m"

SERVICES=(eureka-server api-gateway user-service problem-service submission-service execution-service leaderboard-service frontend)

for svc in "${SERVICES[@]}"; do
  PID_FILE="$LOG_DIR/${svc}.pid"
  if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then
      echo -e "${RED}[STOP]${NC} Killing $svc (PID $PID)"
      kill "$PID" 2>/dev/null || true
    fi
    rm -f "$PID_FILE"
  fi
done

# Also kill any orphaned mvn spring-boot:run processes
pkill -f "spring-boot:run" 2>/dev/null || true
pkill -f "vite" 2>/dev/null || true

echo "All services stopped."
