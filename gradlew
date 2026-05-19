#!/bin/sh
JAVA_HOME="${JAVA_HOME:-$HOME/tools/jdk17}"
GRADLE_BIN="${GRADLE_BIN:-$HOME/tools/gradle/bin/gradle}"
export JAVA_HOME
APP_HOME="$(cd "$(dirname "$0")" && pwd -P)"
exec "$GRADLE_BIN" -p "$APP_HOME" "$@"
