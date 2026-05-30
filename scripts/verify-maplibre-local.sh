#!/usr/bin/env bash
set -euo pipefail

echo "== Metadata compile =="
./gradlew :composeApp:compileKotlinMetadata

echo "== Android debug build =="
./gradlew :composeApp:assembleDebug

echo "== Desktop dry run =="
./gradlew :composeApp:desktopRun --dry-run

echo "== iOS framework tasks =="
./gradlew :composeApp:podspec

echo "== Wasm fallback dry run =="
./gradlew :composeApp:wasmJsBrowserDevelopmentRun --dry-run
