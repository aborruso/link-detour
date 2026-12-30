#!/usr/bin/env bash
# Debian/Ubuntu: apt install default-jdk-headless aapt apksigner zipalign dalvik-exchange libandroid-23-java
set -euo pipefail
cd "$(dirname "$0")"
JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
KEYS=$HOME/.config/link-detour # signing.jks and password: outside the project, see README
for f in signing.jks password; do
  [ -f "$KEYS/$f" ] || { echo "Missing $KEYS/$f: see \"Signing key\" in README.md" >&2; exit 1; }
done
rm -rf build; mkdir -p build/classes build/test
javac -nowarn --release 8 -d build/test src/io/github/aborruso/linkdetour/{Rule,Page}.java test/io/github/aborruso/linkdetour/RuleTest.java
java -cp build/test io.github.aborruso.linkdetour.RuleTest
mkdir -p build/gen
aapt package -f -m -J build/gen -M AndroidManifest.xml -S res -I "$JAR"
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d build/classes src/io/github/aborruso/linkdetour/*.java build/gen/io/github/aborruso/linkdetour/R.java
dalvik-exchange --dex --min-sdk-version=23 --output=build/classes.dex build/classes
aapt package -f -0 arsc -M AndroidManifest.xml -S res -I "$JAR" -F build/app.apk
(cd build && aapt add app.apk classes.dex >/dev/null)
zipalign -f -p 4 build/app.apk build/aligned.apk
apksigner sign --ks "$KEYS/signing.jks" --ks-pass "file:$KEYS/password" --out link-detour.apk build/aligned.apk
apksigner verify --verbose --min-sdk-version 23 link-detour.apk
