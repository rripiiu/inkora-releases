# INKORA 0.9.19.1 — Test report

## Build and signature

- Native Java Android build compiled with SDK 36. D8 and AAPT2 completed and the APK passed alignment and signature verification.
- The APK reports package `com.inkora.app`, versionName `0.9.19.1`, versionCode 40, minSDK 26 and targetSDK 36.
- The signing certificate matched the signed 0.9.19 APK. Certificate SHA-256 is `5a3addc053cb5a82e113aa7f2b6af06580399c469df778f39f6be30ec630f142`.

## Automated verification

All 55 host-side test classes passed. These checks cover production logic and geometry using JVM tests and Android API stubs where needed.

| Acceptance check | Host result | Device status |
| --- | --- | --- |
| Finger swipe with pen/highlighter selected | Input policy denies finger, mouse, palm and unknown tool types at the ink entry point. Navigation and viewport lock logic passed. | Gesture playback pending |
| Finger toolbar tap followed by stylus writing | Standalone-finger overlay policy and stylus/eraser acceptance passed. | Toolbar tap and pen handoff pending |
| Slow same-gesture pull from above the notebook end | Bottom clamping, threshold activation and one append per valid release passed. | Hint placement and motion pending |
| Below-threshold release, reversal, cancel and fling | Release gate rejected all four cases. Pinch and wheel input cannot arm it. | Gesture playback pending |
| Diagonal line across adjacent sheets | Vertical and horizontal crossings, reverse direction, sparse samples spanning multiple sheets, matching seam coordinates and pressure, and batch undo/redo passed. | Live stylus and visual check pending |
| Reopen and PDF export | Snapshot keeps both page-local segments and the seam stays aligned during viewport rebasing at 2.3× zoom. | SQLite reopen and Android PDF output pending |
| Split View and existing documents | Existing split viewport, PDF strip, PPTX parsing, eraser, pen dynamics and highlighter regression tests passed. | Split touch and in-place update pending |

## Physical hardware

| Device | Checks verified on device | Reason |
| --- | --- | --- |
| Huawei MatePad SE 11 | None | Device unavailable in the build environment |
| Samsung Galaxy S24 FE | None | Device unavailable in the build environment |

The signing match and higher versionCode were verified at the APK level. The in-place installation, rendering at fractional zoom, actual palm contacts, and exported PDF appearance require a device run.
