# INKORA 0.9.19 — Presentation Workspace

Native Android update based on INKORA 0.9.18. Package: `com.inkora.app`; versionCode 39; minimum Android API 26, target API 36.

## Added

- Direct PPTX import from the existing creation FAB, the Android document picker, Open With, and Share. Dedicated orange-accented outline vector with English and Arabic labels.
- Offline OOXML ingestion: reads ordered presentation relationships and slide dimensions, preserves the original file, and generates an internal document used by the shared editor. No online conversion, WebView or mandatory Google services.
- Rendering of common slide text, formatted paragraphs, images/crops, solid and linear-gradient fills, basic shapes, group transforms, tables, chart data, master/layout backgrounds and placeholder positions. Text uses Android's Unicode text shaping and fallback fonts.
- Presentation library cards with PPTX metadata and a first-slide thumbnail; open document switcher distinguishes PPTX files.
- Existing editor annotation, highlighter, selection, clipboard, undo/redo and split panes are reused. Original PowerPoint bytes are not modified by writing.
- Hidden page/slide overlay: swipe inward from the right edge, or open thumbnails from Smart Lock. Pinning, slide numbers and distinct lecture-notes labels.
- Notes pages can be inserted with the existing paper templates, moved or removed without changing the original slide order. The derived document is regenerated in the background, retaining independent page annotations and page IDs. Reorganizing notes requires leaving Split View.
- Presentation Focus Mode: horizontal finger swipes navigate slides, with Back restoring editor controls.
- Source text selection: the selected slide's actual OOXML text runs are shaped to native layouts and indexed by word bounds for existing text-selection controls; copied items follow the genuine Unicode clipboard route. Existing offline region OCR remains available for image-only content.
- Export annotated whole presentation PDF, selected slide/notes PDF, current-page PDF, current-slide PNG, editable archive, or original PPTX.
- Original PPTX preserved in portable archives, workspace backup/restore and duplication. Permanently deleting a presentation follows existing Trash behavior.

## Finger input

The prior editor overlay policy blocked ordinary finger touches based solely on reported contact size or time since stylus hover. The new policy accepts standalone finger gestures and continues excluding hardware-classified palms and simultaneous secondary finger contacts during a pen sequence. Explicit canvas stylus-only drawing behavior is unchanged.

Finger taps, drags, scrolling and long presses now route through the ordinary native view path when there is no conflicting pen contact. The palm sensitivity preference is preserved; no contact-size-only restriction is applied to isolated overlay touches.

## Architecture and resource limits

- Original PPTX: notebook UUID + `.pptx`. Derived document: notebook UUID + `.pdf`. Optional slide mapping and note-template data are stored with notebook metadata. Existing notebooks and PDFs need no format migration.
- PPTX imports run on the disk-job worker. Input limit 256 MiB, slide count 1–500, XML-part limit 8 MiB, embedded image-part limit 32 MiB; image decode sampled to a bounded edge. External package relationships are ignored, unsafe XML declarations rejected.
- Slides are converted sequentially during import; display and thumbnails reuse the prior on-demand PDF renderer and lazy thumbnail cache. The source text index caches four active-slide results. Very large or complex decks can still require significant import time and memory.
- No additional third-party rendering dependency. Existing PDF and OCR libraries and their licenses remain in the project.

## Limitations to verify

This is a compiled native implementation, not a static UI concept. The OOXML renderer supports a practical subset of the PowerPoint format rather than the complete Microsoft Office rendering engine. Exact parity is not guaranteed for inherited typography, custom vector paths, advanced gradients, charts (especially nonstandard series, axes and negative values), SmartArt, complex table formatting, embedded media, animation, effects or custom fonts. Unsupported elements may be omitted or simplified; original files remain available unchanged.

The slide deck is eagerly converted to an internal static PDF at import, with lazy rendering thereafter; repeated note-page editing regenerates the cache. Presentation mode provides full-canvas viewing and swipe navigation; it does not implement a separate dedicated laser/control overlay beyond existing editor tools. Full cloud synchronization and physical-device acceptance/performance remain unverified.

## Build

APK is signed with the INKORA release key used for 0.9.18. Same package, certificate and a higher versionCode permit an in-place Android update subject to the installed version having that same certificate. The private key and password are not included in the source ZIP. See TEST-REPORT-0.9.19.md for executed versus pending verification.
