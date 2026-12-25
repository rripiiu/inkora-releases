#!/usr/bin/env bash
# Requires JDK 17, Android SDK 36 with build-tools 35.0.0, zip and unzip.
set -eu
cd "$(dirname "$0")/.."
src=$PWD
w=$(mktemp -d)
trap 'rm -rf "$w"' EXIT
bt="${ANDROID_SDK_ROOT:?}/build-tools/${BUILD_TOOLS:-35.0.0}"
sdk="$ANDROID_SDK_ROOT/platforms/android-36/android.jar"
mkdir -p deliver
mkdir -p "$w"/{gen,classes,dex,dep/pdf,dep/ocr,package/lib}
unzip -qo "$src"/app/libs/pdf*.aar -d "$w/dep/pdf"
unzip -qo "$src"/app/libs/tesseract*.aar -d "$w/dep/ocr"
"$bt/aapt2" compile --dir "$src/app/src/main/res" -o "$w/res.zip"
"$bt/aapt2" link -I "$sdk" --manifest "$src/app/src/main/AndroidManifest.xml" --java "$w/gen" --min-sdk-version 26 --target-sdk-version 36 --version-code 69 --version-name 0.9.37 -A "$src/app/src/main/assets" -A "$w/dep/pdf/assets" -o "$w/base.apk" "$w/res.zip"
find "$src/app/src/main/java" "$src/core-ink/src/main/java" "$w/gen" -name '*.java' > "$w/java.txt"
jars=("$w"/dep/*/classes.jar "$src"/app/libs/*.jar)
sed -i 's/^/"/;s/$/"/' "$w/java.txt"
javac -source 17 -target 17 -encoding UTF-8 -cp "$sdk$(printf ':%s' "${jars[@]}")" -d "$w/classes" @"$w/java.txt"
jar cf "$w/app.jar" -C "$w/classes" .
"$bt/d8" -JXmx900m --thread-count 2 --lib "$sdk" --min-api 26 --output "$w/dex" "$w/app.jar" "${jars[@]}"
cp "$w"/dex/*.dex "$w/package"
cp -r "$w/dep/ocr/jni/." "$w/package/lib/"
cp "$w/base.apk" "$w/unsigned.apk"
(cd "$w/package" && zip -q -0 -r "$w/unsigned.apk" .)
"$bt/zipalign" -f -p 4 "$w/unsigned.apk" "$w/aligned.apk"
if [[ -n "${INKORA_KEYSTORE:-}" ]]; then
    "$bt/apksigner" sign --ks "$INKORA_KEYSTORE" --ks-pass "file:$INKORA_KEYSTORE_PASS_FILE" --out deliver/INKORA-0.9.37.apk "$w/aligned.apk"
    "$bt/apksigner" verify --verbose --print-certs deliver/INKORA-0.9.37.apk
else
    cp "$w/aligned.apk" deliver/INKORA-0.9.37-unsigned.apk
fi
