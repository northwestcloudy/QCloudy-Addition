#!/usr/bin/env bash
set -euo pipefail

project_dir="$(cd "$(dirname "$0")/.." && pwd)"
cd "$project_dir"

build_target() {
    local minecraft_version="$1"
    local build_suffix="$2"
    ./gradlew --no-daemon clean test build prepareRelease \
        -Pminecraft_version="$minecraft_version" \
        -Ptarget_build_dir="build/$build_suffix"
}

release_channel="$({ sed -n 's/^release_channel=//p' gradle.properties | head -n 1; } \
    | tr -d '[:space:]' \
    | tr '[:upper:]' '[:lower:]')"

if [[ $# -gt 0 ]]; then
    for target in "$@"; do
        case "$target" in
            26.1.2|26.2|26.3) ;;
            *) echo "Unsupported Minecraft target: $target" >&2; exit 2 ;;
        esac
    done
    for target in "$@"; do
        build_target "$target" "$target"
    done
    exit
fi

if [[ "$release_channel" == "beta" || "$release_channel" == "release" ]]; then
    build_target "26.2" "26.2"
    build_target "26.3" "26.3"
    echo "Built Minecraft 26.2 and 26.3 in release/."
else
    build_target "26.3" "26.3"
    echo "Built Alpha for Minecraft 26.3 only in release/."
fi
