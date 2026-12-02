#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────
#  start.sh  –  Launch the CipherLab backend, then open the
#               frontend in your default browser.
#
#  Requirements:
#    • Java 21+ on PATH (or JAVA_HOME set)
#    • Maven installed  (or use ./mvnw if you add it)
#    • A modern web browser
#
#  Usage:
#    chmod +x start.sh
#    ./start.sh
# ─────────────────────────────────────────────────────────────

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$SCRIPT_DIR/backend"
FRONTEND_DIR="$SCRIPT_DIR/frontend"
JAR_PATTERN="$BACKEND_DIR/target/cipher-project-*.jar"
MVN="/tmp/apache-maven-3.9.9/bin/mvn"   # adjust if mvn is on PATH
PORT=8080

# ── 1. Build (skip if JAR already exists) ────────────────────
if ! ls $JAR_PATTERN 1>/dev/null 2>&1; then
  echo "📦  Building backend (first run)…"
  export JAVA_HOME="${JAVA_HOME:-$(java -XshowSettings:properties -version 2>&1 | grep 'java.home' | awk '{print $3}')}"
  "$MVN" -f "$BACKEND_DIR/pom.xml" clean package -DskipTests -q
  echo "✅  Build complete."
else
  echo "✅  Existing JAR found, skipping build."
fi

# ── 2. Start Spring Boot in the background ───────────────────
JAR=$(ls $JAR_PATTERN | head -1)
echo "🚀  Starting backend on port $PORT…"
java -jar "$JAR" &
BACKEND_PID=$!

# Give it a moment to start
sleep 4

# ── 3. Open the frontend ──────────────────────────────────────
echo "🌐  Opening frontend in browser…"
if command -v open &>/dev/null; then
  open "http://localhost:$PORT"          # macOS
elif command -v xdg-open &>/dev/null; then
  xdg-open "http://localhost:$PORT"     # Linux
fi

echo ""
echo "  CipherLab is running!"
echo "  URL: http://localhost:$PORT"
echo ""
echo "  Press Ctrl+C to stop."
wait $BACKEND_PID
