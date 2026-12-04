#!/usr/bin/env bash
# Sets the release version, verifies, signs and publishes to the Maven Central Portal.
#
# Requirements:
#   GPG_PRIVATE_KEY and GPG_PASSPHRASE in the environment (or a local gpg key)
#   CENTRAL_USERNAME and CENTRAL_PASSWORD for the Sonatype Central Portal
set -euo pipefail

cd "$(dirname "$0")/.."

VERSION="${1:-}"
if ! printf '%s' "$VERSION" | grep -Eq '^[0-9]+\.[0-9]+\.[0-9]+$'; then
  echo "usage: scripts/release.sh <semantic-version>   e.g. scripts/release.sh 1.0.0" >&2
  exit 1
fi

if [ -n "$(git status --porcelain)" ]; then
  echo "working tree is not clean; commit or stash first" >&2
  exit 1
fi

echo "==> Setting version $VERSION"
./mvnw -B versions:set -DnewVersion="$VERSION" -DgenerateBackupPoms=false

echo "==> Verifying"
./mvnw -B verify

echo "==> Signing and publishing"
./mvnw -B -Prelease deploy -DskipTests

echo "==> Tagging"
git commit -am "release: v$VERSION"
git tag "v$VERSION"
echo "Tag v$VERSION created locally. Push it with: git push origin v$VERSION"