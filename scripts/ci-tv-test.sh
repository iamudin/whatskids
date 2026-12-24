#!/bin/sh
PKG=com.whatskids.tv
f() { adb shell uiautomator dump /sdcard/u.xml >/dev/null; adb shell cat /sdcard/u.xml | tr '>' '\n' | grep 'focused="true"' | grep -o 'resource-id="[^"]*"'; }
./gradlew -q :app:installDebug :app:installDebugAndroidTest || exit 1
adb logcat -c
adb shell am instrument -w -e class $PKG.FocusDiagnosticTest $PKG.test/androidx.test.runner.AndroidJUnitRunner
adb logcat -d -s WKDIAG:I
