#!/usr/bin/env bash
# Requires JDK 17+, Gradle 8.11.1, Android SDK 36 and Google Maven access.
set -euo pipefail
cd "$(dirname "$0")/.."
"${INKORA_GRADLE:-gradle}" :app:assembleRelease
mkdir -p deliver
unsigned=app/build/outputs/apk/release/app-release-unsigned.apk
if [[ -n "${INKORA_KEYSTORE:-}" ]]; then
    sdk="${ANDROID_SDK_ROOT:-${ANDROID_HOME:?Set ANDROID_HOME}}"
    signer="$sdk/build-tools/36.0.0/apksigner"
    "$signer" sign --ks "$INKORA_KEYSTORE" --ks-pass "file:${INKORA_KEYSTORE_PASS_FILE:?}" \
        --out deliver/INKORA-0.9.40.apk "$unsigned"
    "$signer" verify --verbose --print-certs deliver/INKORA-0.9.40.apk
else
    cp "$unsigned" deliver/INKORA-0.9.40-unsigned.apk
fi
