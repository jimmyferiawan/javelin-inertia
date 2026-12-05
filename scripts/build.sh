#!/usr/bin/env bash
# Builds the library and, optionally, the examples.
set -euo pipefail

cd "$(dirname "$0")/.."

echo "==> Library"
./mvnw -B clean verify

if [ "${1:-}" = "--with-examples" ]; then
  echo "==> Installing library for the examples"
  ./mvnw -B -DskipTests install

  for example in examples/*/; do
    if [ -f "$example/pom.xml" ]; then
      echo "==> $example"
      if [ -f "$example/package.json" ]; then
        (cd "$example" && npm ci && npm run build)
      fi
      ./mvnw -B -f "$example/pom.xml" verify
    fi
  done
fi

echo "Done."
