# INKORA 0.9.16.1 — Intelligent Highlighter Rendering

## Native rendering changes

- New `HighlighterLayer`: brush 2 is rendered in a dedicated pass on the page/image backdrop, before ordinary vector ink and typed text. Both legacy `behind` values are recognized; the old manual behind-handwriting switch is superseded by the always-behind policy, without resetting stored preferences or document fields.
- Android API 29+ uses `BlendMode.MULTIPLY` for light paper and light PDF reading modes, `BlendMode.SCREEN` for dark paper/inverted PDF reading modes. API 26–28 uses DARKEN/LIGHTEN Porter-Duff compatibility modes. Paper luminance and reading mode decide the policy; attached image annotations use a cached nine-sample luminance estimate when available. Mixed-tone raster backgrounds are heuristic cases.
- Marker groups are keyed by exact ARGB. Coverage is painted opaque into one bounded native Canvas layer per group and composited at that group's original opacity. Overlapping interiors with identical ARGB therefore do not repeatedly apply the alpha; anti-aliased boundaries can still change slightly. Different colors (or different opacity settings) are separate groups and may blend at intersections.
- Vector geometry, marker width, nib shape, smoothing and eraser masks remain supported. Existing ProfessionalInk path cache is reused. Original document and PDF files are not modified by this rendering change.
- The dedicated pass is used by the page editor, continuous PDF/page scrolling, Infinite Canvas, image-attached ink, PDF/image export, page previews and notebook thumbnails. Original-vs-current PDF export appearance remains supported; select current appearance to reproduce the active reading mode. Existing PDF rasterization resolution/scale is unchanged; this is not a new vector PDF renderer.
- InkLayerCache excludes marker strokes from ordinary cached raster layers and maintains an incremental marker reference list. Erase updates refresh list membership. Marker layers are bounded to intersecting visible stroke bounds and the Canvas clip; no persistent full-page highlighter bitmap is added. The layer can still span the visible viewport for distant same-color strokes. Physical GPU/latency/memory performance remains to be measured.
- Existing stroke records, undo/redo, lasso transforms, partial and highlighter-only erase, replay, PDF annotations, notebook format, backup and synchronization mechanisms remain unchanged. No data migration or preference reset. Fluid Design System and resources remain intact.

## Build and verification

- Version name 0.9.16.1, code 35, package `com.inkora.app`, min API 26, target API 36.
- Native Java compile, dex and resource linking, APK alignment and signature verification passed. Signing fingerprint is the same as prior release: `bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de`.
- 48 JVM test programs pass (32 core-ink, 16 app), including new `HighlighterLayerTest` checking marker classification, separation from ordinary layers, both legacy behind flags, and 65,536 reference multiply/screen color/opacity combinations (mathematical expectations, not actual Android Canvas pixel measurements).
- Existing regression tests cover eraser masks, spatial index, split viewport, PDF strip geometry, undo history, Smart Word Erase, stylus input and gesture behavior.
- Android runtime/device unavailable: actual blending pixels on API 26–28/29+, PDF compositor compatibility, zoom/export appearance match, incremental redraw, long-session memory/frame timings, scanned PDFs and saved-document upgrade require device testing. No fabricated screenshots or hardware benchmarks supplied.

## Device acceptance checklist

Install over 0.9.16 without uninstalling, after backup. In a notebook highlight black handwriting, typed text, colored shapes, and white ink on black paper. Create writing both before and after highlights. Draw repeated same-color swipes and differently colored intersections. Check width/nib/opacity, partial and highlighter-only eraser, undo/redo, lasso move, zoom and continuous scrolling. Test light and inverted reading modes in both text and scanned PDFs, image-attached ink, Split View and Infinite Canvas. Compare editor with PDF export using current appearance and board PNG export, and reopen saved notes. Run a longer stylus session on MatePad SE 11 and Galaxy S24 FE; measure memory and frames without changing display resolution.
