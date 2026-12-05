#!/usr/bin/env bash
# Prints the project version from the root POM.
#
# Parsed rather than read through Maven, so this works in a shell without a JDK (WSL, for
# example) and stays fast in the documentation checks.
set -euo pipefail
cd "$(dirname "$0")/.."

awk '
  /<artifactId>javelin-inertia-parent<\/artifactId>/ { found = 1; next }
  found && /<version>/ { gsub(/.*<version>|<\/version>.*/, ""); print; exit }
' pom.xml
