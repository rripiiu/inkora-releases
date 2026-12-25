# INKORA 0.9.15 — Smart Ink & Continuous Gestures

## Implementation checkpoint

Native update of 0.9.14. This build includes implementations for the 16 gesture categories; completion of the physical acceptance workflow is not claimed.

- Persistent `gesture.enabled` preference (off initially). Tool, page, editor and lifecycle cleanup no longer clears it.
- Pen Quick Actions default slot 2 now invokes Smart Gestures directly; Smart Math remains in the Tool Center and shortcut chooser. Explicit saved radial customizations are preserved, including an explicitly saved Smart Math slot.
- Normal pen input remains on InkView's ordinary rendering path. Recognition evaluates the completed stylus stroke before commit and leaves unrecognized ink to the existing commit path. Radial hold still rolls back its temporary dot. A small cyan indicator identifies the active layer.
- Conservative scribble geometry uses scale-normalized reversal thresholds and segment intersection. Fully contained intersected strokes are removed; crossing strokes receive local eraser masks. One existing history checkpoint precedes edits. Optional confirmation and haptic feedback in Gesture Studio.
- Held enclosure can select enclosed stroke samples, with the existing selection and transformation mechanisms. Held underline uses the current instrument. Held rectangular highlight uses the existing highlighter brush. Existing SmartShape draw-and-hold arrow remains available.
- Opt-in geometric insertion of space/line and joining with timestamp-based tentative direction; rejects conflicting bounds/unknown direction. Only normal notebooks, not PDF or unlimited boards. Opt-in bracket, held curved arrow undo/redo, and single-stroke cross duplication near active selection use existing history/selection machinery.
- Gesture Studio is available from Stylus settings and Smart Gestures menu. Includes persistent master state, implemented gesture controls, sensitivity, confirmation, haptic, restore defaults, and isolated live InkView practice area.

## Verification and limitations

- Native compilation, resource linkage, dex generation and existing signing identity verified. Package com.inkora.app, versionCode 32, min API 26, target API 36.
- Existing 32 core and 12 app JVM programs plus ContinuousGestureTest were used for regression/geometry checking. Geometry tests cover synthetic scribble, ordinary small marks, straight line, segment intersection, enclosure, scale and radial default. These are not physical stylus tests.
- Added margin-star page bookmarks using persisted study metadata and undo snapshots, held single-stroke F to open the existing manual flashcard draft linked to page, and held double underline within a bounded 1.8-second window. The first underline remains a valid separate undo step. Native animated path demonstrations are available on request; the isolated practice uses the real InkView. Bookmark metadata is new: older 0.9.14 should not be used to open documents containing the new bookmark kind. The gesture draft does not invent recognized text.
- Current scribble recognition supports predominantly horizontal reversing strokes. Dense pages/candidates have bounded fallback; full spatial index integration is pending. The spacing heuristic requires reliable recorded ordering and is not verified with all Arabic handwriting patterns.
- Scribble feedback provides a short clickable Undo banner that dismisses on subsequent input or document changes; other feedback uses native short Toast. Full selection context, curved arrow false positives, highlight opacity/style and precision mask edge cases require device review.
- No connected physical Android device or emulator; no real screenshots, 20-minute handwriting, upgrade-data verification, or ADB performance benchmarks were performed. No frame-time improvement claimed.

## Acceptance procedure

Back up data; install over 0.9.14 without uninstalling. Open a notebook, hold stylus 600 ms, drag to Smart Gestures and release. Write a sentence, scratch a word, continue writing, scratch another word. Confirm persistent state across page, document, split, restart. Hold and drag again to disable. Try held enclosure, drag selected content, undo, and enable optional spacing/undo/redo in Gesture Studio. Test isolated practice first for experimental gestures. Verify original PDF content remains intact. Repeat on MatePad SE 11 and Galaxy S24 FE, including Arabic, equations and 20-minute writing. Compare equivalent frame statistics and memory between enabled and disabled conditions.
