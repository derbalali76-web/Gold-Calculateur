#!/usr/bin/env bash
# Runs inside the emulator: install, run ScreenshotTest with a HARD timeout, collect PNGs + logs. Never hangs the job.
set -u
mkdir -p shots; date > shots/log.txt
timeout -s KILL 600 ./gradlew :app:installDebug :app:installDebugAndroidTest --stacktrace > shots/gradle.txt 2>&1 || true
tail -5 shots/gradle.txt; date >> shots/log.txt
timeout -s KILL 300 adb shell am instrument -w -e class com.goldcalculateur.app.ScreenshotTest \
  com.goldcalculateur.app.test/androidx.test.runner.AndroidJUnitRunner > shots/instr.txt 2>&1
echo "instrument exit: $?" >> shots/log.txt
cat shots/instr.txt | tail -30
timeout 30 adb shell am force-stop com.goldcalculateur.app || true
timeout 30 adb logcat -d -t 800 > shots/logcat.txt 2>&1 || true
timeout 60 adb pull /sdcard/Android/data/com.goldcalculateur.app/files/. shots/ || true
date >> shots/log.txt
ls -la shots
exit 0
