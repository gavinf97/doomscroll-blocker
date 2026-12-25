#!/usr/bin/env bash
# usage: stub.sh <package> <label>  ->  out/stub-<package>.apk
set -euo pipefail
cd "$(dirname "$0")/.."
JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
W=out/stub-$1; rm -rf "$W"; mkdir -p "$W/c"
cat > "$W/AndroidManifest.xml" <<X
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="$1">
<application android:label="$2"><activity android:name="stub.Stub" android:exported="true"><intent-filter>
<action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/>
</intent-filter></activity></application></manifest>
X
javac -nowarn -Xlint:-options -source 8 -target 8 -bootclasspath "$JAR" -d "$W/c" test/stub/Stub.java
dalvik-exchange --dex --min-sdk-version=26 --output="$W/classes.dex" "$W/c"
aapt package -f -M "$W/AndroidManifest.xml" -I "$JAR" --min-sdk-version 26 --target-sdk-version 34 -F "$W/raw.apk"
(cd "$W" && aapt add -k raw.apk classes.dex >/dev/null)
zipalign -f 4 "$W/raw.apk" "$W/a.apk"
apksigner sign --ks out/throwaway.p12 --ks-pass pass:throwaway --out "out/stub-$1.apk" "$W/a.apk"
