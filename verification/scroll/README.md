# Continuous scroll comparison

Use an isolated Android device or emulator and a release build. The fixture writes a deterministic 24-page notebook with blank pages, handwritten-style vector strokes, highlighter, shapes and four unique image assets. Its original page data remains editable.

1. Generate fixture files with `python3 fixture.py output-dir`. Install those files in the disposable application's notebooks directory. Reset the disposable notebook to the same fixture before each run, allowing the app to retain its regular permissions.
2. Build ScrollProbe.java and AndroidManifest.xml as a separate instrumentation APK. Sign that test APK with the same certificate as the target build. This test is separate from the distributed app.
3. Run `adb shell am instrument -w -e phase before -e minutes 0 com.inkora.scrolltest/.ScrollProbe` for the reference APK and repeat with `phase after` after upgrading. Use 20 minutes in a separate endurance run. The probe dispatches synthetic touch and stylus events through the live editor view. It uses the app's continuous viewport, path, canvas, and save mechanisms. The normal measurement uses scale 1.04 and the zoomed measurement uses 1.58 for the 800 × 1100 document.
4. Read the per-scenario Android FrameMetrics values in `files/scroll-before.txt` and `files/scroll-after.txt` in the isolated app sandbox. Each CSV row lists total time, main-thread drawing, and command issue time in nanoseconds. On a physical 60 Hz device compare P95 and the share of frames exceeding 16.7 ms. Also capture `gfxinfo`, `meminfo`, and a trace and compare retained memory after closing the editor.
5. Repeat manually on the MatePad across slow drag, fling, reversal and pinch. Verify the first stroke after fling with a physical pen. Also exercise split panes, PDF markup, selection, page reorder and highlighter composition. Keep the screen dimensions, playback sequence and starting fixture identical across versions.

Do not install the fixture or the instrumentation APK on a production copy with personal files. Device-side P95 differs from physical device measurements when CPU or GPU functions are emulated.
