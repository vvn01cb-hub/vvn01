#!/usr/bin/env bash
set -euo pipefail

compose_file="docker-compose.yml"
export POSTGRES_PASSWORD="pds-compose-config-test-only"
export SCAMTRUTH_API_USERNAME="pds-compose-config-test-only"
export SCAMTRUTH_API_PASSWORD="pds-compose-config-test-only"

default_services="$(docker compose -f "$compose_file" config --services)"
if ! grep -qx "db" <<<"$default_services"; then
  echo "FAIL: default Compose services must retain the database service"
  exit 1
fi
if grep -qx "scam-truth" <<<"$default_services"; then
  echo "FAIL: application service must not start without explicit production profile"
  exit 1
fi

profiles="$(docker compose -f "$compose_file" config --profiles)"
if ! grep -qx "production" <<<"$profiles"; then
  echo "FAIL: production Compose profile is not declared"
  exit 1
fi

production_services="$(docker compose --profile production -f "$compose_file" config --services)"
if ! grep -qx "scam-truth" <<<"$production_services"; then
  echo "FAIL: explicit production profile does not activate the application service"
  exit 1
fi

production_config="$(docker compose --profile production -f "$compose_file" config)"
if ! grep -Eq 'SPRING_PROFILES_ACTIVE: prod' <<<"$production_config"; then
  echo "FAIL: production Compose profile does not activate Spring prod profile"
  exit 1
fi

if env -u SCAMTRUTH_API_USERNAME -u SCAMTRUTH_API_PASSWORD \
  docker compose --profile production -f "$compose_file" config >/dev/null 2>&1; then
  echo "FAIL: production Compose configuration accepted missing API credentials"
  exit 1
fi

echo "PASS: production profile is explicit, Spring prod is selected, and missing API credentials fail closed"
