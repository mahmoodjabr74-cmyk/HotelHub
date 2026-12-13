#!/bin/sh
# Builds without Maven: compiles everything under src/main/java into out/
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src/main/java -name "*.java")
echo "Build OK -> out/"
