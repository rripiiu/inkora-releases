# INKORA 0.4.0-dev — Professional ink update

## Implemented

- Six toolbar tools: ballpoint, fineliner, highlighter, eraser, fountain and brush. Fountain and brush use distinct pressure-width curves, not simulated texture or tilt. Highlighter and fineliner use constant width; translucent ink uses a single path to avoid overlapping segment opacity.
- Per-tool local preferences: color, opacity, width, smoothing 0–100%, pressure response and pressure toggle. Width response requires recognized stylus input; finger input uses constant width. Pressure settings do not change constant-width or translucent paths.
- Corner-aware geometric smoothing of interior samples; raw samples and per-stroke parameters retained, endpoint positions preserved. Older strokes keep their legacy renderer. This is not language-aware handwriting recognition, letter reshaping or automatic spelling correction.
- Top toolbar, anchored compact scrollable popover, live stroke sample, pen-type strip, favorites, palette, custom HEX color and sliders. Original Huawei reference informed placement, colors, compact controls and favorite bar; icons remain original.
- Eraser hit testing now considers line segments and configured radius. Still erases entire strokes rather than partial pixel erasure.
- All new settings are local and prior notebook data remains readable; original v2 notebook fields remain intact, optional fields added to stroke objects. No new permissions or network calls.

## Competitive research and outstanding gaps

| Reference | Documented features | INKORA status |
|---|---|---|
| [Huawei GoPaint M-Pencil](https://consumer.huawei.com/en/support/content/en-us16000591/) | Stability, pressure sensing, stylus double-tap shortcuts | Geometric smoothing and pressure response added; hardware double-tap remains open |
| [Huawei Notepad](https://consumer.huawei.com/en/support/content/en-us15919075/) | Pen types/size, stylus-only, selection and resizing | Pen types/settings added; true lasso and resizing remain open |
| [Samsung Notes handwriting](https://www.samsung.com/us/support/answer/ANS10003634/) | Stroke selection, rectangle/lasso, style changes, align, layer order, resize | New-stroke style settings added; selection, existing ink styling, alignment and transform remain open |
| [Samsung Note Assist](https://www.samsung.com/us/support/answer/ANS10000941/) | Straighten, letter alignment, spacing, shape correction, conversion to text | Not implemented; geometric smoothing is separate from text-aware correction |
| [Apple Notes](https://support.apple.com/guide/ipad/add-drawings-and-handwriting-ipada87a6078/ipados) | Automatic refinement, straighten, ruler, lasso, Scribble, correction and insertion | Geometric smoothing added; language-aware refinement, text recognition, straightening, ruler and lasso remain open |

Other high-priority gaps: partial stroke eraser, custom multi-preset favorite library, pencil texture, tilt and nib orientation, shape recognition, pressure/tilt device calibration, stylus hover previews, undoable restyling of selection, handwriting-to-text, image/text objects, performance profiling and advanced palm rejection. Vendor functionality differs by model; no claims of identical hardware support on HarmonyOS 2.

## Verification

Built and signed APK versionCode 4 / versionName 0.4.0-dev, package com.inkora.app, SDK 26–36. Same development certificate as 0.3.0. JVM tests passed for viewport locks, strict input policy, smoothing-off identity, jitter reduction, corner handling, straight lines and pressure curve. No physical device or emulator was available; no actual UI screenshots, latency numbers or device compatibility certification are claimed. Install in place and test the popover, settings persistence, pressure with a recognized stylus, smoothing on Arabic/English handwriting and PDF annotation, favorites, eraser and old notebooks.
