#!/usr/bin/env sh
set -eu

MDK_URL='https://maven.minecraftforge.net/net/minecraftforge/forge/1.18.2-40.2.4/forge-1.18.2-40.2.4-mdk.zip'
MDK_SHA1='37e594ac8cd131af312ff55f1bb641e321b127f7'
TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

printf '%s\n' 'Downloading official Forge 1.18.2-40.2.4 MDK...'
curl -fL "$MDK_URL" -o "$TMP_DIR/mdk.zip"

echo "$MDK_SHA1  $TMP_DIR/mdk.zip" | sha1sum -c -
unzip -q "$TMP_DIR/mdk.zip" -d "$TMP_DIR/mdk"

mkdir -p gradle/wrapper
cp "$TMP_DIR/mdk/gradlew" ./gradlew
cp "$TMP_DIR/mdk/gradlew.bat" ./gradlew.bat
cp "$TMP_DIR/mdk/gradle/wrapper/gradle-wrapper.jar" ./gradle/wrapper/gradle-wrapper.jar
cp "$TMP_DIR/mdk/gradle/wrapper/gradle-wrapper.properties" ./gradle/wrapper/gradle-wrapper.properties
chmod +x ./gradlew

printf '%s\n' 'Gradle wrapper installed. Run: ./gradlew build'
