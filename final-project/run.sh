#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
find src test -name '*.java' > out/sources.txt
if command -v javac >/dev/null 2>&1; then
    javac -encoding UTF-8 -d out @out/sources.txt
else
    java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d out @out/sources.txt
fi
if [ "${1:-}" = "--test" ]; then
    java -cp out learnhub.ProjectTest
else
    java -cp out learnhub.Main "$@"
fi
