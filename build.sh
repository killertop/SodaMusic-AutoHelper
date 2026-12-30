#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
: "${sdk:?Set ANDROID_HOME to your Android SDK directory}"
export PATH="$sdk/build-tools/35.0.1:$PATH"
jar="$sdk/platforms/android-35/android.jar"
mkdir -p build
tmp=$(mktemp -d build/tmp.XXXXXXXX)
trap 'rm -rf "$tmp"' EXIT
mkdir "$tmp/classes" "$tmp/dex"
aapt2 compile --dir res -o "$tmp/res.zip"
aapt2 link --java "$tmp" -o "$tmp/app.apk" -I "$jar" --manifest AndroidManifest.xml -A assets "$tmp/res.zip"
javac -encoding UTF-8 --release 11 -cp "$jar" -d "$tmp/classes" src/*.java "$tmp/local/soda/helper/R.java"
d8 --lib "$jar" --min-api 30 --output "$tmp/dex" "$tmp"/classes/local/soda/helper/*.class
zip -qj "$tmp/app.apk" "$tmp/dex/classes.dex"
zipalign -f 4 "$tmp/app.apk" "$tmp/aligned.apk"
# Generate a throwaway test key unless an external signing key was specified.
if [[ -z "${KEYSTORE:-}" ]]; then
  KEYSTORE="$tmp/test.jks"
  export STORE_PASS="$(openssl rand -hex 24)"
  keytool -genkeypair -alias test -keystore "$KEYSTORE" -storepass:env STORE_PASS \
    -keyalg RSA -validity 3650 -dname CN=Test
fi
out=build/SodaHelper.apk
apksigner sign --ks "$KEYSTORE" --ks-pass env:STORE_PASS --out "$out" "$tmp/aligned.apk"
apksigner verify --verbose "$out"
echo "$out"
