#!/usr/bin/env bash
# Read-only performance sampling on a dedicated Android test installation.
# The script closes/restarts the app. Start from a saved, unlocked test library.
set -euo pipefail
pkg=com.inkora.app
adb shell "dumpsys package $pkg | grep versionName; wm size; wm density; getprop ro.product.model"
adb shell "am force-stop $pkg; am start -W -n $pkg/.MainActivity"
sleep 8
adb shell "dumpsys gfxinfo $pkg reset >/dev/null; for i in 1 2 3; do input swipe 524 586 524 200 400; sleep 1; done; dumpsys gfxinfo $pkg; dumpsys meminfo $pkg; input keyevent HOME; sleep 2"
adb shell "am start -W -n $pkg/.MainActivity"
