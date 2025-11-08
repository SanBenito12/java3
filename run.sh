#!/usr/bin/env bash
set -euo pipefail

if [ ! -f maybe-i-planner.jar ]; then
  ./build.sh
fi

java -jar maybe-i-planner.jar "$@"
