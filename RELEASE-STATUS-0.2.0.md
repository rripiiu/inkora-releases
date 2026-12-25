# INKORA 0.2.0 — native visual and editor integration

This is an installable development build, not a certified production 1.0.0 release. The supplied master UI specification and tablet reference images are the visual direction. Original native views and vector-style icons, no WebView or sample user notebooks.

## Implemented in this build

- Semantic Light, Dark, AMOLED and Follow system palettes; curated/custom accent colors, Arabic/English interface mode and RTL navigation. Compact library filters and tablet sidebar, search, grid/list, real locally stored notebooks, colored covers, rename, favorite, folder label, soft-delete and restore.
- Cleaner document header, original outline icons, compact floating-style dock, pressure-aware pen and fine pen, highlighter, stroke eraser, color/width/opacity selection, undo/redo, canvas lock, page chooser, fit, zoom and rotation. Paper appearance is independent from app appearance; five patterns and six paper colors. Basic actual stylus event diagnostics.
- Local atomic notebook storage, editable `.inkora` export/import with a fixed archive structure and bounded extraction, local PDF rendering, ink annotation and flattened annotated PDF export. No account or GMS dependency for this local workflow.

## Verification

- Compiled with ECJ and Android SDK 36; D8, AAPT2, zipalign and APK signature v2/v3 verification succeeded. Min SDK 26; target SDK 36. The development signing certificate is the same as 0.1.0 so in-place updates should preserve private app data.
- Existing viewport unit tests passed again. No connected physical device or accelerated emulator; UI screenshots, device runtime tests and performance measurements have not been performed. No claim of verified visual parity, pressure/tilt hardware support or full palm rejection.

## Not production-complete

The complete 46-section application spec and 28-section design spec remain the release target. Outstanding work includes production Room/Compose architecture, advanced 18-brush ink and tilt storage, partial erase/lasso/object editing, rich text/images/shape tools, full PDF fidelity and search, 40 templates, scalable asynchronous storage/indexing, actual backend auth and conflict-safe sync, handwriting recognition, audio and study/AI workflows, widgets, additional adaptive layouts/toolbar positions, full accessibility/localization, automation and physical device testing. Glass controls use a lightweight opaque/translucent-inspired fallback, not verified real background blur. The source has no cloud backend configured. Owner-controlled signing and production AAB remain unavailable. No fake placeholder screens or cloud success states have been added.

## References

- Apple HIG materials: https://developer.apple.com/design/human-interface-guidelines/materials
- Samsung Notes: https://www.samsung.com/us/support/answer/ANS10001384/
- Android stylus input: https://developer.android.com/develop/ui/views/touch-and-input/stylus-input
- Android PDF renderer: https://developer.android.com/reference/android/graphics/pdf/PdfRenderer
