#!/usr/bin/env bash
# Build the ScoobyLawnchair release APK, check it's signed with Jamie's key, and keep a copy.
# Usage: scooby/build.sh            (needs keystore.properties -> ~/Keys/ScoobyLawnchair.keystore.properties)
set -euo pipefail
cd "$(dirname "$0")/.."

# SHA-256 of the ScoobyLawnchair signing certificate (public; created 2 Dec 2026).
EXPECTED_CERT="caafe66d8bbdec374cbf872f6f760726c7a9232fc73c2430a217e0486d3e1433"

export JAVA_HOME="${JAVA_HOME:-$(brew --prefix openjdk@17)/libexec/openjdk.jdk/Contents/Home}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
[ -r keystore.properties ] || { echo "keystore.properties missing: the build would fall back to a debug key" >&2; exit 1; }

./gradlew --quiet assembleLawnWithQuickstepGithubRelease

apk=$(ls -t build/outputs/apk/lawnWithQuickstepGithub/release/*.apk | head -1)
apksigner=$(ls -d "$ANDROID_HOME"/build-tools/*/apksigner | sort -V | tail -1)
cert=$("$apksigner" verify --print-certs "$apk" | awk -F': ' '/certificate SHA-256 digest/{print $2; exit}')
[ "$cert" = "$EXPECTED_CERT" ] || { echo "Wrong signer: $cert (expected $EXPECTED_CERT)" >&2; exit 1; }

mkdir -p scooby/builds
out="scooby/builds/ScoobyLawnchair-$(git describe --tags --always --dirty).apk"
cp "$apk" "$out"
echo "APK:     $out"
echo "Size:    $(du -h "$out" | cut -f1)"
echo "SHA-256: $(shasum -a 256 "$out" | cut -d' ' -f1)"
echo "Signer:  OK (ScoobyLawnchair key)"
