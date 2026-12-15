#!/bin/bash
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
find src -name "*.java" -print0 | xargs -0 javac -encoding UTF-8 -cp "lib/*" -d out
java -cp "out:lib/*" com.milyoner.Main
