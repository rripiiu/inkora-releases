# INKORA 0.9.24 • code 56

Android Views, Java 17, package com.inkora.app, API 26–36. The project includes its original document and input engines. No destructive conversion of user files is required. Store a backup before testing on a primary device.

## Build

Use the app Gradle module with SDK 36 or run tools/build-024.sh under Bash with ANDROID_SDK_ROOT, Build Tools 35.0.0 and JDK 17. The standalone path emits an aligned unsigned package unless INKORA_KEYSTORE points to a signing key. Keep the key outside the repository. An upgrade of a release installation requires its original signing identity.

## Implementation map

- LibraryWorkspace holds the two browsing modes, saved rail preferences, content actions, and selected-page preview. A long press on the title in the grid opens a quick preview. Hold the cover or use the overflow control for file actions. In expanded navigation drag the expansion control horizontally to resize. Long press a folder for management.
- BoundCover combines 10 WebP relief maps with reusable vector plates. The 24 samples use reserved IDs in the existing coverStyle field. The app keeps user photos and existing cover resources. No per-document texture copies are needed.
- Dashboard uses the stored focus clock, local date keys, saved reviews and per-date tasks. Tap the clock for duration and use session options for breaks or linking a notebook.
- Appearance uses mode, optional preset background and independent accent. Saved combinations and favorites are local preferences.
- EditorStrip, EditorTitleLayer, FloatingTools and Nib change the controls around the existing pen engine. Autosave notifies the visible editor of queued writes and their results.
- UiPerformance adapts image sampling and motion. Page data and exports are independent of the UI profile.
- See verification for core test output and a timer test with injected clocks. Test files are excluded from production. See the accompanying Arabic report for verified paths and limitations.
