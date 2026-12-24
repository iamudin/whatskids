#!/bin/sh
# Dijalankan CI saat emulator Android TV sudah menyala.
# Uji remote (REPEAT kali), lalu buka aplikasi dan ambil screenshot, termasuk ketika test gagal.
PKG=com.whatskids.tv
status=0

./gradlew :app:installDebug :app:installDebugAndroidTest || exit 1
adb logcat -c

i=1
while [ "$i" -le "${REPEAT:-1}" ]; do
    echo "=== Uji remote ke-$i ==="
    adb shell am instrument -w "$PKG.test/androidx.test.runner.AndroidJUnitRunner" | tee test-remote.txt
    if ! grep -q '^OK (' test-remote.txt; then
        status=1
        adb shell dumpsys window | grep -E 'mCurrentFocus|mFocusedApp'
        adb exec-out screencap -p > "gagal-$i.png"
    fi
    i=$((i + 1))
done

echo "=== Crash dan ANR ==="
adb logcat -d -b crash | tail -n 80
adb logcat -d | grep -E 'ANR in' | tail -n 10

adb shell am start -W -n "$PKG/.MainActivity" || exit 1
sleep 5
adb exec-out screencap -p > whatskids-home.png

exit $status
