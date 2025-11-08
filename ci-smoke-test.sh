#!/usr/bin/env bash
set -euo pipefail
./build.sh
java -cp out com.ilove.construccion.Main --demo >/tmp/maybe_i_demo.log
cat /tmp/maybe_i_demo.log
