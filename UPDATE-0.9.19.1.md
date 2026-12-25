# INKORA 0.9.19.1 — Stylus-Only Writing & Continuous Pages

## Writing and touch

- Notebooks, PDFs and PPTX presentations accept ink, highlighter strokes and stroke erasing from the stylus tip or its hardware eraser. Stored finger-drawing preferences from earlier versions no longer control canvas input.
- Fingers navigate the canvas and operate the editor controls. Pinch zoom and panning follow the current viewport locks. Both Split View panes use the same input rules.
- The editor routes input by pointer ID and tool type. Android-classified palm contacts are ignored. During stylus contact, secondary finger contacts are filtered from the pen event stream while pressure, tilt and historical pen samples are retained.

## Adding pages

In a notebook using continuous vertical scrolling, reach the bottom of the final page and keep dragging upward with one finger. Release when **Release to add page** or **أفلت لإضافة صفحة** appears. The new page inherits the sheet dimensions, template and preceding page’s appearance override. The viewport moves to it at the current zoom.

Releasing below the threshold, reversing below it, cancelling or flinging settles the viewport without adding a page. Pinches, pen strokes and wheel scrolling cannot insert pages. Split View routes the drag to the notebook under the finger. Reduced-motion settings apply to the viewport transition.

## Writing across sheets

- Adjacent notebook sheets meet at a shared edge in continuous vertical and horizontal layouts. The active stroke stays in continuous coordinates and displays across both sheets during the pen contact.
- On commit, the editor inserts matching boundary samples with interpolated position, pressure and time. Each touched sheet saves its own vector segments through the existing notebook store. The PDF exporter clips them at the same page edge.
- The segments share one edit. Notebook history is chronological across sheets, so one Undo removes the full stroke and one Redo restores it from either sheet during the current editing session. Existing page-local PDF and presentation history still follows the selected document page.

The package is `com.inkora.app` with versionCode 40 and the existing INKORA release signer. Existing notebooks use the same storage format. Additional brush timing information has backward-compatible defaults for older strokes.
