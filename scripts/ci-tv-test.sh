#!/bin/sh
# Dijalankan CI saat emulator Android TV sudah menyala.
# Uji remote, lalu buka aplikasi dan ambil screenshot, termasuk ketika test gagal.
PKG=com.whatskids.tv

adb logcat -c
./gradlew :app:connectedDebugAndroidTest
status=$?

echo "=== Hasil test ==="
find app/build/outputs/androidTest-results -name '*.xml' -exec cat {} +
echo "=== Crash ==="
adb logcat -d -b crash | tail -n 80

./gradlew -q :app:installDebug || exit 1
adb shell am start -W -n "$PKG/.MainActivity" || exit 1
sleep 5
adb exec-out screencap -p > whatskids-home.png
adb shell uiautomator dump /sdcard/ui.xml >/dev/null
echo "=== Layar Home ==="
adb shell cat /sdcard/ui.xml
echo

exit $status
