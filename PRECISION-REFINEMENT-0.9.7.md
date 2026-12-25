# INKORA 0.9.7 — Precision Refinement

## Scope

Incremental native Android development candidate based on 0.9.6 Midnight Studio. The supplied five device screenshots were treated as defects, not appearance targets. The Midnight Studio palette, covers, document data model, PDF workspace, library, image tools and approved non-pencil handwriting remain in place. No new network or Google Play Services dependency.

## Changelog and implementation notes

| Owner feedback | Implementation |
|---|---|
| Expanded toolbar too tall, wrapping color/collapse controls | Both editor modes now share one non-wrapping horizontal floating panel; 48dp touch cells, 4dp padding on each side, 56dp overall target. The panel width is the number of displayed cells, rather than the workspace width. |
| Colors and thickness misaligned | Atomic groups of three; when a group does not fit, it is available from More. Eraser hides the color group; its presets have distinct circular previews. |
| Active-tool floating button | Retains the existing drag and normalized-position persistence; the icon tracks the active tool, including lasso. Overlay layout does not reserve document space. |
| Duplicate editor title | Removed name/subtitle from the header and document name from the split pane caption. Names appear in the tab strip; pane caption shows the page position. |
| Oversized tabs | Single header on wider windows; 48dp-high tabs, smaller close glyphs without an oversized close-button background, truncated title, scroll to active tab, tab overflow. Narrow windows get a compact full-width tab row below actions. |
| Split action unavailable in portrait | Split icon always visible in the editor, with a searchable selector of saved notebooks/PDFs, open tabs, favorites, folder paths, new notebook and PDF import. |
| Library split actions | Shared document action menu now says Open in Split View and asks for a second document first. Home resume, library grid/list and folder menus expose the action. Existing same-document page and saved-split restoration are supported. |
| Incorrect history icons | Original matched cubic arrow glyphs, mirrored for RTL; reduced alpha when the corresponding history is globally empty. |
| Study Hub lost navigation | Uses the tablet auxiliary sidebar when expanded and selected; otherwise shares the compact navigation bar with Home and Folders. Navigation includes Home, Folders, Study Hub, Favorites, Trash and Settings. |
| Missing Pause/Resume | New persisted FocusTimer state machine: idle, running, paused, completed; duration presets, start, pause, resume, stop/reset and next session. No background ticking job; one view-bound display callback. Completed sessions counted once; stopped/reset sessions not counted. |
| Pencil looked like ink | Only new brush-8 strokes use version 2 graphite rendering. An immutable 64×64 document-space alpha grain tile, color filtering, pressure-dependent density, existing geometry and lighter edge grain simulate graphite. Other pens and existing pencil strokes retain prior rendering. |

## Toolbar sizing — deterministic source model

The layout strategy reserves 16dp workspace edge clearance and includes the 8dp panel padding. Compact layout uses the active pen, highlighter, eraser, lasso, grip, More and collapse where space permits. Color groups, thickness groups and undo/redo are included only when their complete group fits. The following figures are calculations, not measurements from a running tablet.

| Workspace width | Non-eraser visible group design | Calculated panel height |
|---:|---|---:|
| 360dp | seven essential cells; colors and thickness in More | 56dp |
| 600dp | essentials and all three pinned colors | 56dp |
| 840dp | essentials, colors, thickness and history | 56dp |
| 1280dp | same wrap-content panel; does not fill the whole viewport | 56dp |

Split View uses the active pane width if the complete ten-cell basic color toolbar fits, otherwise the workspace width; layout never wraps into a partial row. Existing divider avoidance is retained, subject to space availability.

## Protected handwriting boundary

The baseline SHA-256 manifest was generated before editing and verified against the 0.9.6 source archive. Of 31 protected production source files, 29 are byte-for-byte identical. Only InkView.java and ProfessionalInk.java differ; their exact diffs contain only versioned Pencil routing:

- InkView: new graphite strokes use existing persisted engine field value 2; selection refinement retains version 2 only for those strokes.
- ProfessionalInk: new graphite-only branch on brush 8 and engine >= 2; the existing paths, smoothing, interpolation, geometry, input sampling, pressure curve, eraser and other live/committed rendering branches remain unchanged.
- GraphiteBrush.java is the new Pencil-only paint implementation; no texture is generated per sample. The long-stroke incremental geometry path remains available.
- Notebook.java, page persistence, image-attached stroke copies, and all core-ink production classes are byte-identical. Existing saved strokes retain engine 1 (or legacy engine 0); no destructive conversion is done.

The existing sample model records pressure but not tilt. This candidate deliberately does not invent tilt readings. Pressure influences existing stroke width and mean graphite density for the new brush. Hardware pressure-dependent visual behavior, long-stroke latency, texture at real device zoom levels and a real graphite comparison remain device acceptance items.

## Verification performed

- Native Java compilation, D8 conversion, resource compilation/linking and zip alignment.
- 28 existing JVM regression programs pass, including stroke smoothing/pressure curves, geometry, pen dynamics, viewport and split state, navigation, eraser indexing and bounds.
- New PrecisionRefinementTest passes deterministic layout tests at 320/360/600/840/1280dp, including eraser group behavior. Injected clock and fake preferences verify exact elapsed milliseconds across pause/resume, recreated timer, duplicate-start prevention, completion accounting and legacy timer migration.
- Baseline digest verification: 29 protected files exact, two authorized Pencil-only changes confirmed by exact replacement comparison.
- Package com.inkora.app, versionCode 17, versionName 0.9.7-precision, minSdk 26, targetSdk 36. APK uses the same development certificate as 0.9.6, SHA-256 bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de.

## Acceptance gate — not verified on Android hardware

No connected Huawei device, Android emulator, adb executable or KVM was available in this environment. Consequently this build is not represented as production/device-certified; no actual 0.9.7 runtime screenshots, screenshot comparisons, real-pencil comparison, frame-time, CPU, memory, stylus latency or long-session benchmark values are supplied. The screenshot review is source/design-based only.

Required follow-up on AGS6-W09 and compact Android phone:

1. Install over 0.9.6 after exporting a backup. Confirm the old documents, images, folders, settings, pen colors and study history remain intact.
2. Photograph or capture actual app screenshots of the 12 required acceptance states: portrait toolbar, landscape toolbar, tabs/header, split selector, expanded split toolbar, collapsed split toolbar, context action, landscape Study Hub, portrait Study Hub, running timer, undo/redo, pencil comparison.
3. Expand/collapse/drag at each orientation, repeatedly change tools and verify active icon, no canvas resize, no accidental ink and unchanged zoom. Verify color/width overflow groups remain accessible.
4. Exercise all three split document combinations, same-document pages, named-folder searches, new notebook and PDF import. Check independent pane page/zoom and tool routing before and after rotation.
5. Start/pause/wait/resume/rotate/background the timer and reopen it after editing. Confirm completed statistics count exactly once.
6. On a pressure-capable stylus, write light/heavy strokes using the Pencil, compare old/new Pencil and all other pens, verify erase/export/undo and long live strokes.
7. Collect startup, navigation, document-open, frame/jank, memory, GC and input latency metrics against 0.9.6. Repeat 15/30/60/120-minute study sessions and 100+ Back/toolbar transitions; measure, do not estimate.

### Known limitations

- Full Android visual and hardware execution gate is outstanding; do not interpret compilation or JVM tests as passed device acceptance.
- On narrow screens entire secondary groups move into More; this intentionally trades direct access for reliable 48dp targets.
- Very narrow split panes may require using workspace-wide toolbar placement rather than fitting all controls within one pane.
- History enabled-state is conservative (history across the current document, not an exact current-page count).
- Pencil tilt is unavailable in the existing sample model and is not simulated. The look and performance must be confirmed on the real tablet.
- Existing wider roadmap functions, storage formats and unrelated UI screens were not redesigned.

## Installation

Back up important notes using the existing export/backup feature. Install the new signed APK directly over 0.9.6; do not uninstall first. Same package and signing certificate, higher versionCode. Android installation and real data preservation must be confirmed on device; no destructive database migration or reset is included.
