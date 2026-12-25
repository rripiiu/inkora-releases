# Dark surface verification

Run on a disposable Android 12+ test emulator with the signed INKORA 0.9.29
APK. The probes write fixture notebooks and replace appearance preferences in
the target app. The instrumentation APK must use the same signing certificate
as the app, so it can verify the actual release APK.

Compile `SurfaceProbe.java` and `../pen-slots/PenSlotProbe.java` with the
Android 36 SDK and Java 17. Package the classes with D8 (min API 29), link the
provided manifest with aapt2, and sign the instrumentation APK. Install the
release and instrumentation APKs together. Run these commands on a fresh
emulator instance:

```sh
adb shell wm user-rotation lock 0
adb shell am instrument -w -e phase portrait com.inkora.penslotstest/.SurfaceProbe
adb shell am instrument -w -e phase change com.inkora.penslotstest/.PenSlotProbe
adb shell am force-stop com.inkora.app
adb shell am instrument -w -e phase reopen com.inkora.penslotstest/.PenSlotProbe
adb shell wm user-rotation lock 1
adb shell am instrument -w -e phase landscape com.inkora.penslotstest/.SurfaceProbe
```

SurfaceProbe checks the four dark roles, paper colors, Pen Studio fill,
Arabic/English view direction, the light palette, and the solid/blur/reduced
transparency paths. Hardware blur tile count is reported separately. Captures
are software renders of the live Android view windows in app storage under
`files/surface-qa/`. They omit system UI and show the solid fallback when a
hardware-only backdrop is requested. Use an emulator with root access to
pull the captures or take device screenshots when the app is in the
desired state.

PenSlotProbe checks switching, stored and drawn color (including alpha),
stroke width and tool type, quick edits, the Pen Studio slot target while
another tool is active, and same-type profiles after a process restart.
