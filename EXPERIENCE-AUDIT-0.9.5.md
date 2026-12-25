# INKORA 0.9.5 Experience — architecture, verification and remaining work

## Executive status

Base: signed INKORA 0.9.5-dev, versionCode 14. New build: 0.9.5-experience, versionCode 15, identical package and development certificate. This update deliberately changes the surroundings of the approved ink engine, not the engine. It is a native Android development release, not a device-certified production release.

## Protected handwriting regression

Comparison against the exact source ZIP of 0.9.5-dev:

| Protected file | SHA-256 (unchanged) |
|---|---|
| InkView.java | a661ae105fb4489551136c67c2c3150c3b5c0b86d5e5d861e3f81e0012f87d5b |
| ProfessionalInk.java | d3198f4fe8ce7af51d9150efebb7557df930d39bb1ea97f1c5b20507358e78d0 |
| InkLayerCache.java | cf98176bd64ed2192bf672e7a2538bd8390775f4d9b45f2b8061452d90f349b0 |
| EraseIndex.java | 89198abbd753c2aef4f291f51ec556429fb6382757a018793860580a0282efe3 |
| Notebook.java | c74f890e11cc5e0f51256e4160bb80d12deb88af6438e563424573a33bd90593 |
| ImageEditor.java | 9371a4cec3eacec7e184a6f812ff5307903320f752e0b472ae1c3d42fe0f72ca |
| ImageObject.java | 7be8c35ac5394e791ec77552bcc3433d9d4a2136b25a56a3f125bd74c0b0edba |

All 48 pre-existing core-ink Java source and test files are byte-identical to the baseline. One new pure UI layout helper and its test were added; they do not participate in ink input/rendering. The prior 26 JVM test programs produced identical stdout when run against the baseline and updated classes. The new toolbar-wrap test passed; 27 programs passed in the updated suite. Tests exercise deterministic stroke smoothing, input eligibility, pressure/pen dynamics, shape recognition, eraser geometry, masks, color, page coordinates, snapshots and selection. This is source and host algorithm evidence; it is not a pixel-for-pixel Android Canvas replay or a physical stylus latency measurement.

## Source-level screen and component audit

| Area | Finding | Change / status |
|---|---|---|
| App shell / Home | Redundant destinations previously removed; covers did not show notebook content | Retained single Home/Folders; new first-page previews use storage worker and existing rendering methods. |
| Folders / search | Frequent SQLite reads and nested document action menus | Cached project/folder metadata; direct contextual actions; existing hierarchy, multi-select, drag/drop retained. |
| Favorites / recent / pinned | Same document represented in multiple shelves can wait on a single thumbnail callback | Weak multi-view invalidation, bounded cache and queue. |
| Trash | Three wide actions compressed on phones | Selection actions split across two weighted rows; restore and confirmed permanent deletion unchanged. |
| Notebook creation / templates | Existing live paper preview and visual gallery | Retained template renderer and controls, common semantic surface design. |
| Editor header | Many 48 dp icons reduced title width | Adaptive calculator/split shortcuts, dedicated dock collapse, export/calculator/split in More. |
| Editor toolbar | Horizontal overflow hid primary actions; every tool selection could reparent dock | Adaptive wrapping, primary one-tap actions, persistent order, left/right alignment and top/bottom repositioning; only reparent when position changes. |
| Pen popover | Common settings buried in a long panel | Compact thickness/opacity/colors/favorite popover; old detailed settings accessible under Advanced. |
| Color / eraser / shapes | Approved behavior, existing controls | Rendering and geometry unchanged; selected states and inherited common design remain. |
| Images | Existing direct transformations, crop and attached annotations | Existing ImageEditor and ImageObject unchanged; dedicated image action always visible. |
| PDF reader / pages | Obsolete render results, possible stuck busy indicator on failure | Bounded page renderer queue, stale bitmap disposal and failure-state recovery. Existing per-page raster renderer retained. |
| Split view | Narrow pane header can crowd document title | Pane-specific overflow below 330 dp; shared tools overlay resizes on rotation. |
| Calculator | Existing in-document draggable tool | Preserved calculations, resizing/minimize/close; lighter elevation and 48 dp header actions. |
| Study Hub | Timer already self-stops when detached | Existing study dashboard remains, inherits semantic controls. Runtime long-session test pending. |
| Settings / themes | No performance policy | Real Automatic/Standard/High Performance option in Storage; profiles affect chrome and non-ink bitmap budgets only. |
| Backup / import / export | Existing local-first format and transactional page store | No schema change. Added direct PDF share/export and editable archive export from library. |
| Navigation / Android Back | Pending document loads could complete after attempted Back; popup priority inconsistent | Cancel pending navigation on Back, dismiss pen popover before canvas selection, preserve library position. |
| Lifecycle | Database could close while ordered storage work remained; queued previews retained old views | Autosave worker closes database after queued operations; stale thumbnail work cancelled on shell rebuild. |

The above is a source review of major surfaces and shared controls, not a complete device screenshot audit. Existing features outside the listed revisions are retained, not rewritten.

## Non-ink performance and resource policy

| Resource | Previous | Updated |
|---|---:|---:|
| Notebook preview page reads (SQLite document) | No actual page preview | First page only; background decoding |
| PDF thumbnail cache | 4 MiB | 4 MiB Standard; 2 MiB High |
| Imported-image bitmap cache | 24 MiB | 24 MiB Standard; 16 MiB High |
| Thumbnail queue | 12 queued; one callback | Maximum 12 pending keys, multiple weak view callbacks, obsolete queue cancelled |
| PDF page render queue | Unbounded queue with cancellation | Capacity 1 waiting request; obsolete request cancelled; two live panes maximum as before |
| Library folder metadata reads | Repeated SQLite queries | In-memory copy of project metadata and folder paths, warmed on ordered worker |
| Single document save | Existing transactional incremental page store | Same format and incremental mechanism; orderly shutdown retained pending writes |

Automatic uses actual Android low-RAM/memory-class/total-memory information and memory-pressure callbacks. On 4GB-class hardware it chooses lighter non-ink caching and motion. Standard permits the existing larger caches; High always chooses lighter chrome. Display decoding dimensions and handwriting quality are unchanged. No profile changes pen pressure, smoothing, stroke width, eraser algorithms, or coordinates.

## Benchmark report — honest measurement boundary

The environment contains Android SDK 36 build tools, but no attached Android device, adb executable, emulator system image or KVM device. Therefore the following measurements are **not available** for either release: cold/warm startup, document-open latency, UI frame duration/jank, CPU, memory/RSS, GC frequency, background activity, input-to-render latency and 15/30/60/120-minute sessions. The 16.7 ms target is a goal, not measured achievement. No estimated numbers are supplied as measurements.

Actual verification: compilation against API 36, 27 JVM tests, identical outputs for all 26 baseline tests, APK DEX/resource link, zip alignment and v2/v3 signing verification. Target device test should install baseline and new versions on the same Huawei AGS6-W09 after backup; use identical documents, pen settings and interaction sequence, sample launch/frame timings and RSS/GC, record 15/30/60/120-minute sessions, and capture every major screen in EN/AR, light/dark and portrait/landscape. Repeat on a second phone/tablet where feasible.

## Data and migration

- Same package com.inkora.app and signing certificate; versionCode increases 14 → 15. Existing preferences, folder paths, documents, image assets, PDF files and page-store schema retained. No database reset, deletion or automatic file movement on upgrade.
- New preference keys only for tool ordering and performance profile. Existing pin, favorite, width, opacity, folder, theme and toolbar preferences remain recognized.
- Renaming/moving/favoriting from contextual actions reloads current saved document on ordered storage worker and saves via existing transaction path. Share generates a separate temporary PDF with grant-only read access. Export never overwrites notebook originals.
- Baseline byte identity and unchanged schema are verified from source; real installation over user data and backup restore have not been executed. Recommend backup before installation.

## Remaining work / release gates

1. Actual Android runtime tests, visual screenshots and user acceptance remain mandatory. No actual before/after screenshot is delivered; reference images are not claimed as INKORA screenshots.
2. Real device ink replay and latency/profile comparisons, 60 Hz frame-budget, long sessions, low-memory behavior, split rotation, Arabic large-font and TalkBack acceptance remain unverified.
3. Full lazy page loading and virtualized RecyclerView library are not implemented in this revision: document opening still loads its page data; library shelves/list are bounded/paginated but not fully recycled. Legacy JSON preview falls back to loading the legacy file on a background worker. Large attached-image metadata can still be expensive.
4. PDF page rendering remains bounded full-page raster, not tiled. Existing annotated-PDF export rasterizes source PDF pages. Vector-preserving export and PDF tiling still require separate implementation.
5. The Java native architecture uses existing executor/Handler lifecycle management, not coroutine/ViewModel migration. MainActivity remains large; some small project-setting writes remain synchronous. Cross-document folder moves are not a single transaction.
6. Contextual “archive” creates an editable INKORA archive rather than a new archived-document collection. Some existing older menus and settings retain their current structure. Complete accessibility/visual audits and touch-target validation (especially smallest calculator windows, landscape crop panels and extreme font sizes) remain pending.
7. Source-level review does not establish that the reported long-session slowdown is completely solved. Profile on real hardware before calling this production-ready.
