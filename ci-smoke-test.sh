#!/usr/bin/env bash
set -euo pipefail

./build.sh
java -jar maybe-i-planner.jar --demo >/tmp/maybe_i_demo.log
cat /tmp/maybe_i_demo.log
