# INKORA 0.9.8.2 — Full-Screen Stylus Precision & Stability

## Changes

- Added a full writable-area 10×10 stylus audit grid. It maps actual local MotionEvent coordinates into 100 cells and counts samples and geometric correction candidates per cell. Untested cells remain untested.
- Raw red / corrected blue comparison for the latest stroke, green sampled cells and red correction-candidate cells. Sampling uses pointer ID, batched historical samples and event timestamps. Includes pressure range, tilt, orientation, tool type and device name.
- Full screen hides diagnostic controls without changing the canvas; Android Back restores controls. Reset and Copy report available. Correction comparison switch resets the audit for a separate run and does not change editor settings.
- Event delivery time uses Android uptime minus MotionEvent event time; reports mean and maximum callback delay. This is not input-to-display latency.
- Current editor handwriting input rejects invalid nonfinite coordinates/pressure and backwards sample times. Existing coordinate-space conversion, pressure handling, smoothing, brush geometry, palm rejection and eraser algorithms remain in place.
- Extended existing bounded, zoom-normalized jitter repair to conservatively detect large forward/backward single-sample overshoots which return to an established direction within 70ms. Preserves pressure and timestamps. Existing short lateral excursion repair retained. No hardcoded spatial regions or hardware-specific coordinate offsets.
- Repairs invalidate mutable long-stroke preview geometry only, rather than evicting committed-ink geometry caches. The existing 4GB-friendly bounded cache remains.

## Root cause audit: evidence and limitations

| Area | Finding |
| --- | --- |
| Raw coordinate anomalies | Screenshot shows localized visible distortion; cannot determine raw coordinate quality from image alone. New diagnostic grid captures actual device samples. |
| MotionEvent history | Existing editor processes current pointer's historical points then current point; missing/nonfinite and backwards-time samples now guarded for strokes. |
| Coordinate mapping | Existing viewport inverse transform tested with rotation, pan and five scales; no region-specific mapping found. |
| Toolbar and split boundaries | Toolbar is separate overlay, not part of ink coordinate transform; actual Android gesture routing at boundaries still needs device tests. |
| Palm rejection | Existing stylus pointer priority and cancellation policy retained; physical palm contact tests pending. |
| Pressure and tilt | Correction preserves pressure/timestamps. Diagnostic displays actual hardware readings, does not fabricate tilt or change brush algorithms. |
| Rendering | A repaired long active stroke previously cleared the entire geometry cache. Now only the mutable preview path is reset. Existing long-stroke preview approximation above 1,024 points remains; pixel-identical live/committed long-stroke appearance is not established. |
| Digitizer | Hardware/firmware vs application origin cannot be established without device input traces and comparative tests. |

## Regression evidence

- 35 JVM test programs passed (28 core and 7 app). FullScreenStylusAuditTest passes 48,000 synthetic stroke sequences: 100 locations × 2 orientations × 2 pane widths × 5 zoom levels × 4 directions × 2 cadences × 3 paths. Tests validate recovery of lateral and longitudinal outliers, intentional corners, pressure/timestamps, inverse transforms, heatmap coverage, malformed coordinates and latency arithmetic. This is a synthetic geometry test, not physical device coverage. Existing curve, small-mark, eraser, PDF, viewport and navigation tests also pass.
- The existing storage model, core ink sources, brush definitions, PDF renderer, page flow, and user document formats are unchanged. The authorized changes concern only input validation, existing jitter repair, live cache invalidation and diagnostics.
- Native Android package com.inkora.app, versionName 0.9.8.2, versionCode 25, min SDK 26, target SDK 36. APK uses the existing compatible signing identity.

## Actual device test procedure

1. Backup documents and install over 0.9.8.1 without uninstalling. Open Settings → Writing/Stylus → Hardware diagnostics (or editor More → Stylus diagnostics).
2. Hide diagnostics controls using Full screen; draw slow and fast straight, diagonal, curved and small angular strokes in every numbered cell. Test with the same stylus, orientation, and charging state. Press Android Back to restore controls and copy the report. Repeat with correction disabled and then enabled, clearing between runs.
3. Repeat in portrait and landscape. Test notebook and PDF writing at low, normal and high zoom, in single and split view, both divider orientations, and with every toolbar state/position. Test pens, highlighters and erasers separately; draw near edges and split divider. Compare handwriting and palm rejection. Repeat with another application / supported stylus where available to distinguish device-wide raw jitter from editor-specific behavior.
4. Collect reports and record any affected cell, orientation, zoom, tool, charging condition and whether the raw or processed line is distorted. Red cells indicate candidates, not a hardware diagnosis; green cells indicate sampled input, not proof a region is defect-free.

No emulator or connected Huawei device was available in the build environment. Physical testing, actual input-to-render latency, UI rendering, extended performance, and installation over real user documents remain unverified. No claim is made that the reported localized jitter has been completely resolved.
