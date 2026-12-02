#!/bin/bash
# Puts into libs/ what compat/BukkitEventsLib compiles against (compileOnly, never bundled): BukkitEventsLib-1.7.10-dev.jar - RedServer's
# BukkitEventsLib (github.com/RedServer/BukkitEventsLib, branch mc-1.7.10, tag v1.7.10-1.7, mod version 1.7) built from source, with
# MCP names - and bukkit-1.7.10-R0.1.jar, the Bukkit API the library ships in its lib/. The library's own Gradle build runs with the
# add-on's wrapper (the same ForgeGradle). The reobfuscated jar a server installs stays in <clone>/build/libs/BukkitEventsLib-1.7.10.jar.
# Usage: tools/bukkit_events_lib.sh [clone, default ~/mc/bukkit-events-lib; cloned when missing]
set -e
cd "$(dirname "$0")/.." || exit 1
ADDON=$(pwd)
SRC=${1:-$HOME/mc/bukkit-events-lib}
TAG=v1.7.10-1.7
[ -d "$SRC/.git" ] || git clone -q -b mc-1.7.10 https://github.com/RedServer/BukkitEventsLib.git "$SRC"
git -C "$SRC" fetch -q --tags origin || echo "offline: using the tags the clone has"
git -C "$SRC" checkout -q --detach "$TAG"
JAVA_HOME=${JAVA_HOME:-$HOME/mc/jdk8} "$ADDON/gradlew" --no-daemon -q -p "$SRC" build
mkdir -p "$ADDON/libs"
cp "$SRC/build/libs/BukkitEventsLib-1.7.10-dev.jar" "$SRC/lib/bukkit-1.7.10-R0.1.jar" "$ADDON/libs/"
echo "built $ADDON/libs/BukkitEventsLib-1.7.10-dev.jar, copied $ADDON/libs/bukkit-1.7.10-R0.1.jar"
echo "the server jar: $SRC/build/libs/BukkitEventsLib-1.7.10.jar"
