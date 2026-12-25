# INKORA 0.6.0-dev — Professional ink, Draw & Hold and toolbar refinement

## Scope

Built on 0.5.0-dev. Reviewed prior source, APK package/signature, 0.5 release report, Huawei pen and swipe-page references, and the actual user screenshot showing 13 repetitive generic toolbar icons occupying the toolbar. The default now exposes only ballpoint, highlighter, eraser and the current additional pen, plus pen library, shape controls, lasso, color, undo and redo. Expanded mode retains access to all instruments. No mock screenshot is represented as a running application.

## New ink renderer

New strokes carry `engine=1`; old strokes have default `engine=0` and retain their previous drawing implementation. Optional per-stroke fields store timing, nib options, highlighting order and shape metadata. Legacy notebook schema v1/v2 remains readable. New renderer builds a single filled vector path for round variable-width pen geometry, with pen-specific pressure/velocity/taper curves. Geometry of committed strokes is weakly cached. Translucent ink retains width response rather than falling back to a fixed-width path. Graphite and mechanical pencil add deterministic grain marks; calligraphy uses direction-sensitive width and user angle, not hardware tilt.

| Instrument | New rendering behavior |
|---|---|
| Ballpoint | Mostly consistent width, mild pressure and speed change, lower density |
| Fountain | Stronger pressure contrast, speed response and tapered endpoints |
| Gel | High density and relatively stable broad width |
| Fineliner | Uniform narrow width, no pressure control |
| Technical | Uniform precise width, different nominal width factor |
| Graphite | Pressure/velocity-dependent width, low density and grain |
| Mechanical pencil | Narrower pressure range, denser grain |
| Brush | Strong pressure response and end taper |
| Calligraphy | Directional nib width and adjustable nib angle |
| Arabic calligraphy | Separate default reed angle, directional width |
| Highlighter | Uniform single-path coverage, optional square/round cap and joins, customizable alpha, optional behind handwritten ink |
| Marker | Broad square/round path, distinct density and default opacity |

This is a stylized vector renderer, not a full physical brush simulation. It does not model every listed nib/texture property, GPU prediction, true optical ink behavior or hardware tilt calibration. Width/density signatures are checked by a JVM test; visual equivalence and latency are not measured.

## Draw & Hold

- Stationary endpoint timer defaults to 500 ms and can be changed 250–1000 ms; moving beyond 3dp resets the timer. Works only during a live eligible drawing pointer, not during scrolling, erasing or selection. Canceled input discards the tentative stroke.
- Conservative offline geometric detection: straight lines with near-horizontal/vertical correction, optional 15-degree angle snapping, circles, axis-aligned ellipses, squares, rectangles, triangles, generic closed polygons with up to ten corners, and a single-stroke arrow pattern. Curved arrows and irregular polygon variants are best-effort; diamond, parallelogram, trapezoid and star are generic polygon approximations, not fully classified/canonicalized. Double-headed arrows are not implemented.
- After correction, holding and moving the pointer scales the shape around its center or adjusts the endpoint of a line. Haptic tick marks conversion. Shapes are stored as corrected vector samples with their original samples retained in a separate optional field. First undo restores the raw stroke, second undo removes it; saved undo history across restarts is not provided. Shape color, size, opacity, and brush remain. Corrected shape pressure is averaged from input. Corrections use immediate preview, not a tweened animation.
- Same pipeline supports highlighter, notebook pages and PDF annotation. To reduce accidental conversion, shapes need sufficient size and confidence, and small punctuation is rejected; actual Arabic/math handwriting false positives have not been measured. Disable Draw & Hold for normal text if needed. This pipeline is geometric, not language-aware recognition.

## UI, controls and editing

- Original distinct outline icon geometry for each pen, active/inactive states and ink color dots. Long-press now selects the exact pen before opening settings. Compact/expanded toolbar, top/bottom arrangement, left alignment and hide/show are configurable from document options. Pen library opens all instruments. Existing favorite bar and named presets are retained, with new nib options persisted per preset.
- Interactive pen settings preview, thickness, opacity, smoothing, pressure response and toggle for relevant brushes, angle for calligraphy, square/round highlighter nib, behind-ink toggle, global Draw & Hold switch. Highlighter palette includes yellow, green, blue, pink, orange, purple and cyan. Hue wheel, saturation/brightness/opacity, editable HEX, RGB readout and recent colors. Custom named color palette manager, editable RGB input and eyedropper remain open.
- Freeform lasso or rectangle via the toolbar, selects strokes containing sampled points within the selection. Actions: delete, duplicate, recolor with current pen color, change thickness, enlarge 125%, rotate 90 degrees, move 25 document units down/right, copy, cut and paste. Mutations use page undo/redo and retain original raw samples where applicable. Selection transforms are menu-based, not free-drag handles. Clipboard is session-local. Partial and whole eraser kept, with highlighter-only filtering.
- Continued vertical notebook pages, swipe-to-add, projects, local storage, PDF annotation and export remain. Behind-handwriting order also used by flattened PDF export; PDF background text cannot be independently layered by current raster PDF engine.

## Compatibility and verification

VersionCode 6, versionName 0.6.0-dev, package `com.inkora.app`, SDK 26–36. Same development signing certificate as 0.5.0. New optional JSON fields default safely on old files; old brush indices remain unchanged. No destructive storage or database replacement. Verify by installing over the previous version, without uninstalling, after backing up important notes. Production release signing keys were not available.

Automated core tests: viewport locks/coordinates, input policy, smoothing/pressure curve, continuous page flow, partial eraser geometry, line/square/rectangle/triangle/circle/ellipse/arrow recognition, small punctuation rejection, and distinct signatures for all twelve pen profiles. Actual Android event dispatch, rendering and persistence/upgrade on a device are not tested here. No emulator or physical Huawei/Samsung connected, no real output screenshots or performance figures. Build verification is not a substitute for device acceptance tests.

## Remaining requirements

Still open: fully independent physical brush engines, advanced pressure curve editor, adjustable taper/texture/min-max widths, real tilt, hover, button calibration, shape library and double arrows, fully canonical polygons, free-drag selection handles, page thumbnails/bookmarks/undoable structural edits, templates with variable page size, rich text/images/audio/tables/layers, split view/tabs, full premium redesign, PDF tile/continuous/text/outline support, workspace backup/restore, auth/sync, incremental storage/Room, background PDF processing, recognition and AI study tools. Existing full JSON snapshot autosave remains. This is a development update, not production certification.
