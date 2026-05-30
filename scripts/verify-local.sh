#!/usr/bin/env bash
set -euo pipefail

echo "== KMM metadata =="
./gradlew :composeApp:compileKotlinMetadata

echo "== Android debug =="
./gradlew :composeApp:assembleDebug

echo "== Desktop dry run =="
./gradlew :composeApp:desktopRun --dry-run

echo "== Web/Wasm dry run =="
./gradlew :composeApp:wasmJsBrowserDevelopmentRun --dry-run
