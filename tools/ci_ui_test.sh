#!/usr/bin/env bash
# Entry point for the instrumented Compose tests on the emulator started by
# reactivecircus/android-emulator-runner.
#
# It runs the smoke tests plus the screenshot tour, then repeats the tour with
# the system font scale raised to 1.3x and 2.0x, and once more with the
# emulator switched to night mode so the dark glass and dark frozen headers are
# captured too. Every PNG goes to app/build/outputs/ui-screenshot, which the
# workflow uploads as an artifact.
set -o pipefail

cd "${GITHUB_WORKSPACE:-$(pwd)}"

pkg=com.hisnulmuslim.amharic.debug
runner="$pkg.test/androidx.test.runner.AndroidJUnitRunner"
external="/sdcard/Android/data/$pkg/files/screenshots"
out=app/build/outputs/ui-screenshot
mkdir -p "$out"

pull_screenshots() {
  adb pull "$external/." "$out/" >/dev/null 2>&1 || true
}

# Reruns only the screenshot tour on the installed APK: the app reads the
# current font scale and night mode when it is launched, so no rebuild needed.
run_tour() {
  adb shell am force-stop "$pkg" >/dev/null 2>&1 || true
  adb shell am instrument -w \
    -e class com.hisnulmuslim.amharic.ScreenshotTourTest \
    "$runner" >> instrument-tour.log 2>&1 || true
  pull_screenshots
}

set_font_scale() {
  adb shell settings put system font_scale "$1" >/dev/null 2>&1 || true
}

set_night_mode() {
  adb shell cmd uimode night "$1" >/dev/null 2>&1 || true
}

./gradlew --no-daemon connectedDebugAndroidTest --stacktrace 2>&1 | tee gradle-test.log
rc=$?

adb logcat -d > logcat.txt 2>/dev/null || true
pull_screenshots

# Some AGP versions uninstall the APKs after connectedDebugAndroidTest; the
# tour is rerun with `am instrument`, so make sure it is still installed.
if ! adb shell pm list instrumentation 2>/dev/null | grep -q "$pkg.test"; then
  ./gradlew --no-daemon installDebug installDebugAndroidTest >/dev/null 2>&1 || true
fi

# Light pass at raised text sizes (the 1.0x run already happened above).
for scale in 1.3 2.0; do
  set_font_scale "$scale"
  run_tour
done

# Dark pass: the app defaults to following the system theme, so night mode
# switches HisnulApp to its dark theme. 1.0x covers the dark glass screens and
# frozen headers, 2.0x the dark large-text layouts.
set_night_mode yes
set_font_scale 1.0
run_tour
set_font_scale 2.0
run_tour
set_night_mode no
set_font_scale 1.0

# Last resort: if no screenshot came out at all, grab whatever is on screen.
if ! ls "$out"/*.png >/dev/null 2>&1; then
  adb shell am force-stop "$pkg" || true
  adb shell am start -W -n "$pkg/com.hisnulmuslim.amharic.MainActivity" >/dev/null || true
  sleep 8
  adb exec-out screencap -p > "$out/home-light-1.0x.png" || true
fi

ls -l "$out" || true
if ! ls "$out"/*-dark-*.png >/dev/null 2>&1; then
  echo "warning: no dark-mode screenshots were captured" >&2
fi
exit "$rc"
