# INKORA 0.8.0-dev — Design and Experience Update

## Input and review

Built on the existing 0.7.0-dev source and release report, preserving package and storage architecture. Reviewed previous Huawei reference, user screenshots showing a stock grey Ink Color dialog, teal switches, dark ink preview on a dark surface, cramped pen settings, and the marked reference with three thickness swatches and three pinned color circles. Apple HIG material/menu/slider/toggle documentation was reviewed. `DESIGN-SYSTEM-0.8.0.md` describes the resulting design rules and limitations. No mock screenshots are presented as a real running application.

## Implemented

### Quick controls

- Exactly three manual Quick Color slots persist via SharedPreferences, distinct writing/highlighter sets and optionally per-notebook keys. Tap applies RGB without changing alpha, width, brush, smoothing or pressure settings. Long press opens the Color Studio for that slot. Color Studio also supports assigning any selected color directly to one of the three slots. Global/notebook scope is in Document options. Slots are independent from recent colors.
- Exactly three configurable width presets for each individual tool (including highlighter and eraser). Tap applies width; long press opens width editor, saves and selects the value. Actual visual width sample and selected-state feedback. Global preference keys also flow through the existing workspace backup.
- Compact two-row toolbar: primary writing/actions; dedicated width and color row visible without scrolling on typical narrow phone widths. Additional selection/text/shapes are available through More on narrow screens; compact toolbar maintains 44–48dp tap targets. Expanded mode intentionally supports horizontal scrolling. Existing toolbar position/hide/left alignment and favorite pen features retained.

### Precision eraser

- New default precision mode for absent legacy customization. If an old user explicitly stored whole-stroke or highlighter-only preference, it is respected; the four clear modes can be changed from eraser settings. Precision and selective/highlighter modes subtract a swept capsule footprint from ink using `Canvas.clipOutPath` around the original stroke render. The capsule bridges consecutive input samples, so fast motion does not leave geometric holes. Actual width, opacity, pressure-variable shape, grain, raw samples and shape metadata are retained; mask can be moved/scaled/rotated along with original stroke. Original PDF and paper are never clipped.
- `eraseMarks` are optional stroke metadata, persisted in current SQLite page rows, exports and workspace backups. Existing notebooks without masks are unchanged. The page transaction replaces the affected immutable stroke object, so undo/redo restores original masks. Whole-stroke mode deliberately removes the entire touched stroke. Highlighter mode targets brush 2 only, selective mode chooses writing/highlight/both. Circular cursor while erasing, configurable width/three width presets and optional pressure-sensitive radius when real hardware reports a pressure axis.
- This is a non-destructive geometric mask rather than splitting strokes into separate independently selectable ends. Fully masked objects may remain in the model, and lasso/whole-stroke hit testing still approximates original centerline bounds. Mask complexity, exact raster edge quality and PDF export clipping need device testing. A point-sweep math test confirms middle/ends and long motion geometry; it is not an Android renderer test.

### App-wide shared design components

- Replaced `MainActivity` stock AlertDialog builder with reusable `HigControls.Builder` for list choices, single/multiple selection, forms, confirmations, sheets and actions. Common semantic palette, bounded scroll, persistent action footer, destructive styling; keyboard-aware window resize. Replaced app-owned SeekBar construction with a custom-drawn native-semantic slider; switch factories remove default teal; text field factory creates adaptive rounded semantic surfaces. Native system file pickers remain unchanged. Notebook creation now uses the shared template selector instead of Spinner.
- Color studio: live hue wheel, saturation and brightness gradient tracks, opacity, editable HEX/RGB/HSV value entry, recent colors, saved favorite colors and named palettes (create/add/rename/delete/select). Color picker assigns pinned slots, and per-pen color indicators update on apply. Opacity gradient uses neutral-to-color approximation, not checkerboard true alpha. Palette import/export, eyedropper and explicit color reordering remain unavailable.
- Pen panel: instrument selector instead of crowded strip, contrast-aware preview on neutral light/dark substrate, fixed Done footer, bounded scroll, tablet anchor and narrow phone bottom positioning. Preview shows unadapted original ink color. Slider/toggle semantics shared across pen, shape, color and other forms. Application starting-window styles follow system theme; accent contrast adaptation and ripple states integrated into shared design.

## Screen-by-screen source audit

| Screen / workflow | 0.8 change | Status |
|---|---|---|
| Startup | Light/dark starting-window resources and accent | No separate onboarding/splash screen redesign |
| All library filters, favorites, trash, PDF, folders/search | Existing semantic surfaces; shared buttons, icon interactions, text field/menus, headings | Not a complete structural library redesign |
| Projects, create/edit project and folder | Shared forms and selectors, semantic controls | Existing card/organization architecture retained |
| Notebook creation / templates | Custom selector and fields, no Spinner | Existing template collection; no full visual gallery |
| Editor / PDF editor | Compact overflow, quick color + width row, text action, precision cursor/masks, preserved existing tools | Not full iPadOS tabs/split renderer |
| Pen library / presets | Shared list/context sheets, distinctive existing icons, compact instrument selector | Pinned multiple named presets/reorder not added |
| Pen / eraser settings | New common slider/toggle geometry, modes, fixed footer, preview | Full pressure/texture/taper editor not added |
| Color picker | New Color Studio | Eyedropper/import/export missing |
| Page organizer | Existing real notebook thumbnails and custom panel retained | PDF thumbnails, page dimension/undo/drag-drop gaps |
| Shape settings / Lasso | Shared buttons/forms, existing Draw & Hold and interactive manipulation | No new shape classifier or object system |
| Appearance/stylus/settings | Shared selection dialogs, sliders, toggles and fields; adaptive palette | Requires full visual and accessibility audit on device |
| Import/export and storage | Shared chooser/confirmation sheet; progress dialog replaced with styled indicator | OS file picker remains platform-owned; expensive operations still have prior limits |
| Backup/restore | Existing workspace backup with new prefs/masks, custom confirmations/progress | Actual restore/migration still untested |
| Account/sync/study | Not implemented; offline local-first retained | No fake UI added |
| Empty/loading/error | Existing semantic empty states, PDF load message, toast errors | Full standardized states and motion still open |

All app-owned dialog call sites in MainActivity now route through the shared builder, except custom pen/page panels which already have their own layout. This is a source audit, not a completed screen-by-screen runtime visual audit. Not every original library screen was structurally redesigned. No real Liquid Glass blur used; near-opaque lightweight materials are the fallback. Screen reader, large font, split-screen, Arabic/English and small-screen IME testing remain open.

## Compatibility, test results and performance

- Package `com.inkora.app`, versionCode 8, versionName `0.8.0-dev`, min SDK 26 / target SDK 36. Original development signature retained. New optional stroke JSON field `eraseMarks`, no destructive DB schema migration. Previous JSON and SQLite notebooks read as before. New preference keys are additive, with no resetting existing document content. Do not downgrade after erasing/editing in 0.8 as old builds ignore mask metadata. Back up important documents before upgrading; install over version 0.7 without uninstalling.
- Eleven automated JVM suites: ViewportTest, InputPolicyTest, StrokeMathTest, PageFlowTest, EraseMathTest, SmartShapeTest, PenDynamicsTest, SelectionMathTest, PageDiffTest, QuickSettingsTest (three independent slots, scope/highlighter isolation and alpha preservation), SweepMathTest (partial midline footprint, preserved endpoints, fast movement, intersection). Compiled and signed development APK with SDK tools. Actual Android runtime, UI visual audit, restart preference test, migration/backup round-trip, eraser raster clipping/PDF export, fonts and hardware performance remain untested here. No physical device or emulator available; no invented benchmark or screen captures.
- Geometry uses cached masks for committed strokes and candidate bounds/segment tests; no full document redraw cache or GPU benchmark. Mask growth and high stroke count require profiling. Background autosave and per-page transactional SQLite from 0.7 remain unchanged. Visual materials avoid blur for 4GB RAM targets.

## Device acceptance checklist

1. Export backup first, install over 0.7. Inspect old notebook/PDF annotations, projects and presets.
2. Long-press each color slot, set HEX/RGB/HSV, apply; verify three pins after restart, pen opacity and width unchanged. Switch highlighter and verify separate set. Change notebook scope; repeat with another notebook.
3. Long-press each width slot, select width, switch pen/highlighter, verify independent persistence after restart.
4. Select precision eraser, draw a long thick or pressure-variable line, sweep through center rapidly; both ends remain visually intact. Undo, redo, restart, export and import archive. Repeat on highlighter, calligraphy and PDF at zoom/rotation. Test whole-stroke and selective modes.
5. Open all menus, check dark/light/AMOLED and RTL, confirm no stock teal accents, readable preview, fixed footer, keyboard and touch targets. Rotate Huawei MatePad SE 11 and Samsung Galaxy S24 FE; measure memory/latency.

## Remaining priority

P0 runtime visual/functional verification and several requested visual features are still incomplete: full app-wide structural redesign, advanced material/motion/accessibility, exact masked selection and performance, richer color palette controls. P1 tabs/split, richer editable objects and PDF tiled/continuous/text capabilities remain. P2 recognition, audio, mathematics/study tools, custom template sizes and sync remain unimplemented. This is a substantive development build, not production-certified or a finished realization of all 30 sections.
