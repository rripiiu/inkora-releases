# INKORA 0.9.8 — Simplicity & UX Refinement

## Changelog

- One bottom-right creation speed dial for Home and folder views; six existing creation/import workflows, dismissal on outside tap and Back, current folder retained. Archive imports no longer override the destination with their original folder path.
- Four compact navigation destinations: Home, Folders, Study, Settings. Favorites and Trash remain available in library options and tablet collections.
- Central library options combine document sort, folder sort, grid/list and collection access. Removed duplicate creation and sorting controls, empty subfolder messages; folder breadcrumb opens ancestor navigation.
- Basic notebook creation presents name, cover and paper template, with expandable advanced settings and remembered preferences. Destination defaults to current folder.
- Vertical floating writing capsule: 52dp width with 48dp tool hit regions, scrollable tools in constrained space, persistent grip, More and collapse, circular current-tool collapsed button, three pinned colors, shape action and thickness popover. Pen and color popovers use side placement. Header Undo/Redo retained.
- Split divider supports nearby double tap with movement threshold; swaps live view order rather than removing canvas views. Either pane can be replaced or closed, with retained pane left attached. Existing split orientation, resizing, maximization and restoration remain available.
- Split picker uses lazy ListView cards with actual existing cover/PDF thumbnail pipeline, searchable categories, metadata, preview and explicit confirmation. Existing thumbnail memory bounds and asynchronous rendering retained.

## Design system

Midnight Studio 0.9.6 tokens remain authoritative: dark graphite, restrained blue accent, opaque surfaces, existing light/dark/AMOLED theme support. New components use existing Design tokens and icon vectors, without blur or new rendering dependencies.

| Component | Design / interaction |
| --- | --- |
| Creation FAB | Circular 56dp, physical bottom-right above navigation, 12dp inset |
| Creation actions | 48dp rows, 8dp separation, labeled icons, bounded scrolling |
| Writing capsule | 52dp wide, 48dp controls, 20dp corners, viewport-bounded height |
| Collapsed writing control | 52dp circular surface, active tool icon, tap vs drag |
| Floating panels | Opaque, side-anchored, clamped to visible screen |
| Motion | Existing reduced-motion/performance setting; simple alpha/scale 150–180ms |
| Picker | Lazy rows, 62×80dp document preview, type/page count/location |

## Technical verification

- Native Java Android build; package com.inkora.app; min SDK 26, target SDK 36; version code 23.
- No database reset, schema migration, or handwriting engine changes. Core ink source and InkView, ProfessionalInk, GraphiteBrush, StylusJitter, EraseIndex, InkLayerCache, PdfPageStrip and PdfPageWindow compared byte-for-byte with archived 0.9.7.5 source.
- Existing 28 core and 4 app test programs passed: viewport, stroke math, history, erase, smart shapes, jitter, PDF strip, navigation, folders, focus timer and other regression coverage.
- New DividerGestureTest checks nearby double tap, drag rejection, distance/time limits and cancellation.
- APK signing and alignment verified. Uses same development certificate as prior APK (SHA-256 bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de).

## Outstanding device acceptance

No Android emulator or physical device was available in the build environment. Installation over actual user data, UI rendering/screenshots, real stylus tests, gestures on touch hardware, RTL and font scaling, long study sessions, CPU/memory/jank and latency measurement are not verified. Do not interpret successful compilation or JVM unit tests as physical-device acceptance or measured performance improvement.

Recommended acceptance: upgrade without uninstalling (backup first); create/import all six types in a nested folder; open vertical toolbar and drag in portrait/landscape; check all pinned colors and settings; swap and replace each notebook/PDF combination, verifying zoom/page/history; scroll multipage PDF in both directions; verify Study/Settings navigation, Arabic, all themes and continuous handwriting on MatePad SE 11 and Galaxy S24 FE.
