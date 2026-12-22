#!/usr/bin/env bash
set -euo pipefail

OUTPUT_DIR="macrobenchmark/build/performance-environment"
mkdir -p "$OUTPUT_DIR"

adb shell cat /proc/cpuinfo > "$OUTPUT_DIR/cpuinfo.txt"
CPU_COUNT=$(
    adb shell cat /proc/cpuinfo \
        | tr -d '\r' \
        | awk '/^processor[[:space:]]*:/ { count++ } END { print count + 0 }'
)
printf 'Guest-visible CPU cores: %s\n' "$CPU_COUNT"
printf '%s\n' "$CPU_COUNT" > "$OUTPUT_DIR/cpu-count.txt"
if [ "$CPU_COUNT" -lt 2 ]; then
    echo "Benchmark refused: Android guest exposes fewer than two CPU cores."
    exit 1
fi

CPU_COUNT_PROPERTY=$(adb shell getprop ro.boot.qemu.cpu_count | tr -d '\r')
printf 'Emulator CPU count property: %s\n' "$CPU_COUNT_PROPERTY"
printf '%s\n' "$CPU_COUNT_PROPERTY" > "$OUTPUT_DIR/cpu-count-property.txt"

./gradlew :macrobenchmark:connectedBenchmarkAndroidTest --no-daemon
