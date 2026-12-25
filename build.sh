#!/usr/bin/env bash
# Builds out/ease-off.apk with no Gradle and no dependencies.
# Needs: apt install default-jdk aapt apksigner zipalign dalvik-exchange libandroid-23-java
# Signing: set KEYSTORE and KEYSTORE_PASS, or a throwaway key is made.
set -euo pipefail
cd "$(dirname "$0")"
VERSION_CODE=${VERSION_CODE:-1}
VERSION_NAME=${VERSION_NAME:-1.0}
JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
rm -rf out && mkdir -p out/gen out/classes out/test

aapt package -f -m -J out/gen -M src/main/AndroidManifest.xml -S src/main/res -I "$JAR" \
  --min-sdk-version 26 --target-sdk-version 35 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" -F out/raw.apk
javac -nowarn -Xlint:-options -encoding UTF-8 -source 8 -target 8 -bootclasspath "$JAR" -d out/classes \
  $(find src/main/java out/gen -name '*.java')
javac -nowarn -Xlint:-options -encoding UTF-8 -source 8 -target 8 -cp "out/classes:$JAR" -d out/test src/test/*.java
java -cp out/classes:out/test io.github.gavinf97.easeoff.EngineTest

dalvik-exchange --dex --min-sdk-version=26 --output=out/classes.dex out/classes
(cd out && aapt add -k raw.apk classes.dex >/dev/null)
zipalign -f -p 4 out/raw.apk out/aligned.apk
if [ -z "${KEYSTORE:-}" ]; then
  KEYSTORE=out/throwaway.p12; KEYSTORE_PASS=throwaway
  keytool -genkeypair -keystore $KEYSTORE -storetype PKCS12 -storepass $KEYSTORE_PASS -alias easeoff \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Ease Off test" 2>/dev/null
fi
export KEYSTORE_PASS
apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYSTORE_PASS --out out/ease-off.apk out/aligned.apk
apksigner verify --min-sdk-version 26 out/ease-off.apk
ls -l out/ease-off.apk
