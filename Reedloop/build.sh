#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
bt=${BT:-${ANDROID_HOME:-}/build-tools/35.0.0}
api=${API:-${ANDROID_HOME:-}/platforms/android-35/android.jar}
build=$(mktemp -d)
trap 'rm -rf "$build"' EXIT
mkdir "$build/classes"
"$bt/aapt2" compile --dir res -o "$build/res.zip"
"$bt/aapt2" link -o "$build/app.apk" -I "$api" --manifest AndroidManifest.xml -A assets "$build/res.zip"
compiler=(javac)
if [[ -n ${ECJ:-} ]]; then compiler=(java -jar "$ECJ" -proc:none); fi
"${compiler[@]}" -source 8 -target 8 -bootclasspath "$api:$bt/core-lambda-stubs.jar" -d "$build/classes" Main.java RadioService.java
"$bt/d8" --lib "$api" --min-api 26 --output "$build" "$build"/classes/org/nuentoter/reedloop/*.class
(cd "$build"; zip -q app.apk classes.dex)
"$bt/zipalign" -f 4 "$build/app.apk" "$build/aligned.apk"
key=${KEYSTORE:-$HOME/.android/reedloop-debug.jks}
if [[ ! -f "$key" ]]; then
  mkdir -p "$(dirname "$key")"
  keytool -genkeypair -keystore "$key" -storepass android -keypass android -alias debug -keyalg RSA -validity 10000 -dname "CN=Reedloop Test"
fi
"$bt/apksigner" sign --ks "$key" --ks-pass pass:android --out Reedloop.apk "$build/aligned.apk"
"$bt/apksigner" verify --verbose Reedloop.apk
