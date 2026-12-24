#!/bin/sh
PKG=com.whatskids.tv
f() { adb shell uiautomator dump /sdcard/u.xml >/dev/null; adb shell cat /sdcard/u.xml | tr '>' '\n' | grep 'focused="true"' | grep -o 'resource-id="[^"]*"'; }
./gradlew -q :app:installDebug :app:installDebugAndroidTest || exit 1
for n in 1 2 3; do
  echo "== HASIL am start ke-$n"; adb shell am force-stop $PKG; adb shell am start -W -n $PKG/.MainActivity >/dev/null; sleep 3
  adb shell dumpsys input | grep -iE 'touchmode' | head -3
  echo "HASIL awal $(f)"
  for k in 1 2 3; do adb shell input keyevent KEYCODE_DPAD_RIGHT; sleep 1; echo "HASIL kanan$k $(f)"; done
done
adb logcat -c
adb shell am instrument -w -e class $PKG.FocusDiagnosticTest $PKG.test/androidx.test.runner.AndroidJUnitRunner
adb logcat -d -s WKDIAG:I
