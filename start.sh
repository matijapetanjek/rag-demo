#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

for tool in docker java npm; do
  command -v "$tool" >/dev/null || { echo "Missing required tool: $tool" >&2; exit 1; }
done

if [[ -z "${GOOGLE_API_KEY:-}" ]]; then
  read -rsp "Gemini API key (GOOGLE_API_KEY): " GOOGLE_API_KEY
  echo
  [[ -n "$GOOGLE_API_KEY" ]] || { echo "GOOGLE_API_KEY is required" >&2; exit 1; }
fi
export GOOGLE_API_KEY

read -rp "Postgres user [postgres]: " postgres_user
read -rsp "Postgres password [postgres]: " postgres_password
echo
export USERNAME_FROM_LOCAL_DOT_ENV_FILE="${postgres_user:-postgres}"
export PASSWORD_FROM_LOCAL_DOT_ENV_FILE="${postgres_password:-postgres}"
export SPRING_DATASOURCE_USERNAME="$USERNAME_FROM_LOCAL_DOT_ENV_FILE"
export SPRING_DATASOURCE_PASSWORD="$PASSWORD_FROM_LOCAL_DOT_ENV_FILE"

docker compose -f server/docker-compose.infra.yml up -d --wait

[[ -d client/node_modules ]] || (cd client && npm install)
(cd client && npm run dev) &
client_pid=$!
trap 'kill $client_pid 2>/dev/null' EXIT

./gradlew :server:app:bootRun
