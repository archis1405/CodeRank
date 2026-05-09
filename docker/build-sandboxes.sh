#!/bin/bash
echo "Building sandbox images..."
docker build -t codex-java-sandbox:latest ./sandbox-images/java/
docker build -t codex-python-sandbox:latest ./sandbox-images/python/
docker build -t codex-cpp-sandbox:latest ./sandbox-images/cpp/
echo "All sandbox images built!"
