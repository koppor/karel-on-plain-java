#!/bin/sh
# Formats (or with --check: checks) the engine with Open Java Format (https://openjavaformat.dev), the Java formatter this project follows.
# Only the engine (src/karel/*.java): a formatter expands "import static karel.Karel.*;" to single imports, which the student files must keep.
# Usage: ./format.sh [--check]
set -e
VERSION=21.1.2
SHA256=fc8b52381c522edc7a1ca9fff6e28ff9a20f5d97485af3dd97bd0699cbc6fe20
JAR="${TMPDIR:-/tmp}/open-java-format-$VERSION-all.jar"
if [ ! -f "$JAR" ]; then
  curl -sSfL -o "$JAR.part" "https://github.com/openjavaformat/open-java-format/releases/download/$VERSION/open-java-format-$VERSION-all.jar"
  mv "$JAR.part" "$JAR"
fi
echo "$SHA256  $JAR" | sha256sum -c - >/dev/null
if [ "$1" = "--check" ]; then
  exec java -jar "$JAR" --dry-run --set-exit-if-changed src/karel/*.java
fi
exec java -jar "$JAR" --replace src/karel/*.java
