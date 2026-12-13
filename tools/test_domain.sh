#!/bin/sh
# Run the standalone domain tests with a JDK (does not build or run Minecraft).
set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT HUP INT TERM
javac --release 17 -d "$tmp" \
  "$root/src/main/java/vn/phongloixi/core/DestructionQueue.java" \
  "$root/src/test/java/vn/phongloixi/core/DestructionQueueTest.java"
java -cp "$tmp" vn.phongloixi.core.DestructionQueueTest
