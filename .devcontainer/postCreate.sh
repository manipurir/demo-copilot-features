#!/usr/bin/env bash
set -e

echo "🚀 Setting up Spring Boot Dev Environment..."

# Ensure dependencies are installed
mvn -v || echo "⚠️ Maven not found"
java -version || echo "⚠️ Java not found"

# Download dependencies to speed up first build
./mvnw dependency:go-offline || mvn dependency:go-offline

# Optional: run initial tests to confirm setup
./mvnw test || true

echo "✅ Spring Boot DevContainer setup complete!"