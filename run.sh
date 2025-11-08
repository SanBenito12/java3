#!/usr/bin/env bash
set -euo pipefail
if [ ! -d out ]; then
  ./build.sh
fi
java -cp out com.ilove.construccion.Main "$@"
