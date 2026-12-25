# INKORA 0.5.0-dev — Notebook flow and ink tools

## Changelog

- Continuous vertical notebook pages, with visible-page culling and preserved page-relative coordinates. A pull past the last page shows a circular progress indicator and localized swipe/release guidance. On release at the threshold, exactly one blank page is appended and the viewport moves to it. The new page is included in normal local persistence and exports. Existing imported PDFs remain single-page, to avoid adding fictitious source-PDF pages.
- In stylus-only mode, drag upward with a finger. In finger drawing mode, use two fingers together (without pinching), start from a margin, or use the new touch-navigation toolbar button. A pinch does not create a page; canceled gestures, stylus strokes and Canvas Lock prevent creation. Single-page mode is available in Document options. Rotated canvases retain single-page navigation.
- Page organizer: add, duplicate, move earlier/later and delete with confirmation; per-page appearance overrides move with their pages. Individual page ink undo/redo histories retained while the editor is open. Page structural edits themselves are not undoable.
- Twelve pen choices plus eraser: original pen indices preserved, with additional gel, technical, pencil, mechanical pencil, directional calligraphy, Arabic calligraphy and marker profiles. Some pens share the existing fixed-width path renderer; this is not a full physical brush/texture library. Named presets can be created, applied, renamed, duplicated, reordered and deleted. Per-tool settings remain persistent.
- Partial eraser clips raw line segments to an eraser circle, preserving surviving stroke fragments and pen style; undo/redo uses immutable replacement strokes. Whole-stroke mode remains available. Hardware pressure is gated on recognized stylus and a reported pressure axis; directional calligraphy nib uses stroke direction, not fabricated tilt.
- Background atomic autosave: UI captures shallow snapshots of immutable committed stroke/page lists, queued to a single ordered writer at 350 ms cadence. Explicit save, export and lifecycle transitions flush the queue. A snapshot is still a full JSON document; Room or per-stroke incremental persistence is not implemented. The worker may lag for very large notebooks, and forced termination before the next atomic save can lose very recent edits.
- Visible pages and cached stroke bounding boxes reduce offscreen rendering. No measured latency or memory claim; full raster/tile cache and dirty-region rendering remain open.

## Migration and compatibility

Package `com.inkora.app`, versionCode 5, min API 26, target API 36. No JSON schema bump or destructive DB migration. Existing v1/v2 loading remains; old brush IDs remain valid. New settings use additive preference keys. Existing project SQLite and PDF storage untouched. The APK is signed with the same development certificate as 0.4.0. This verifies signature compatibility, not a physical installation or full data migration test. Backup important notes before installing in place; do not uninstall the old APK. Production signing credentials are not configured.

## QA

Command-line SDK build, dex, resource packaging, zip alignment and v2/v3 signature verification. JVM tests cover full/partial lock, coordinate transforms, input eligibility, smoothing and pressure math, stacked page hit testing and gap detection, threshold release and cancellation/locking gate policy, coordinate-preserving page rebase, and partial-erasure geometric intersection. Android gesture dispatch, UI visual output, data migration, runtime persistence, device rotation, Arabic handwriting, large documents and physical hardware remain untested in this environment (no Android emulator or device). 

Suggested acceptance checks: open an old notebook; unlock canvas; select stylus-only mode; pull the last page upward until the ring completes, then release; verify one new page; write on it; restart; check page count and ink; repeat with touch navigation, two-finger drag, canceled swipe and lock. Switch single/continuous mode and test zoom. Duplicate/reorder a page with an appearance override. Test partial erasing and independent page undo, named pen presets, original PDF export/import, and all themes on Huawei and Samsung.

## Coverage and remaining limitations

| Area | Status | Outstanding |
|---|---|---|
| Architecture/performance | Partial: dedicated autosave, page geometry, presets, eraser math, culling | Room migration, incremental page/stroke writes, async PDF/IO, modular Activity split, measured performance |
| Handwriting | Partial: smoothing, pressure gate, directional nib | velocity/timestamp smoothing, tilt calibration, advanced palm rejection, button shortcuts |
| Pens | Partial: 12 profiles and named presets | full distinct renderer, physical textures, adjustable nib angles, min/max width, tapering |
| Editing | Partial: partial/whole eraser, per-page ink history | lasso/rectangle transforms, copy/paste, ruler, shapes, layers, pressure eraser |
| Notebook | Partial: continuous page flow, append, duplicate, reorder, delete | rich text/images/audio/tables, two-page mode, tabs/split, bookmarks/links, per-page sizes/templates |
| PDF | Existing annotation and export retained | continuous/tiled PDF, text search, outlines, high-quality vector export and insertion |
| Organization | Existing projects, folders, local library retained | drag-drop, bulk actions, thumbnails, versions |
| UI | Existing semantic themes plus page pull indicator and navigation controls | comprehensive premium redesign and visual verification |
| Storage | Partial: local atomic background snapshots | whole-workspace backup, auth/sync, encrypted store, recovery certification |
| Study | Not implemented | recognition, AI, flashcards/quizzes, math, study center |
| Devices | Build targets API 26–36 | Huawei/Samsung physical testing, memory and latency measurements |

This is a functional development update, not a certified production release. No fake cloud/AI feature or nonfunctional placeholder has been introduced. Build with Android Studio/SDK 36 or the original local SDK command-line toolchain; use the existing signing identity for an in-place upgrade.
