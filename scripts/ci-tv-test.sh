#!/bin/sh
# Dijalankan CI saat emulator Android TV sudah menyala.
# Menjalankan uji remote (REPEAT kali) lalu mengambil gambar setiap layar.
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

echo "=== Suara di emulator ==="
adb logcat -d -s WKSUARA:I | grep WKSUARA

# Gambar dan susunan setiap layar yang disimpan oleh test.
adb pull "/sdcard/Android/data/$PKG/files/layar" layar
python3 scripts/ringkas-layar.py layar

echo "=== Build rilis, tanpa internet ==="
python3 scripts/uji-rilis.py app/build/outputs/apk/release/app-release.apk || status=1

exit $status
