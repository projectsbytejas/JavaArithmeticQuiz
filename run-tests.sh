#!/bin/sh
# Compiles the game and the self-test, then runs the self-test.
# Usage:  sh run-tests.sh        (Linux / macOS)
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -d out src/*.java test/*.java && java -cp out GameSelfTest
