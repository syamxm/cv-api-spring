#!/usr/bin/env bash
# Server-side deploy steps.
#
# Kept out of the workflow's inline `script:` because appleboy/ssh-action runs
# that with the login shell, which is fish here. Fish has no `VAR=$(...)`
# assignment, no heredocs, and reserves `status` as a read-only variable, so a
# POSIX script pasted inline fails with "Unsupported use of '='".
#
# The workflow chains only `&&` (valid in both shells) and hands off to bash.

set -euo pipefail

CONTAINER=cv-spring-api
HEALTH_ATTEMPTS=30
HEALTH_DELAY=5

cd "$(dirname "$0")/.."

echo "Building and starting the stack..."
docker compose up -d --build

echo "Waiting for ${CONTAINER} to report healthy..."
health=starting
for _ in $(seq 1 "$HEALTH_ATTEMPTS"); do
  health=$(docker inspect -f '{{.State.Health.Status}}' "$CONTAINER" 2>/dev/null || echo starting)
  [ "$health" = "healthy" ] && break
  sleep "$HEALTH_DELAY"
done

if [ "$health" != "healthy" ]; then
  echo "ERROR: ${CONTAINER} is '${health}', not healthy."
  docker compose logs --tail 80 api
  exit 1
fi

docker image prune -f >/dev/null
echo "Deploy complete at $(date)"
