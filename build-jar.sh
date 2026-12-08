#!/usr/bin/env bash
set -euo pipefail
java -version
mvn clean package
echo "Built: target/TuronCraftCosmetics-1.0.0.jar"
