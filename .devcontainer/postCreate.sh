#!/usr/bin/env bash
set -e

echo "🚀 Setting up Spring Boot Dev Environment (Gradle)..."

# Ensure Gradle is available
gradle -v || echo "⚠️ Gradle not found"

# Download dependencies to warm up Gradle cache
./gradlew --no-daemon build -x test || true

# Optional: run tests to confirm setup
./gradlew --no-daemon test || true

echo "✅ Spring Boot Gradle DevContainer setup complete!"