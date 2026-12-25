#!/usr/bin/env bash
# Drives the real APK on an emulator (1080x2400, 420 dpi) and takes screenshots.
set -uo pipefail
S=out/shots; mkdir -p $S; ME=io.github.gavinf97.easeoff
shot() { adb exec-out screencap -p > "$S/$1.png"; echo "$1: $(front)"; }
front() { adb shell dumpsys activity activities | grep -m1 -E 'topResumedActivity|mResumedActivity' | grep -oE '[a-z][A-Za-z0-9_.]+/[A-Za-z0-9_.]+' | head -1; }
open() { adb shell monkey -p "$1" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; }
overlay() { adb shell dumpsys window windows | grep -c 'Window{.* Ease Off}'; }
check() { if [ "$2" = "$3" ]; then echo "PASS $1"; else echo "FAIL $1 (got '$2', wanted '$3')"; echo x >> out/failed; fi; }
rm -f out/failed
adb shell pm list packages | grep -E 'chrome|youtube'
for a in com.instagram.android com.amazon.kindle com.facebook.katana; do adb install -r out/stub-$a.apk; done
for a in com.google.android.youtube com.android.chrome; do
  adb shell pm list packages | grep -q "$a\$" || adb install -r out/stub-$a.apk; done
adb install -r out/ease-off.apk
adb logcat -c
open $ME; sleep 4; shot 01-setup
adb shell settings put secure enabled_accessibility_services $ME/$ME.WatchService
adb shell settings put secure accessibility_enabled 1
sleep 2; adb shell input keyevent HOME; sleep 2

open com.instagram.android; sleep 3; shot 02-pause; check "pause shows on Instagram" "$(overlay | sed 's/[1-9][0-9]*/yes/')" yes
adb shell input tap 540 2214; sleep 1; check "can't skip the wait" "$(overlay | sed 's/[1-9][0-9]*/yes/')" yes
sleep 9; shot 03-pause-done
adb shell input tap 300 1888; sleep 3; shot 04-kindle; check "Kindle opens" "$(front | cut -d/ -f1)" com.amazon.kindle
check "pop-up gone" "$(overlay)" 0
adb shell input keyevent HOME; sleep 2
open com.facebook.katana; sleep 3; shot 05-facebook; adb shell input keyevent BACK; sleep 2
check "Back leaves Facebook" "$(front | grep -c katana)" 0; check "pop-up gone after Back" "$(overlay)" 0
open com.instagram.android; sleep 3; adb shell input tap 800 1888; sleep 3; shot 05b-exercise
check "exercise card over home" "$(front | grep -c instagram)-$(overlay | sed 's/[1-9][0-9]*/yes/')" 0-yes
adb shell input keyevent BACK; sleep 2; check "exercise card closes" "$(overlay)" 0
adb install -r out/stub-com.fitbit.FitbitMobile.apk
open com.instagram.android; sleep 3; adb shell input tap 800 1888; sleep 3
check "Exercise opens Google Health" "$(front | cut -d/ -f1)-$(overlay)" com.fitbit.FitbitMobile-0
adb shell input keyevent HOME; sleep 2
open $ME; sleep 3; adb shell input swipe 540 1900 540 300 200; sleep 2; adb shell input tap 540 2030; sleep 3; shot 05c-picker
adb shell input tap 540 1000; sleep 3; adb shell input swipe 540 1900 540 300 200; sleep 2; shot 05d-added
if [ "${1:-full}" = full ]; then
sleep 31
open com.instagram.android; sleep 14; adb shell input tap 540 2214; sleep 2; check "Yes lets you in" "$(front | cut -d/ -f1)-$(overlay)" com.instagram.android-0
sleep 170; check "no prompt before 3 min" "$(overlay)" 0
sleep 14; shot 06-instagram-3min; check "prompt at 3 min" "$(overlay | sed 's/[1-9][0-9]*/yes/')" yes
adb shell input tap 540 2187; sleep 2; check "one more minute" "$(overlay)" 0
sleep 62; shot 07-again; check "prompt a minute later" "$(overlay | sed 's/[1-9][0-9]*/yes/')" yes
adb shell input tap 540 1867; sleep 2; check "Close goes home" "$(front | grep -c instagram)-$(overlay)" 0-0
adb shell cmd uimode night yes; sleep 2
open com.google.android.youtube; sleep 5; check "YouTube opens freely" "$(overlay)" 0
sleep 300; shot 08-youtube-5min; check "YouTube prompt at 5 min" "$(overlay | sed 's/[1-9][0-9]*/yes/')" yes
adb shell input keyevent BACK; sleep 2
open com.android.chrome; sleep 5; shot 09-chrome; check "Chrome opens freely" "$(overlay)" 0
sleep 299; shot 10-chrome-5min; check "Chrome prompt at 5 min" "$(overlay | sed 's/[1-9][0-9]*/yes/')" yes
adb shell input keyevent BACK; sleep 2
fi
open $ME; sleep 3; shot 11-home-dark
adb shell am force-stop com.instagram.android
adb shell cmd uimode night no; sleep 3; shot 12-home-light
adb shell input swipe 540 1900 540 300 200; sleep 2; shot 13-home-bottom
adb logcat -d | grep -E "AndroidRuntime|FATAL" | head -60
check "no crashes" "$(adb logcat -d | grep -c "Process: $ME")" 0
[ ! -f out/failed ]
