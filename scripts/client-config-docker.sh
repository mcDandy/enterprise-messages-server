#!/bin/sh
# Called by docker compose after cert-init. No local Java/Gradle is needed.
set -eu

# Compose resolves these values from the installation's .env. Never mount
# the full .env here: it also contains credentials unrelated to client setup.
printf 'EMS_PROFILE=%s\nTLS_HOST=%s\nHTTPS_PORT=%s\nTLS_CERTS_DIR=/certs\n' \
  "${EMS_PROFILE:-production}" "${TLS_HOST:-localhost}" "${HTTPS_PORT:-8443}" > /tmp/client-config.env

# The Wrapper downloads the project's pinned Gradle version on the first run.
exec sh /workspace/gradlew --offline --no-daemon --project-dir /workspace exportClientConfig \
  -PclientConfigEnv=/tmp/client-config.env \
  -PclientConfigOutput=/client-config
