#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
# Online Code Judge — Full Stack Startup Script
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAVA_HOME_17="/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home"
export JAVA_HOME="$JAVA_HOME_17"
export PATH="$JAVA_HOME/bin:$PATH"

GREEN="\033[0;32m"; YELLOW="\033[1;33m"; RED="\033[0;31m"; NC="\033[0m"

log()  { echo -e "${GREEN}[START]${NC} $*"; }
warn() { echo -e "${YELLOW}[ WARN]${NC} $*"; }
err()  { echo -e "${RED}[ERROR]${NC} $*"; }

LOG_DIR="$SCRIPT_DIR/logs"
mkdir -p "$LOG_DIR"

# ─── 1. Check Docker infra ────────────────────────────────────────────────────
log "Checking Docker infrastructure …"
CONTAINERS=(codejudge-postgres codejudge-redis codejudge-kafka codejudge-zookeeper)
for c in "${CONTAINERS[@]}"; do
  if ! docker ps --format '{{.Names}}' | grep -q "^${c}$"; then
    warn "Container '$c' not running — starting docker-compose …"
    docker compose -f "$SCRIPT_DIR/docker-compose.yml" up -d
    sleep 10
    break
  fi
done
log "All Docker containers are up ✓"

# ─── helper: start a Spring Boot service in background ───────────────────────
start_service() {
  local name="$1"
  local port="$2"
  local dir="$SCRIPT_DIR/$name"
  local log="$LOG_DIR/${name}.log"

  log "Starting $name on port $port …"
  ./mvnw17 -f "$dir/pom.xml" spring-boot:run \
    -Dspring-boot.run.jvmArguments="-Xms128m -Xmx256m" \
    > "$log" 2>&1 &
  echo $! > "$LOG_DIR/${name}.pid"
  log "$name started (PID $(cat "$LOG_DIR/${name}.pid")) — tail $log"
}

# ─── helper: wait for a port to be listening ─────────────────────────────────
wait_for_port() {
  local port="$1"
  local name="$2"
  local retries=30
  echo -n "  Waiting for $name (port $port) "
  while ! nc -z localhost "$port" 2>/dev/null; do
    sleep 2; echo -n "."
    (( retries-- )) || { echo ""; err "$name did not start in time!"; exit 1; }
  done
  echo " ready ✓"
}

# ─── 2. Eureka Server (must start first) ──────────────────────────────────────
start_service eureka-server 8761
wait_for_port 8761 "Eureka Server"

# ─── 3. API Gateway ────────────────────────────────────────────────────────────
start_service api-gateway 8090
wait_for_port 8090 "API Gateway"

# ─── 4. Microservices (in parallel) ───────────────────────────────────────────
start_service user-service       8081
start_service problem-service    8082
start_service submission-service 8083
start_service execution-service  8084
start_service leaderboard-service 8085

log "All services launched. Waiting for them to register …"
wait_for_port 8081 "User Service"
wait_for_port 8082 "Problem Service"
wait_for_port 8083 "Submission Service"
wait_for_port 8084 "Execution Service"
wait_for_port 8085 "Leaderboard Service"

# ─── 5. Frontend ───────────────────────────────────────────────────────────────
FRONTEND_DIR="$SCRIPT_DIR/frontend"
log "Starting React frontend …"
( cd "$FRONTEND_DIR" && npm install --silent && npm run dev > "$LOG_DIR/frontend.log" 2>&1 ) &
echo $! > "$LOG_DIR/frontend.pid"
wait_for_port 3000 "Frontend (Vite)"

echo ""
echo -e "${GREEN}══════════════════════════════════════════════════════${NC}"
echo -e "${GREEN}  🚀  Online Code Judge is running!${NC}"
echo -e "${GREEN}══════════════════════════════════════════════════════${NC}"
echo -e "  Frontend      → http://localhost:3000"
echo -e "  API Gateway   → http://localhost:8090"
echo -e "  Eureka UI     → http://localhost:8761"
echo -e "  User Service  → http://localhost:8081"
echo -e "  Problem Svc   → http://localhost:8082"
echo -e "  Submission    → http://localhost:8083"
echo -e "  Execution     → http://localhost:8084"
echo -e "  Leaderboard   → http://localhost:8085"
echo -e "${GREEN}══════════════════════════════════════════════════════${NC}"
echo -e "  Logs in: $LOG_DIR"
echo ""
echo "Press Ctrl+C to stop all services."
wait
