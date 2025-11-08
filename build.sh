#!/usr/bin/env bash
set -euo pipefail

mkdir -p out
javac -d out $(find src -name "*.java")

MANIFEST_FILE=$(mktemp)
cat <<EOF >"$MANIFEST_FILE"
Main-Class: com.ilove.construccion.Main

EOF

jar --create --file maybe-i-planner.jar --manifest "$MANIFEST_FILE" -C out .
rm "$MANIFEST_FILE"

echo "Clases compiladas en $(realpath out)"
echo "JAR ejecutable disponible en $(realpath maybe-i-planner.jar)"
