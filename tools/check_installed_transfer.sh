#!/usr/bin/env bash
# Run only on a fresh CI emulator. Local synthetic source, never distributed.
set -euo pipefail
app=com.antiskuf.app.personal.v031coach
old=com.antiskuf.app.personal.migration
test "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = 1
work=$(mktemp -d)
catalog=AntiskufClean/app/src/main/java/com/antiskuf/app/ExerciseMedia.java
grep -oE '^ item\("[a-zA-Z0-9_-]+"' "$catalog" | cut -d'"' -f2 | sed -n '1,32p' > "$work/ids"
cp AntiskufClean/app/src/main/assets/cards/pull.png "$work/alt.jpg"
cd "$work"
test "$(wc -l < ids)" -eq 32
tools="$ANDROID_HOME/build-tools/35.0.0"
cat > AndroidManifest.xml <<MANIFEST
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="$old" android:versionCode="35" android:versionName="0.30.3">
    <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="34"/>
    <application android:hasCode="false" android:label="Fixture"/>
</manifest>
MANIFEST
mkdir -p assets/personal
echo 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=' | base64 -d > assets/personal/approved_hero.jpg
while read -r id; do
    mkdir -p "assets/frames/$id"
    cp assets/personal/approved_hero.jpg "assets/frames/$id/0.jpg"
    cp alt.jpg "assets/frames/$id/1.jpg"
done < ids
"$tools/aapt" package -f -M AndroidManifest.xml -I "$ANDROID_HOME/platforms/android-35/android.jar" -A assets -F fixture-unsigned.apk
"$tools/zipalign" -f 4 fixture-unsigned.apk aligned.apk
keytool -genkeypair -keystore throwaway.jks -alias test -storepass android -keypass android -keyalg RSA -validity 1 -dname CN=Fixture
"$tools/apksigner" sign --ks throwaway.jks --ks-pass pass:android --out fixture.apk aligned.apk
adb install fixture.apk
adb shell am force-stop "$app"
adb shell am start -W -n "$app/com.antiskuf.app.MainActivity"
for attempt in {1..30}; do
    if adb shell run-as "$app" test -f files/migrated_media/personal/approved_hero.jpg; then break; fi
    sleep 1
done
adb exec-out run-as "$app" cat files/migrated_media/personal/approved_hero.jpg | cmp - assets/personal/approved_hero.jpg
adb exec-out run-as "$app" find files/migrated_media/frames -type f | sort > actual
find assets/frames -type f | sed 's@^assets/@files/migrated_media/@' | sort > expected
diff -u expected actual
adb shell pm path "$old" | grep 'package:'
adb shell am force-stop "$app"
adb shell am start -W -n "$app/com.antiskuf.app.MainActivity"
sleep 3
adb shell pidof "$app"
adb exec-out run-as "$app" cat shared_prefs/media.xml | grep '0.30.3.*32'
echo 'Auto-transfer OK, original package still installed, 32 synthetic frame sets preserved across restart'
