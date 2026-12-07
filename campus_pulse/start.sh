#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v java >/dev/null; then
  echo 'Install Java JDK 17 or 21, then run this script again.' >&2; exit 1
fi
mkdir -p data uploads
chmod +x mvnw
exec ./mvnw spring-boot:run "$@"
