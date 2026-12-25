# INKORA 0.9.10 — Creative Study Tools

## Changelog

### Study Tape
- Draw a horizontal or vertical rectangular tape over notebook/PDF content. Six color swatches, a striped style and minimum thickness controls.
- Finger tap reveals/conceals; long-press opens move/resize geometry, duplicate, delete and reveal options. Page/document hide/reveal controls support undo/redo.
- Independent immutable study objects, persisted with stable page IDs. No modification of concealed content.
- Active-recall review uses the underlying cropped page in a temporary answer view, with reveal toggle, correct/incorrect and session progress. Available from More Tools, document options and Study Hub.

### Smart Reference
- Rectangular capture and Lasso selection capture; bounded crop rasterized from the current document appearance, compressed and stored asynchronously in the existing content-addressed image store.
- Contextual Copy, Insert, Linked, Source and drag actions. Copy uses an in-app clipboard. Drag in the existing editor window targets either document pane; linked image receives source badge below its geometry.
- Source document ID, persistent source page ID, region, name and preview are stored. Source navigation resolves current page index after reordering, reports missing/trashed files or deleted pages, and can open beside the current document.
- Unloaded PDF pages/images are not captured as placeholders; asks user to wait. Crops preserve currently visible tape masking. Reference images remain editable with existing image controls, but the source crop itself is a raster preview, not a live editable reconstruction of PDF contents.

### Elements Studio
- Lazy list previews, search, collection filtering and favorites. Capture editable region or Save as Element from Lasso.
- Saves vector strokes (including shape/pressure/erase metadata), editable text and image objects with original proportions; inserts using a single undo checkpoint, selects inserted vector strokes for existing Lasso transforms.
- Custom collection creation/rename/duplicate, element rename, reordering, moving between collections, favorite, delete and copy. Original built-in academic and study vectors/labels include arrows, table, process flow, graph axes, network topology, study cycle and math/academic labels.
- Tap to insert or choose Drag to page and drag from the editor overlay. ZIP collection export/import includes validated JSON and referenced image assets.
- Mixed element content remains independently editable: vector group via Lasso, text via typed-text controls, images through existing image editor. A single persistent transform group containing mixed vector/text/image objects is not implemented.

### Ink Replay
- Compact bottom playback panel: play/pause, restart, seekable timeline and 0.5× / 1× / 1.5× / 2×. Page or selected ink playback.
- New committed strokes save wall-clock recording timestamp and existing sample timing. Legacy/unreliable timestamps explicitly labeled approximate.
- Replay uses read-only partial stroke rendering with existing brush renderer and erase masks. Original committed strokes and viewport are not changed by playback.
- This is playback of current committed strokes, not a historical undo/erase event log; old or generated shape timing can be approximate.

### Zoom Writing Window
- Bottom magnified writing panel, movable document-space target rectangle, 1.5×/2.5×/4× controls, previous/next position, auto-advance, line wrapping in both directions, minimize and close.
- MotionEvent transform maps all coordinates to the existing canvas, retaining pressure and historical points. Existing engine commits a single stroke; no duplicate ink view/document. Scoped input scale accounts for magnification in jitter and screen-sized eraser calculations.
- Supports loaded notebook/PDF pages. Existing stylus-only and PDF finger-navigation policy is respected; use stylus where finger writing is disabled. Window closes when changing pages, panes, or device orientation and can be reopened.

### Smart Links
- Create from selected ink or rectangular regions containing typed text/images/shapes; label/underline marks keep original content visible.
- Targets current notebook page, another notebook/PDF page, saved or copied reference, or explicit HTTP(S) website. Tap opens contextual Open, Preview, Edit, Copy, Remove and Open in Split View. Copied INKORA link URIs can be pasted via the link destination menu.
- Preview shows the saved excerpt or destination document cover and resolved page number; external websites open in the browser on user action. No external deep-link handler is registered.

## Storage and integration

- Existing document version 2 remains supported. Optional page IDs, study objects and stroke recording timestamps are added; prior notebooks derive stable legacy page identity on load. Page duplicate/reorder/delete and notebook copy/import remap metadata. Existing editable notebook archive and workspace backup include these fields. Element catalog is included in workspace preferences with referenced assets; restoring merges element IDs instead of overwriting existing elements.
- Study overlays integrate with existing bounded per-page history and autosave. Document-wide tape toggle creates whole-catalog undo entry on the initiating page.
- Existing compact vertical toolbar remains; More Tools gains contextual entries and allows one optional creative shortcut. Lasso, document options and View menus expose feature-specific actions.
- No cloud accounts, paid APIs, GMS dependencies or network-backed study features. Website links require external connectivity only when the user opens them.
- No 0.9.11 reserved feature has been added.

## Automated verification

| Test | Result |
| --- | --- |
| Existing core / app regression suite | 36 existing JVM test programs passed |
| CreativeStudyToolsTest | Passed: page identity survives reorder, snapshot independence, deleted page detection, timed/approximate replay, original built-in vectors |
| Zoom geometry | 4,800 transform cases across four source zooms, four rotations and three magnifications |
| Existing stylus precision | 48,000 synthetic stroke sequences retained and passed |
| Existing palette accuracy | 10,000 ARGB round trips passed |
| Protected engine comparison | Core ink, GraphiteBrush, EraseIndex, ProfessionalInk, StylusJitter, StylusAudit, StylusDiagnostics, PDF page renderer/strip, ColorStudio, ColorPalettes, CanvasEyedropper and PaletteExtraction are byte-identical to 0.9.9. InkView changes are limited to new objects/history/render filtering, timestamp metadata and scoped magnification input scale. |
| APK | com.inkora.app; versionName 0.9.10, versionCode 27, min SDK 26, target SDK 36; alignment and signing verified. Certificate SHA-256 matches prior build: bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de. |

**No connected Android device or emulator was available.** Compiling and passing pure JVM tests are not proof of actual device rendering, gesture routing, SQLite persistence, SAF file import/export, elapsed performance, or upgrade over actual user data. These remain physical acceptance prerequisites.

## Physical-device acceptance checklist

1. Back up data before installing over 0.9.9 without uninstalling. Verify existing documents, Color Studio, PDF scrolling, toolbar, split and autosave.
2. In a notebook and PDF, draw tape, reveal/conceal, long-press geometry/duplicate/delete, undo/redo, close/reopen, hide/reveal whole document and review answers. Confirm underlying ink remains unchanged.
3. Capture a diagram in PDF, insert into same notebook and drag into another pane, tap source badge and open source in current/split view. Rename and reorder the source and delete a test source page; verify missing-content message.
4. Save vector element, mixed image/text region, search/favorite/rename/reorder/insert/transform, export/import collection and workspace backup/restore. Check all image assets.
5. Replay newly drawn and legacy strokes at all four speeds and seek both directions; exit and compare full document. Test selected shape and highlighter replay.
6. Open magnified writing window, draw with stylus at all zooms, erase, auto-advance and wrap RTL/LTR. Verify correspondence and exactly one stored stroke, rotation and PDF annotations. Retest on MatePad SE 11 and Galaxy S24 FE, portrait/landscape, English/Arabic, all appearance modes, and extended writing sessions before production release.
