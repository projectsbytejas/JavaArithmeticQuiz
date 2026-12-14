#!/bin/sh
# Compiles the game into the "out" folder and starts it.
# Usage:  sh run.sh        (Linux / macOS)
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -d out src/*.java && java -cp out Main
