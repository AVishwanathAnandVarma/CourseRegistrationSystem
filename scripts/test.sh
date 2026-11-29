#!/bin/bash
# Compile everything (including tests) and run the 22 test cases
cd "$(dirname "$0")/.." || exit 1
mkdir -p out
javac -d out $(find src -name "*.java") || exit 1
java -cp out crs.test.TestRunner
