# INKORA 0.7.0-dev — Local document transactions and editing refinement

## Review and scope

Updated existing 0.6.0 source rather than replacing it. Reviewed previous release reports, MainActivity, Notebook, Autosave, Projects, InkView, ProfessionalInk and PDF paths. Verified the previous APK package and development signing certificate. Main risks found: whole-notebook serialization on every autosave, unbounded background save queue, synchronous PDF page bitmap rendering, lasso that immediately opened a menu and missed long segments crossing a selection, and lack of persistent typed content or workspace backups. These are addressed in this release. This is not a comprehensive guarantee that all crashes or ANRs are eliminated.

## Changelog

### P0 persistence

- New `PageStore` uses native SQLite per notebook, metadata row plus page records. Metadata and changed page rows commit in one transaction, including removal of obsolete page rows. In-memory page list comparison skips serialization of unchanged pages after the first save in a process; the first save/migration may serialize all pages. SQLite journal supports transaction rollback/recovery. Large page and metadata reads are chunked to avoid CursorWindow limits.
- Legacy JSON v1/v2 remains readable. First save writes a new `.pages.sqlite` database; old JSON remains untouched. The committed database is authoritative. If migration was interrupted before any metadata commit, legacy JSON remains available. Corrupt committed data is reported instead of silently replacing it with obsolete legacy data. Library enumeration avoids duplicate legacy/SQLite entries. Portable editable archives still carry JSON (including the newly supported typed text). Original brush/engine fields remain preserved.
- Autosave continues on a worker. Backpressure retains only the latest pending snapshot while the previous write is in progress; this avoids a long backlog. Explicit lifecycle/export/navigation boundaries still synchronously flush to guarantee ordering; this is not a completely non-blocking architecture. Page snapshots are shallow, immutable committed strokes; current page serialization is still full-page. No Room dependency was available in this build environment.
- Workspace ZIP backup includes notebooks (including trashed ones), original PDF attachments, project and folder metadata, and typed appearance preferences including pen presets. Restore stages bounded ZIP entries, validates names and notebook identity and checks PDF page counts, then imports missing documents/projects, applies backed-up preferences. Existing notebook IDs are skipped, never overwritten. ZIP CRC verifies entry integrity; no separate cryptographic manifest. Restore is additive, not a fully atomic replacement; disk failure can leave a partial restore. Restore input is limited to 1 GiB expanded, 64 MiB per notebook JSON, 256 MiB per PDF. Backup available from library Settings, not while an editor is active. No cloud transfer.

### P1 editor / PDF

- Lasso and rectangle selection now use segment/outline intersection with stroke-radius approximation, not only sampled points. A selected group has a bounding box, movable body, resize corner, rotation handle. Dragging previews transforms; release commits immutable replacement strokes and one undo entry. Existing raw shape samples are transformed with rendered samples. Menu actions remain available via selection toolbar, including selected stroke opacity, geometric refinement strength, recolor, width and copy/cut/paste. Selection is still stroke-only; hit testing approximates rendered outlines rather than exact textured paths.
- Geometric refinement on selected ink provides off/subtle/balanced/strong smoothing, undoable and preserves input geometry samples. Explicit refinement of legacy strokes opts them into the newer engine. This is not language-aware handwriting or word/letter spacing correction. Shape correction, distinct pen geometry, highlighter modes, persistent presets and strict stylus mode retained.
- PDF page preview rendering moved to an independent worker with a generation token; old results are discarded and recycled. While rendering, the canvas displays a loading state and does not accept annotations against the wrong page. Preview dimension capped at 1800 pixels on long edge. Import and PDF export remain synchronous; PDF navigation remains single-page, no tiles/text selection/search/outline support. Export offers current page PDF and untouched source PDF (preserving original vector/selectable text but excluding annotations). Annotated PDF remains flattened background rendering; original bytes remain intact.
- Page navigator uses a scrollable recycled-list mechanism with notebook thumbnails rendered from actual paper, ink and typed text. PDF pages list numbers rather than fabricated thumbnails. Existing page add/reorder/duplicate/delete and swipe-to-add preserved. Page-specific text moves with reordering and duplication. Structural page edits themselves remain non-undoable.

### P2 typed text

- Editable immutable text boxes, positioned in document coordinates, with configurable width, font size, color, bold, italic, underline and LTR/RTL. Available via Document options > Typed text. Insert/edit/delete/duplicate supported, using same per-page undo and redo as ink. Renders locally and in notebook PDF export and thumbnails, and copies with page and workspace archive. Text is drawn above ink. It is not a full rich text span editor, unified object model, direct manipulation of text, images, or layer system.

## Feature implementation matrix

| Request area | 0.7 status | Remaining |
|---|---|---|
| 1–2 regressions/architecture | Partial: transactional pages, coalesced worker, stale PDF protection | Full runtime regression, Room, nonblocking lifecycle, large-document lazy loading, journals/version history |
| 3–4 ink/refinement | Partial: existing 12 engines, explicit geometric smoothing on existing ink | Full calibrated pen parameters, language-aware refinement, pressure curves and tilt |
| 5–6 shape/highlighter | Existing Draw & Hold and highlighter retained | Rounded rectangles, stars and double arrows, precise control-point editor, text-aware highlighting, animation |
| 7 colors | Existing hue/HSV/HEX/opacity/recent | Editable RGB, favorites, named palettes, picker and palette files |
| 8 lasso | Direct move/resize/rotation, segment hit testing, alpha, undo | Nonuniform stretch, snap guides, object layers/groups, exact path hit test |
| 9–10 editable objects/text | Basic editable text with inline block-wide style, page undo | Unified object/layer model; images, tables, sticky notes, audio objects, rich span formatting |
| 11–12 recognition/math | Not added | Validated offline OCR, math recognition/calculator/plotting tools |
| 13 PDF | Background preview, single page export and unmodified source export | Tiles, continuous PDF, text/outline/search/links, vector annotated export, async import/export |
| 14 page organizer | Actual notebook thumbnails, existing page controls | PDF thumbs, drag/drop, structural undo, bookmarks, dimensions, names, cross-document moves |
| 15–19 productivity | Text support only, prior templates retained | Zoom-writing window, audio, study hub, rich templates, multitasking tabs/split |
| 20–21 UI/toolbar | 0.6 themes and compact toolbar retained; new page navigator | Full design audit, reorder/pin multiple layouts, device visual QA |
| 22 local backups | Additive workspace ZIP backup/restore | Cryptographic integrity, atomic whole-workspace restore, recovery/version history, biometric locking |
| 23 cloud | Off, not configured | Auth, secure backend, end-to-end sync/conflict tests |
| 24–25 compatibility/testing | API 26–36 build and nine JVM suites | Physical Huawei/Samsung, Android migration/backup tests, measured latency/RAM/ANR, Arabic handwriting and rotation tests |

## Migration and build verification

- Package `com.inkora.app`, versionCode 7, versionName `0.7.0-dev`, min SDK 26, target SDK 36. Same SHA-256 development certificate as 0.6.0; signature v2/v3 verified. APK built with ECJ, D8, AAPT2, zipalign, apksigner. Release-owner credentials unavailable. Install over existing version, do not uninstall. Back up important notes first. If upgrading from 0.6 directly, keep original pre-upgrade JSON until verification. **Do not downgrade** once editing in 0.7: old builds cannot see the newer page database or typed objects.
- Migration design reviewed and old JSON reader retained; actual device migration, SQLite recovery and backup round-trip were not executed here because Android runtime, emulator and physical device are unavailable. No claim of successful physical installation or data migration. Test old notebook, edit, restart, export archive, import copy, compare pages and pen colors, then backup and restore on a second device. Backup restore is merge-only and skips existing IDs.

## Automated tests and performance report

Nine JVM suites pass: ViewportTest (locks and transforms), InputPolicyTest (stylus/finger acceptance), StrokeMathTest (smoothing and pressure), PageFlowTest (page hit, release gating), EraseMathTest (partial erasure), SmartShapeTest (line, square, rectangle, triangle, circle, ellipse, arrow, small marks), PenDynamicsTest (12 distinct profile signatures), SelectionMathTest (segment crossing and radius), PageDiffTest (500 pages and 10,000 immutable stroke references; one dirty page detected after one change). This last test checks the dirty-page planner, not real SQLite duration, memory, rendering speed or an Android 500-page notebook. No measured hardware FPS, handwriting latency, memory, startup or ANR numbers are available. No screenshots claimed from unrun UI.

## Recommended device acceptance sequence

1. Back up 0.6 notebooks using editable export; install 0.7 in place. Confirm old notes, PDFs, projects and settings.
2. Write/edit on several pages; background the app, reopen and verify data. Force-stop only after allowing save; verify durability. Create a workspace backup, restore on a fresh test device, compare contents.
3. Select ink with lasso, drag, resize and rotate; undo/redo, apply opacity and geometric refinement. Check zoom and Canvas Lock.
4. Insert Arabic and English text boxes, format, duplicate, reorder page, export/import editable archive and PDF. Check text and ink persistence.
5. Rapidly navigate PDF pages; no stale preview or ink on wrong page. Export one page and original source. Validate annotation export on PDF viewer.
6. Exercise light/dark/AMOLED, landscape/split-screen, physical/gesture Back, strict stylus, finger navigation, page-add, long strokes and hundreds of pages on Huawei AGS6-W09/Samsung S24 FE. Measure memory/latency before claiming production readiness.

This release is a functional development update. The remaining P0 verification and major P1–P3 features must be completed before production certification. No unavailable AI/cloud services are presented as working.
