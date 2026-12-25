# INKORA 0.9.4-dev — native image editor

Base: INKORA 0.9.3-dev. Package: com.inkora.app. Version code: 13. Minimum API 26, target 36. Existing development signing certificate retained.

## Implementation
- Dedicated original mountain/sun/plus vector toolbar icon, accessible name and tooltip. A compact anchored insertion popover on wider screens and an overflow action on narrow screens. Existing pinned color and thickness groups are preserved.
- Gallery picker on API 33+, Storage Access Framework and content-picker fallback. Camera capture uses a grant-only private provider for a full-size JPEG, with thumbnail fallback. No broad storage or system overlay permission.
- Explicit image URI clipboard paste through menu, finger long press and Ctrl+V. No background clipboard polling. Insertion is routed to the originating live pane/page and rejected with feedback if it is no longer active/attached.
- Stable object UUID, content-addressed source bytes, page-coordinate position and size, rotation, opacity, lock, aspect ratio, horizontal/vertical flip and image layer order. Selected images have eight handles, rotation handle, direct dragging and a contextual toolbar. Narrow panes use a compact options popover/menu.
- Nondestructive crop retains source bytes and stores normalized bounds. Free, original, 1:1, 4:3, 3:4, 16:9 and 9:16; corner/edge handles, thirds grid, dim mask, live flip preview, Reset, Cancel and Done. Rotation is available from image selection.
- Normal notebook ink renders over images. An explicit attached-ink mode maps committed strokes and raw samples into original-image space; image movement, crop, mirroring, rotation and resize transform attached annotations. A swept eraser updates annotation masks without erasing pixels. Shape correction and native rendering reuse existing InkView tools. Native page ink lasso is retained.
- All image editing integrates with page history. Image state participates in notebook metadata snapshots, page duplication/reordering/deletion, notebook duplication, editable archives, backups and PDF export. Existing metadata version remains compatible: absent imageObjects means no images. Shared image assets are not deleted when an object is removed, preserving undo and other documents.

## Performance design
- Original assets are copied and SHA-256 deduplicated on a serial background executor. Per-image input cap: 64 MiB.
- Deferred visible-region decoding, EXIF orientation, maximum display decode dimension 1280 px and a 24 MiB bitmap LRU. At most eight distinct pending decode requests. Editable originals are retained at import resolution. Export renders from a separate bounded decode (2048 px maximum).
- No bitmap reallocation is needed for resize, rotate, drag or crop. Completed ink uses the existing ink cache. Image changes are saved via existing background autosave and image metadata snapshots. Images are not decoded when opening library summaries.
- The above are design properties, not measured device performance.

## Verification performed
- Java compilation against Android SDK 36: PASS.
- All 25 JVM test programs: PASS. New ImageGeometryTest covers rotated hit coordinates, bounded crop ratios, aspect-preserving resize/shrink and unconstrained resize. Existing tests cover pen dynamics, smart shapes, eraser sweep, color fidelity, page snapshots, navigation and split viewport geometry.
- APK resource linking, DEX generation, zip alignment, v2/v3 signature verification: PASS.
- Certificate SHA-256 matches 0.9.3-dev: bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de.
- APK metadata: com.inkora.app / 0.9.4-dev / versionCode 13.
- No connected Android device, emulator or KVM in this build environment. Device import, camera, clipboard providers, on-device PDF export/restore, accessibility traversal, UI screenshot comparison, extended writing/eraser latency and peak RSS have NOT been executed here. Production readiness is not certified.

## Known limitations and pending acceptance
- Image layers reorder relative to other images, not across all ink/text object categories. Existing native lasso operates on page ink; attached ink can be erased and follows the image, but does not yet support independent attached-ink lasso manipulation.
- Nonuniformly scaled attached annotations approximate eraser radii with the inverse transform's mean radius. Attached-ink erasing iterates strokes on intersected image objects, not a dedicated per-image spatial index. Very dense image annotations require device profiling.
- The active attached stroke previews in the existing page ink pipeline; annotations are clipped to the cropped image on commit. Stroke crossing outside the crop may visibly disappear outside it. A fully clipped live preview remains follow-up work.
- Original bytes persist, but PDF rendering uses a bounded raster image; existing original-PDF export limitations remain. Animated images are represented by decoded first frames. No image OCR or background-removal feature is claimed.
- No asset garbage collection yet (to preserve shared assets and undo). Failed imports may leave unreferenced content-addressed originals. Existing cloud sync has no configured, verified end-to-end service; no new cloud functionality is claimed.
- Pending Android runtime matrix: PNG alpha, high-resolution JPEG/EXIF, all import sources, multiple image interactions, attached-ink transforms, undo/redo, restart, all orientations and split combinations, Arabic and English, all themes, editable archive and workspace restore, PDF output and long-duration writing with multiple images.

## Installation
1. Make a workspace backup from the previous version before upgrading.
2. Install the signed 0.9.4-dev APK over 0.9.3-dev; do not uninstall first. Package and signing certificate match. The APK version code is higher.
3. Open a notebook and choose Insert image (or More tools on small screens), then select an image source.
4. Select an imported image with a long finger press or the Select existing image command. Use the handles to resize and rotate; drag its body to move.
5. Use More > Write attached ink for image-relative annotations. Use Back or Write on page to exit attachment mode.
6. Verify a copy of an important document and a backup restore before relying on the development build for lectures.

## Design sources
The supplied reference mockups guide the image-plus icon, contextual selection controls and crop grid. The solid surfaces and short contextual menus follow Apple's HIG principles adapted for Android: https://developer.apple.com/design/human-interface-guidelines/popovers and https://developer.apple.com/design/human-interface-guidelines/buttons.
