#!/usr/bin/env bash
set -euo pipefail

./build.sh

if [ ! -d test ]; then
  echo "No hay pruebas definidas."
  exit 0
fi

SOURCE_LIST=$(mktemp)
find test -name "*.java" > "$SOURCE_LIST"

if [ ! -s "$SOURCE_LIST" ]; then
  echo "No se encontraron fuentes de prueba."
  rm "$SOURCE_LIST"
  exit 0
fi

mkdir -p out-test
javac -cp out -d out-test @"$SOURCE_LIST"
java -cp "out:out-test" com.ilove.construccion.test.WeeklyPlannerTest

rm "$SOURCE_LIST"
