#!/usr/bin/env bash
# Checks that a released version is actually usable by someone else.
#
# The HTTP checks need only curl and run anywhere, including WSL where Java is usually absent.
# The isolated-repository resolution test needs Maven; when it is not available the script says
# how to run that part from PowerShell instead of failing.
set -uo pipefail

VERSION="${1:-}"
if [ -z "$VERSION" ]; then
  echo "usage: scripts/verify-release.sh <version>   e.g. scripts/verify-release.sh 1.0.0" >&2
  exit 1
fi

GROUP=io.github.jimmyferiawan
MODULES="javelin-inertia-core javelin-inertia-thymeleaf javelin-inertia-spring-boot-autoconfigure javelin-inertia-spring-boot-starter"
BASE="https://repo1.maven.org/maven2/io/github/jimmyferiawan"

fail=0

check() {
  if curl -fsSIL --max-time 30 "$1" >/dev/null 2>&1; then
    echo "  ok       $2"
  else
    echo "  MISSING  $1" >&2
    fail=1
  fi
}

echo "==> Artifacts for $VERSION"
for module in $MODULES; do
  for suffix in '.jar' '-sources.jar' '-javadoc.jar' '.pom'; do
    check "$BASE/$module/$VERSION/$module-$VERSION$suffix" "$module$suffix"
  done
done

echo "==> Parent POM"
check "$BASE/javelin-inertia-parent/$VERSION/javelin-inertia-parent-$VERSION.pom" \
      "javelin-inertia-parent.pom"

echo "==> Signatures"
for module in $MODULES; do
  check "$BASE/$module/$VERSION/$module-$VERSION.jar.asc" "$module jar.asc"
done

echo "==> Checksums"
for module in $MODULES; do
  check "$BASE/$module/$VERSION/$module-$VERSION.jar.sha1" "$module jar.sha1"
done

if [ "$fail" -ne 0 ]; then
  cat >&2 <<EOF

One or more artifacts are not on Maven Central yet.
Central can take 15-30 minutes to sync after you press Publish, and nothing is public until then.
If it has been longer, check the deployment status at https://central.sonatype.com/publishing
EOF
  exit 1
fi

echo "==> Isolated repository resolution"
if command -v java >/dev/null 2>&1 && { [ -x ./mvnw ] || command -v mvn >/dev/null 2>&1; }; then
  WORK=$(mktemp -d)
  trap 'rm -rf "$WORK"' EXIT

  cat > "$WORK/pom.xml" <<EOF
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>tmp</groupId>
    <artifactId>consumer</artifactId>
    <version>1</version>
    <dependencies>
        <dependency>
            <groupId>$GROUP</groupId>
            <artifactId>javelin-inertia-spring-boot-starter</artifactId>
            <version>$VERSION</version>
        </dependency>
    </dependencies>
</project>
EOF

  if ./mvnw -B -f "$WORK/pom.xml" -Dmaven.repo.local="$WORK/repo" dependency:resolve >/dev/null; then
    echo "  ok       starter and its transitive dependencies resolve from a clean repository"
  else
    echo "  FAILED   clean-repository resolution" >&2
    exit 1
  fi
else
  cat <<EOF
  skipped  no Java in this shell, so Maven cannot run here.
           Run the same check from PowerShell:

             \$tmp = New-Item -ItemType Directory -Force \$env:TEMP\\javelin-verify
             @"
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>tmp</groupId>
  <artifactId>consumer</artifactId>
  <version>1</version>
  <dependencies>
    <dependency>
      <groupId>$GROUP</groupId>
      <artifactId>javelin-inertia-spring-boot-starter</artifactId>
      <version>$VERSION</version>
    </dependency>
  </dependencies>
</project>
"@ | Set-Content \$tmp\\pom.xml
             .\\mvnw -B -f \$tmp\\pom.xml -Dmaven.repo.local=\$tmp\\repo dependency:resolve
EOF
fi

echo
echo "All published artifacts are present and signed."
