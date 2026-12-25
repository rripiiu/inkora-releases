# INKORA 0.9.20.2 test report

## Before the fix

Reviewed the supplied 27.1-second MatePad recording of a notebook with handwriting and an embedded image. Estimated movement from the touch indicator and a matching ink pattern or image edge. Time windows are approximate. The screen recording cannot provide Android frame times or the exact zoom percentage.

| Recording window | View | Vertical touch travel | Vertical document travel |
| --- | --- | ---: | ---: |
| 4.00–4.15 s | Normal zoom | 100 px | 104 px |
| 12.05–12.20 s | Several visible pages, starting beside paper | 83 px | 22 px |
| 21.85–22.00 s | Several visible pages, starting beside paper | 180 px | 0 px at the tracked image edge |
| 21.95–22.10 s | Same low-zoom sequence | 136 px | 170 px at the tracked image edge |

The baseline code already applies direct drag deltas and fling velocity in screen units. Its bounds are based on the ends of the strip, so internal page transitions do not cap ordinary movement. The visible lag is consistent with rendering falling behind. Before this update, the canvas prepared cached ink layers for the anchored page only. Other visible notebook pages repeated vector rendering and drew their images in every frame. The supplied recording establishes the symptom. The relative cost of rendering, input dispatch, and screen capture still requires a device trace.

## Fix and controlled measurements

Small notebook pages now reuse rendered previews at 384 px or 704 px on their longest side. Image decode and preview compositing run on a worker. The cache prioritizes visible pages and keeps usable previews during resolution changes. Its bitmap budget is 5 MiB per pane on constrained devices, 3 MiB when there is reported memory pressure, and 9 MiB otherwise. On misses the ordinary renderer still supplies content. Higher zoom, live drawing and erasing, export, audio replay, and selection transforms use the existing rendering path. PDF and PPTX retain the existing asynchronous strip cache.

Navigation continues in screen pixels. A direct drag that begins on paper or on the canvas beside it uses the same path. Notebook sideways panning is bounded so a slightly diagonal swipe cannot push the page strip fully off-screen. Pinch handoff keeps the remaining finger's coordinate and starts velocity tracking again. Momentum uses Android's existing screen-space fling and stops on a new touch. Only a direct pull can arm page insertion.

The table below records a deterministic JVM test of the actual geometry functions, using a 24-page synthetic notebook and 200 px of touch movement away from document ends. Fit scale is 0.705 for this 1280 × 800 fixture. PDF and PPTX use the same varying-size strip path.

| Zoom | Input | Notebook 0.9.20.1 | Notebook 0.9.20.2 | 0.9.20.2 PDF/PPTX |
| --- | ---: | ---: | ---: | ---: |
| 100% | 200 px | 200 px | 200 px | 200 px |
| Fit-to-page | 200 px | 200 px | 200 px | 200 px |
| Minimum 25% | 200 px | 200 px | 200 px | 200 px |

**59 host test classes passed.** Automated coverage includes pinch-anchor and handoff geometry, lock and end bounds, pull release rules, continuous strokes, cross-page editing, and PDF/PPTX geometry. These tests do not measure Android rendering latency.

## Physical verification

**No new runs on a physical MatePad SE 11 or an Android emulator were available.** The supplied video is the only physical pre-fix evidence. An in-place install, post-fix drag measurements, frame times and fling behavior remain pending on the MatePad. Compare a long notebook containing ink and images with the same drag distance and swipe speed at 100%, fit-to-page, and minimum zoom. Repeat on paper and beside it. Capture the existing `INKORA canvas` trace alongside Android frame timing. Verify immediate fling stop on touch, pinch handoff, exactly one page for a deliberate pull, and zero new pages after a fling. Repeat in Split View and on PDF and PPTX.

## APK verification

- Package `com.inkora.app`, versionName `0.9.20.2`, versionCode 44
- ZIP alignment and APK v2/v3 signatures verified. The certificate matches 0.9.20.1.
- APK SHA-256 `29305b48aab3ce7527cbe7f883c44063640b8f895005193a7edd354dac618b77`
