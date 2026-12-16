#!/usr/bin/env bash
# Çalışan sistemi uçtan uca kontrol eder. Kullanım: ./scripts/smoke-test.sh
set -euo pipefail
BACKEND_PORT="${BACKEND_PORT:-8085}"

check() {
  local name="$1" url="$2" expect="$3"
  for i in $(seq 1 30); do
    if body="$(curl -fsS "$url" 2>/dev/null)" && grep -q "$expect" <<<"$body"; then
      echo "✔ $name  ($url)"
      return 0
    fi
    sleep 2
  done
  echo "✘ $name  ($url) — beklenen içerik: $expect" >&2
  return 1
}

check "Backend health"         http://localhost:${BACKEND_PORT}/actuator/health        '"status":"UP"'
check "Backend metrikleri"     http://localhost:${BACKEND_PORT}/actuator/prometheus    'http_server_requests'
check "Frontend (Nginx)"       http://localhost:3000/                       '<div id="root">'
check "API, Nginx üzerinden"   http://localhost:3000/api/v1/category/parent '\['
check "Prometheus hedefi UP"   'http://localhost:9090/api/v1/query?query=up%7Bjob%3D%22backend%22%7D' '"value":\[[0-9.]*,"1"\]'
check "Grafana"                http://localhost:3001/api/health             '"database": *"ok"'

echo "Tüm kontroller başarılı."
