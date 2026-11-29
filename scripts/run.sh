#!/bin/bash
# Compile and run the Course Registration System (Linux / macOS)
cd "$(dirname "$0")/.." || exit 1
mkdir -p out
javac -d out $(find src/crs -name "*.java") || exit 1
java -cp out crs.main.Main
