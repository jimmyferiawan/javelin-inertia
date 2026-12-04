#!/usr/bin/env bash
# Checks that a released version actually resolves from Maven Central, using a clean local
# repository so nothing cached from a previous build can hide a missing artifact.
set -euo pipefail

VERSION="${1:-}"
if [ -z "$VERSION" ]; then
  echo "usage: scripts/verify-release.sh <version>   e.g. scripts/verify-release.sh 1.0.0" >&2
  exit 1
fi

WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT

echo "==> Isolated Maven repository: $WORK/repo"

cat > "$WORK/pom.xml" <<EOF
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>tmp</groupId>
    <artifactId>consumer</artifactId>
    <version>1</version>
    <dependencies>
        <dependency>
            <groupId>io.github.jimmyferiawan</groupId>
            <artifactId>javelin-inertia-spring-boot-starter</artifactId>
            <version>$VERSION</version>
        </dependency>
    </dependencies>
</project>
EOF

./mvnw -B -f "$WORK/pom.xml" -Dmaven.repo.local="$WORK/repo" dependency:resolve

echo "==> Checking the four modules and their sources/javadoc artifacts"
for module in javelin-inertia-core javelin-inertia-thymeleaf \
              javelin-inertia-spring-boot-autoconfigure \
              javelin-inertia-spring-boot-starter; do
  base="https://repo1.maven.org/maven2/io/github/jimmyferiawan/$module/$VERSION"
  for suffix in '.jar' '-sources.jar' '-javadoc.jar' '.pom'; do
    url="$base/$module-$VERSION$suffix"
    if curl -fsSIL "$url" >/dev/null; then
      echo "  ok  $module$suffix"
    else
      echo "  MISSING $url" >&2
      exit 1
    fi
  done
done

echo "==> Checking signatures"
for module in javelin-inertia-core javelin-inertia-thymeleaf \
              javelin-inertia-spring-boot-autoconfigure \
              javelin-inertia-spring-boot-starter; do
  url="https://repo1.maven.org/maven2/io/github/jimmyferiawan/$module/$VERSION/$module-$VERSION.jar.asc"
  if curl -fsSIL "$url" >/dev/null; then
    echo "  ok  $module jar.asc"
  else
    echo "  MISSING $url" >&2
    exit 1
  fi
done

echo "All artifacts resolve from Maven Central."
