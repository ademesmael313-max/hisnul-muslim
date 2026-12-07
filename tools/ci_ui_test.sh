#!/usr/bin/env bash
# Entry point for the instrumented Compose tests on the emulator started by
# reactivecircus/android-emulator-runner.
#
# It runs the smoke tests plus the screenshot tour, then repeats the tour with
# the system font scale raised to 1.3x and 2.0x so the large-text layouts are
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

./gradlew --no-daemon connectedDebugAndroidTest --stacktrace 2>&1 | tee gradle-test.log
rc=$?

adb logcat -d > logcat.txt 2>/dev/null || true
pull_screenshots

# Re-run only the screenshot tour at raised text sizes: no rebuild, and the
# app reads the new font scale on launch.
for scale in 1.3 2.0; do
  adb shell settings put system font_scale "$scale" >/dev/null 2>&1 || true
  adb shell am force-stop "$pkg" >/dev/null 2>&1 || true
  adb shell am instrument -w \
    -e class com.hisnulmuslim.amharic.ScreenshotTourTest \
    "$runner" > "instrument-$scale.log" 2>&1 || true
  pull_screenshots
done
adb shell settings put system font_scale 1.0 >/dev/null 2>&1 || true

# Last resort: if no screenshot came out at all, grab whatever is on screen.
if ! ls "$out"/*.png >/dev/null 2>&1; then
  adb shell am force-stop "$pkg" || true
  adb shell am start -W -n "$pkg/com.hisnulmuslim.amharic.MainActivity" >/dev/null || true
  sleep 8
  adb exec-out screencap -p > "$out/home-1.0x.png" || true
fi

ls -l "$out" || true
exit "$rc"
