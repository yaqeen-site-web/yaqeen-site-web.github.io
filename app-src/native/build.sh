#!/bin/bash
# Builds the debug-signed test APK for the native Yaqeen app.
# No Gradle, no AndroidX: aapt2 + javac + d8 + zipalign + apksigner straight from the SDK.
set -e
N="$(cd "$(dirname "$0")" && pwd)"
W="$HOME/work"
BT="$W/sdk/build-tools/36.0.0"
AJ="$W/sdk/platforms/android-36/android.jar"
J="$W/jdk/bin"
OUT="$W/build"
VC="${1:-4}"
VN="${2:-2.0}"
rm -rf "$OUT"; mkdir -p "$OUT/res" "$OUT/gen" "$OUT/classes" "$OUT/dex"
command -v python3 >/dev/null || { echo "python3 is required for the asset check"; exit 1; }
python3 "$N/tools/check_assets.py" "$N/assets"
"$BT/aapt2" compile --dir "$N/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$AJ" \
  --manifest "$N/AndroidManifest.xml" \
  -R "$OUT/res.zip" --java "$OUT/gen" \
  -A "$N/assets" \
  --min-sdk-version 24 --target-sdk-version 35 \
  --version-code "$VC" --version-name "$VN" \
  --auto-add-overlay
"$J/javac" -encoding UTF-8 -nowarn -source 11 -target 11 -classpath "$AJ" \
  -d "$OUT/classes" $(find "$N/src" "$OUT/gen" -name '*.java')
"$BT/d8" --min-api 24 --lib "$AJ" --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
cd "$OUT"
cp base.apk unsigned.apk
zip -q -j unsigned.apk dex/classes.dex
"$BT/zipalign" -f 4 unsigned.apk aligned.apk
KS="$HOME/.android/debug.keystore"
[ -f "$KS" ] || "$J/keytool" -genkeypair -keystore "$KS" -storepass android -keypass android \
  -alias androiddebugkey -dname "CN=Android Debug,O=Android,C=US" -keyalg RSA -keysize 2048 -validity 10000
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey --out app-debug.apk aligned.apk
echo "BUILD_OK $OUT/app-debug.apk $(stat -c%s "$OUT/app-debug.apk") bytes"
