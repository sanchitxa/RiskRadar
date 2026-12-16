#!/bin/sh
# Compile and run RiskRadar (Linux / macOS). Needs a JDK and the MySQL Connector/J jar in lib/
cd "$(dirname "$0")"
mkdir -p out
javac -d out src/riskradar/*.java || exit 1
java -cp "out:lib/*" riskradar.Main
