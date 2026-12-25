# INKORA 0.9.2-dev — Reconstruction update

## Status and identity

Signed incremental native Android development build, package `com.inkora.app`, versionCode 11, versionName 0.9.2-dev, min API 26, target API 36. The SHA-256 signer fingerprint matches 0.9.1 exactly: `bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de`. APK SHA-256: `13bfd6865b95a56fb23c2b30b1b7e8d8a0ab98e6cc84c2be2d131c92635aeb39`. Build succeeded with ECJ, D8, AAPT2, zipalign and apksigner. No production/device certification is asserted.

## Root-cause investigation and implementation

Reviewed the existing 0.9.1 code and release/design reports, earlier 58.929-second recording and screenshots, and the three new references (PDF + notebook split, wide notebook editor, library with pinned covers/recent files). The reported five-minute slowdown is credible but has not been reproduced on a physical device. These root causes are identified from actual source paths, not sampled Android profiler traces.

| Source finding | 0.9.2 change | Evidence level |
| --- | --- | --- |
| Every input frame iterated completed ink; active path rebuilt all samples repeatedly | `InkLayerCache` separates completed behind/front ink from live geometry; one current-page cache per pane; append-only incremental updates; `ProfessionalInk` incremental live path; frame-coalesced dirty-region hints | Compiled code; Android timing unmeasured |
| Entire page copied at start of every pen stroke and every undo checkpoint; per-page histories retained indefinitely | Ordinary strokes now use insert/remove/replace undo deltas, including reversible shape correction; weighted history budgets across pages; erasing and selection retain necessary snapshots | Weighted algorithm stress passed; app UI untested |
| Precision erasing cloned strokes repeatedly for every historical sample | Per-gesture working copy per affected stroke, append erase marks/mask capsules; rollback retains original before-image | Source verified; geometry tests pass |
| Full-model snapshots and duplicate finish callbacks; global pen preferences rewritten per stroke | Single normal commit notification, incremental page-list snapshots with unchanged pages reused, coalesced writes per document, pen settings captured independently | Compiled; dirty planner regression pass |
| PageStore retained complete strokes in static recent cache | Runtime stroke IDs and weak references to immutable page snapshots, no strong static ink retention; reuse indexes, cap at two documents/125,000 IDs each | Source verified; runtime migration pending |
| Library rescans could accumulate; stale loads captured old roots/views | `CatalogIndex` reuses unchanged metadata by file stamp; one in-flight plus one coalesced catalog rescan; generation-gated document loader with one latest pending request; bounded destination history | Navigation algorithm stress passed |
| PDF renderer queues retained canceled tasks; old editor resources persisted | One per-pane renderer, queued cancellations purged; pane lifecycle owns bitmap and ink caches; close on navigation; memory-pressure eviction; 4 MiB thumbnail cache and bounded thumbnail queue | Source verified; Android native/GPU memory unmeasured |
| Import, export and backup work competed on UI thread | Import, editable archive/original PDF/annotated PDF export, backup/restore now dispatched after pending saves on background worker. PDF export uses detached snapshot renderer, not live editor | Compiled; runtime files/export still require testing |

## Architecture

Native Java Android views and existing local SQLite stores are retained to protect compatibility. The reconstruction extracts `DocumentPane`, `SplitWorkspace`, `InkLayerCache`, `CatalogIndex`, `ThumbnailStore`, `PdfExport`, `SettingsScreen`, plus independently testable `BoundedHistory`, `NavigationGate`, `NavigationHistory` and `PaperSize`. `MainActivity` remains the composition root and existing editor-command host; it is not yet a full Kotlin/MVVM/Room rewrite.

Document model -> independent pane viewport(s) -> InkView -> completed raster layers + live vector preview; mutable gesture is committed before immutable snapshot -> per-document autosave queue -> SQLite metadata/page transaction. Catalog reads are scheduled after pending writes. A generation token gates async document completion; destination history stores plain data, not View/Activity instances. Cached geometry is capped at 512 strokes / 50,000 points per pane. Typical current-page cache uses one front bitmap; behind layer allocated only when used, max side 2000px on wide panes or 1400px on smaller panes. High zoom above 4x, transforms, active precision erasing, export and allocation failure use vector fallback. Actual heap/native/GPU utilization is not measured, and these caps are not a measured process memory ceiling.

## Multi-document workspace

- Editor has Split View icon; select a real document from metadata catalog, or another page of current document. Both panes are native interactive canvases. Notebook + notebook, notebook + PDF, PDF + PDF, same notebook twice and same PDF twice are implemented as combinations of the same pane controller. Same-document panes share one Notebook, with separate Viewport instances and shared editing history. Pane activation cancels the previous transient gesture and routes toolbar tools to the active canvas. No duplicate editable stream is created for the same document.
- Pane labels and outlines indicate active panel. Independent page buttons, fit/zoom, panning and locks; 50/50, 60/40, 70/30 and draggable 25–75% divider. Swap, maximize/restore, close pane. Split opens on right or left from document long-press menu. Restore previous split from editor menu using saved IDs, viewport states and ratio; in-app process recreation path restores previous split when state is supplied. Clipboard selection actions use existing shared ink clipboard. Drag-and-drop of objects across panes is not implemented. Simultaneous edits are serialized through active-pane focus, not background collaborative editing. Structural page reorganization is restricted while the same notebook is open twice.
- Individual pane PDF renderers own one displayed bitmap and one active/one queued render request. All five combinations need actual Android end-to-end interaction testing; the pure split tests establish coordinate/viewport independence only. PDF preview remains page-at-a-time, without a tiled or continuous PDF engine. Original source PDF exports remain exact; annotated PDF export retains raster source limitation.

## Landscape and document modes

Fit to Width remains default for wide windows. Actual InkView bounds determine fitting and balanced 10dp margin; orientation, divider and toolbar changes trigger layout recalculation. Old aspect ratio and ink coordinates remain intact. Five independent lock categories now include horizontal and vertical movement; legacy complete-position mask remains supported. Notebook continuous vertical (including swipe-to-add), continuous horizontal, single-page, same-document two-page display and full-screen controls are implemented; PDFs use fit modes, page navigation and two-pane display (no fake continuous PDF option). Custom zoom is logical coordinate scale; no calibrated physical display-size claim.

Notebook creation includes name, project, folder, cover, paper template, theme/explicit/custom paper color, A4/A5/A3/Letter/custom 50–800 mm and portrait/landscape. Live paper preview uses the same template renderer. New paper size metadata separates logical drawing coordinates from PDF print points. Per-page template dimensions and custom template margin/line-spacing editor remain open.

## Visual reconstruction and reference comparison

| Reference / 0.9.1 issue | 0.9.2 actual source layout |
| --- | --- |
| Wide split reference with two interactive panels | Opaque shared tool strip and independently labeled panes, draggable divider, active accent border |
| Editor reference: page fills available width | Fit-to-width pane geometry, independent viewing modes, condensed toolbar and full-screen mode |
| Library reference: sidebar, quick creation, pinned covers, recent files | Persistent selected navigation, pinned shelf, quick create/import/folder row, recent grid/list, actual first-page PDF thumbnails, long-press actions |
| Prior glass styling and unclear interaction | Solid opaque surfaces; no decorative material gradients/reflections or blur; primary accent, secondary neutral, tertiary text/icon, destructive red via semantic styles; ripple feedback |
| Stretched settings | Separate native master-detail `SettingsScreen`, ten real categories, actual prefs/actions, theme previews; responsive phone picker |
| Study Hub | Prior responsive review/timer cards preserved using the solid-button design, no fabricated stats |

These comparisons describe implemented layouts based on supplied references, not fabricated post-build screenshots. Device screenshots, RTL/font-scale visual audit and on-device comparison remain required. See `DESIGN-SYSTEM-0.9.2.md`.

## Verification report

21 JVM suites passed: prior 14 regression suites plus BoundedHistory, NavigationGate, NavigationHistory, SplitViewport, AxisLock, HorizontalFlow and PaperSize. They exercise 100,000 weighted history insertions, 10,000 generation-gate cycles rejecting duplicate and stale completions, 10,000 push/back cycles plus 200 synthetic distinct destinations with a 16-state cap, 500 independent split viewport resizes, independent axis locks, horizontal page rebase, validated print dimensions, 500 pages/10,000 committed references in the dirty-page planner, and the existing pen/smoothing/eraser/shape/input/quick-slot/study/math algorithms. Host elapsed wall-clock rerun: BoundedHistoryTest 0.225 s, NavigationHistoryTest 0.135 s, SplitViewportTest 0.102 s, including JVM startup. These do not measure Android latency or actual Back events. No emulator, adb-connected device or hardware acceleration environment is available. Android 5/15/30/60-minute performance, CPU, GC, RAM/GPU, 200 real Back operations, split combinations, PDF exports, migration/backup restoration and real gesture accuracy are **not executed**. No fabricated performance numbers or screenshots are supplied.

## Migration and installation

No destructive database migration: version-2 JSON and existing `metadata`/`pages` SQLite schema preserved. Additive page dimensions default to the preexisting 800×1100 logical/print geometry for legacy documents; legacy viewport lock mask 15 is still accepted. New preferences are additive. Existing ink/eraser sample and PDF source formats unchanged. Back up first. Install over 0.9.1 without uninstalling; package and certificate match. Downgrade is not advised because newer preferences/layout options may be unknown to older versions. Private signing key is excluded. Source builds with SDK 36, JDK 17+, Android Gradle Plugin 8.10.1 and compatible Gradle; use previous secure signing configuration for in-place upgrades.

## Outstanding gates

No physical-device verification; first render/rebuild of dense pages and active erasing can still be costly. Full spatial index, true lazy page decoding, background tile preparation and GPU profiling remain open; active notebook/page data is loaded fully at present. Current cache is a bounded current-page raster cache with vector fallback, not a tiled spatial engine. Metadata search is normalized cached text/title/project lookup, not full search database, handwriting recognition or PDF OCR. Some project database/UI actions and project lists still perform synchronous small queries. No full Kotlin/MVVM/Room replacement, external cloud, full PDF continuous/tiled/vector-preserving annotation export, advanced template studio, drag-and-drop objects, full tablet RTL/accessibility certification or runtime recovery guarantee. The source includes real features only; not all roadmap sections are complete.

## References

- https://developer.apple.com/design/human-interface-guidelines/buttons — recognizable hierarchy, press states and semantic destructive actions.
- https://developer.apple.com/design/human-interface-guidelines/layout — adaptive layouts, alignment and visual hierarchy.
- https://developer.android.com/topic/performance/issues/render — render-thread/path/bitmap tradeoffs; actual device tracing needed.
