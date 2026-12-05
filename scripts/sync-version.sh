#!/usr/bin/env bash
# Propagates the version from the root POM to every file that quotes it.
#
# The root POM is the single source of truth. Maven modules inherit it, examples and the
# documentation cannot, so they are rewritten here.
#
# Not touched on purpose:
#   docs/rendering.md and TASK.md quote an *asset* version in the page payload, not this version.
set -euo pipefail
cd "$(dirname "$0")/.."

version="${1:-}"
if [ -z "$version" ]; then
  version=$(bash scripts/project-version.sh)
fi

if ! printf '%s' "$version" | grep -Eq '^[0-9]+\.[0-9]+\.[0-9]+(-[A-Za-z0-9.]+)?$'; then
  echo "not a version: '$version'" >&2
  exit 1
fi

files="
README.md
docs/getting-started.md
docs/installation.md
examples/vue-example/pom.xml
examples/react-example/pom.xml
"

for file in $files; do
  [ -f "$file" ] || continue
  sed -i -E \
    -e "s|<version>[0-9]+\.[0-9]+\.[0-9]+(-[A-Za-z0-9.]+)?</version>|<version>$version</version>|g" \
    -e "s|<javelin-inertia\.version>[^<]+</javelin-inertia\.version>|<javelin-inertia.version>$version</javelin-inertia.version>|g" \
    "$file"
done

echo "version $version written to:" $files
