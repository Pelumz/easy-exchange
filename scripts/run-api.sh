#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../api"
export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 17)}"
mkdir -p ../data
exec mvn -q spring-boot:run
