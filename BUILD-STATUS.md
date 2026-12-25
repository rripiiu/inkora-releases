# INKORA — native Android integration checkpoint 02

Development build 0.1.0-dev, not a production release. This integrates the original viewport controller with a native Android Activity and View. Includes local notebooks, versioned atomic saves, pressure-aware strokes, stroke eraser, highlighter, colors, undo/redo, page management, PDF import and flattened export, Arabic/English labels, and full/partial canvas lock.

## Build

Install Android Studio, JDK 17, SDK API 36, and Gradle 8.11.1 (AGP 8.10.1). Open the project and run `gradle :app:assembleDebug`. No wrapper binary is bundled because distribution download timed out. Expected output after a successful build: `app/build/outputs/apk/debug/app-debug.apk`.

## Verification and limitations

Verified: Java compilation with Eclipse ECJ, Android SDK 36 D8 dexing and AAPT2 resource packaging, zipalign, APK signing, signature verification (v2/v3), manifest inspection (min SDK 26, target 36), and viewport unit tests. Gradle distribution remains unavailable; APK was built directly via the SDK toolchain. No emulator or physical device was connected, so runtime behavior remains unverified. Test notebook persistence, page navigation, stylus pressure, undo/redo, PDF import/export, and lock at 150% with pan, pinch and page navigation blocked while writing continues. Unlock must preserve zoom and position. Repeat on Huawei and Samsung in both orientations.

Basic stylus-only mode is not certified hardware palm rejection. PDF export rasterizes the input background and does not preserve searchable text. Synchronous saves and import/export need background IO and profiling. Remaining gates include build, physical device test, edge-to-edge layout, dark mode, advanced ink prediction, precision eraser, cloud authentication/sync, recognition, AI study tools, accessibility and release signing.

References: https://developer.android.com/develop/ui/views/touch-and-input/stylus-input ; https://developer.android.com/reference/android/graphics/pdf/PdfRenderer ; https://developer.apple.com/design/human-interface-guidelines/materials
