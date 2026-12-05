#!/usr/bin/env bash
# Same checks as .github/workflows/documentation.yml, runnable locally.
set -uo pipefail
cd "$(dirname "$0")/.."

fail=0

echo "==> Internal links"
find . -name '*.md' -not -path '*/node_modules/*' -not -path '*/target/*' > /tmp/javelin-files.txt
while IFS= read -r file; do
  dir=$(dirname "$file")
  grep -oE '\]\([^)#][^)]*\)' "$file" | sed -E 's/^\]\(//; s/\)$//' > /tmp/javelin-links.txt || true
  while IFS= read -r link; do
    case "$link" in
      http*|mailto:*) continue ;;
    esac
    target="${link%%#*}"
    [ -z "$target" ] && continue
    if [ ! -e "$dir/$target" ]; then
      echo "  broken: $file -> $link"
      fail=1
    fi
  done < /tmp/javelin-links.txt
done < /tmp/javelin-files.txt

echo "==> Configuration keys"
keys=$(grep -oE 'private (boolean|String) [a-zA-Z]+' \
  javelin-inertia-spring-boot-autoconfigure/src/main/java/io/github/jimmyferiawan/javelin/inertia/spring/InertiaProperties.java \
  | awk '{print $3}' \
  | sed -E 's/([a-z0-9])([A-Z])/\1-\2/g' \
  | tr 'A-Z' 'a-z' \
  | sort -u)
for key in $keys; do
  if ! grep -q -- "$key" docs/configuration.md; then
    echo "  undocumented: $key"
    fail=1
  fi
done
echo "  keys: $(echo $keys | tr '\n' ' ')"

echo "==> Version consistency"
version=$(bash scripts/project-version.sh)
echo "  root POM: $version"
for file in README.md docs/getting-started.md docs/installation.md \
            examples/vue-example/pom.xml examples/react-example/pom.xml; do
  [ -f "$file" ] || continue
  # Only the project version and the starter version, never plugin or dependency versions.
  while IFS= read -r quoted; do
    if [ "$quoted" != "$version" ]; then
      echo "  stale: $file quotes $quoted"
      fail=1
    fi
  done < <(grep -oE '<version>[0-9]+\.[0-9]+\.[0-9]+</version>|<javelin-inertia\.version>[^<]+</javelin-inertia\.version>' "$file" \
           | sed -E 's/<[^>]*>//g')
done
echo "  fix: bash scripts/sync-version.sh"

if [ "$fail" -ne 0 ]; then
  echo "FAILED"
  exit 1
fi
echo "OK"

