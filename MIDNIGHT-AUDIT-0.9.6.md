# INKORA 0.9.6 Midnight Studio — implementation and release audit

## Release status

Signed native Android development candidate from INKORA 0.9.5-experience. Package com.inkora.app, versionCode 16, versionName 0.9.6-midnight, minimum API 26, target API 36. Same development signing identity. No mockup is substituted for a runtime screenshot. The release is not device-certified production-ready.

## Protected handwriting boundary

The exact 0.9.5-experience source archive remains the baseline snapshot. Before modifying presentation files the existing protected source files were compared against that archive and SHA-256 values recorded. After implementation:

| File | SHA-256 — baseline and candidate identical |
|---|---|
| InkView.java | a661ae105fb4489551136c67c2c3150c3b5c0b86d5e5d861e3f81e0012f87d5b |
| ProfessionalInk.java | d3198f4fe8ce7af51d9150efebb7557df930d39bb1ea97f1c5b20507358e78d0 |
| InkLayerCache.java | cf98176bd64ed2192bf672e7a2538bd8390775f4d9b45f2b8061452d90f349b0 |
| EraseIndex.java | 89198abbd753c2aef4f291f51ec556429fb6382757a018793860580a0282efe3 |
| Notebook.java | c74f890e11cc5e0f51256e4160bb80d12deb88af6438e563424573a33bd90593 |
| ImageEditor.java | 9371a4cec3eacec7e184a6f812ff5307903320f752e0b472ae1c3d42fe0f72ca |
| ImageObject.java | 7be8c35ac5394e791ec77552bcc3433d9d4a2136b25a56a3f125bd74c0b0edba |

All 50 pre-existing core-ink Java source/test files remain byte-identical. One presentation-only geometry helper (FloatingToolbarBounds) and its test were added. The 27 baseline JVM test programs produced identical stdout in before/after execution. The additional floating-toolbar boundary test passed; 28 updated programs passed. This includes the existing deterministic pressure/geometry/smoothing/eraser/input/selection tests and reference sample sequences. Android Canvas replay and physical stylus input-to-render comparisons remain unperformed; no recorded physical handwriting sample or runtime comparison is claimed.

The approved engine and user stroke data were not rewritten. New UI commands call the existing selection/tool/ink methods; the existing explicit user-controlled ink contrast and pen settings are retained.

## Reference implementation matrix

| Approved target | Source implementation | Visual and device gate |
|---|---|---|
| 01 Collapsed Split View | One small overlay, actual active instrument/lasso glyph, tap to expand, drag with a threshold, normalized persisted position | Implementation compiled; runtime screenshot and gesture test pending |
| 02 Expanded Split View | Compact independent overlay with grip, active pen, highlighter, eraser, lasso, three persistent pinned colors, More and collapse. 48dp targets; wrap on narrow panes; no reserved pane layout space | Bounds tested in JVM; full touch/pane routing and visual fidelity pending |
| 03 Home/Folders | Midnight/light palette, compact sidebar, welcome and search, blue New action, real cover-first shelves, PDF previews, colored folder shapes, item counts, no duplicate destinations | Source implementation; actual screen comparison pending |
| 04 Dark/light editor | Floating regular toolbar, pen silhouettes including fountain, color/width shortcuts, typed tabs with close controls, paper independent of chrome; no permanent editor sidebar | Source implementation; temporary editor sidebar not added; device proof pending |
| 05 Study Hub/Settings | Shared tablet sidebar, timer/review cards, real deck counts and due counts, actual completed timer-session totals, notebook strip, grouped settings surfaces | Source implementation; not all requested settings categories reorganized; device proof pending |
| 06 Pen/color/eraser | Anchored tablet popovers, stroke-width samples and slider, opacity/color/favorite controls, grid and spectrum, HEX/RGB/HSV, visual size presets and existing eraser modes | Source implementation; large-font, keyboard and placement tests pending |
| 07 Image/crop/calculator | Existing accurate image selection/transforms retained, full-window adaptive crop UI with visual ratio choices and nondestructive Done/Cancel, existing draggable calculator uses theme tokens | Crop presentation updated; image transform and calculator runtime acceptance pending |

The attached mockups contain example notes, invented statistics and additional navigation items. Those examples were intentionally omitted. The deliverable includes the actual 36 generated cover assets, not invented user documents or purported screenshots.

## Architecture / changelog

- Centralized exact Midnight Studio semantic colors and native theme resources; default new paper ivory, selectable independent colors. Existing custom accent and paper preferences remain respected.
- Reconstructed Home shelves and folder tiles; contextual menu offers cover choices. Static covers loaded asynchronously with memory-bounded LRU; generation script included. Existing coverStyle values 0–6 remain valid; new values 7–42 select static assets, -1 first-page preview, -2 local photo cover.
- New menu offers quick note, import image, new folder, PDF and editable notebook import. Existing full notebook creation keeps page size, orientation, paper template preview and folder selector.
- FloatingTools owns a sibling overlay attached to the activity surface, not a row/column inside the writing workspace. Split and normal modes share position logic. Panel movement never dispatches touch to the ink view; drag grip and collapsed button distinguish taps from drags. Position clamps to host bounds and avoids the divider where the full panel fits a pane; narrow width wraps controls. Shared tabs remain visible in split view. Divider gains visible grip.
- Compact regular editor uses main instrument rows, three color/width presets and existing More tools. Collapsing does not modify pen settings. Existing toolbar preferences and reorder/left-hand/top-bottom commands are recognized. Favorite preset library remains in More.
- Full-window crop UI uses existing non-destructive normalized crop logic and adds 3:2 and 2:3 visual choices, retaining all previous ratios. Flips and reset retained. Existing image editor remains byte-identical.
- Study Hub dashboard reads actual stored flashcards, groups decks by set, displays due counts and newly recorded completed focus timer sessions; no sample percentages. Existing math studio and card actions remain.
- Settings and study share responsive tablet navigation and grouped surfaces. Existing local-first settings and performance profiles retained.

## Data preservation

- Same package and signing certificate SHA-256 bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de.
- Existing schema, page data, original PDFs, ink samples, presets, image assets and settings preserved; no database reset or automatic content deletion.
- New cover artwork uses existing persisted coverStyle. Optional title preferences and photo content hashes are added without altering protected Notebook source. Custom photo uses content-addressed local image storage. Workspace backups include cover assets; portable notebook archives include optional cover metadata and asset; old archive manifests remain accepted.
- Source compatibility and package upgrade identity verified. Actual installation against the owner's data, workspace restoration and new archive round-trip remain to be tested on Android.

## Memory and lifecycle

Existing incremental autosave, ordered storage worker, page-render cancellation, library metadata cache, PDF first-page preview, bounded imported-image cache and performance mode infrastructure remain in place. Added cover LRU cap 6 MiB and at most 12 pending cover decode keys; static indexed 360×480 PNG assets total approximately 2.5 MiB compressed. No runtime texture generation or blur.

Only one floating toolbar overlay exists per editor; its own layout listener and animation are released with the editor. Expansion/collapse does not instantiate new document panes or change zoom. Both pane renderers remain independently owned as in the previous split architecture. Actual long-session memory behavior has not been measured.

## Performance / mandatory acceptance gates

Build environment has Android SDK build tools and JVM but no attached Android device, emulator, adb executable, or /dev/kvm. Consequently baseline/candidate cold and warm startup, navigation latency, document open, frame times, jank, CPU, RAM, GC and input-to-render latency cannot be measured. 15/30/60/120-minute sessions and actual screenshot comparisons cannot be performed here. 60 Hz / 16.7ms is a target, not a claimed achievement. No invented measurements.

Actual evidence: native Java compilation, 28 passing JVM tests, 27 identical baseline test outputs, protected source hashes, all 36 PNG resources packaged, APK resource link/DEX/zip alignment and v2/v3 signature verification.

### Split View device checklist — pending

Repeat notebook+PDF, notebook+notebook and PDF+PDF: open, collapse, inspect active tool glyph, drag collapsed, expand, drag expanded, switch highlighter/eraser/lasso and collapse, change active pane, resize divider, rotate, check tool/color/width/opacity preservation and independent page/zoom, resume handwriting, confirm no unintended strokes. Compare before/after viewport values and actual screenshots. Test 360/600/840dp and larger windows, narrow panes, RTL and screen reader. Use identical documents and stylus sequences for timing.

## Known remaining limitations

- Visual fidelity is not yet accepted: no actual major-screen screenshots, expanded/collapsed runtime screenshots, before/after screenshot comparison or real hardware performance/stability measurements. The cover contact sheet is the actual static artwork only, not an app screenshot.
- Some legacy menus and settings structure remain; the full requested app-wide menu architecture and every named settings category have not been separately reconstructed. No unsupported cloud synchronization switches or fictitious destinations were added.
- The PDF renderer remains the existing asynchronous bounded full-page raster renderer, not a new tiled runtime. PDF text search and bookmarks are not newly implemented. A temporary in-editor library sidebar is not newly implemented.
- Library shelves use bounded incremental rendering, not complete RecyclerView virtualization; large notebook opening still materializes page data. Existing Java executor architecture deliberately retained rather than replacing the engine with another framework.
- Extremely small available writing areas and large accessibility font settings need actual runtime verification; some popovers use scrollable content. Cover title is preference metadata; photo cover is chosen after notebook creation. Full production gate remains open.

## Install

Create a workspace backup first. Install the signed APK over the currently installed INKORA without uninstalling. The package name and certificate are unchanged, and versionCode is higher (15 → 16). Test on a copy of a valuable notebook before depending on the candidate in lectures.
