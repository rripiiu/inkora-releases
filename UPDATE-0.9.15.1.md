# INKORA 0.9.15.1 — Smart Word Eraser

## Fix

The previous continuous scribble erase removed covered strokes or applied narrow segment masks to crossing strokes. Detached dots and letter pieces could survive because they did not cross the scribble. The new default removes original vector stroke records belonging to a geometrically associated local handwriting group, rather than masking only the scratch trajectory.

## User-facing changes

- Smart Word Erase (default): expand a genuine intersection into nearby same-line letter bodies and uniquely associated small marks. Multiple directly hit words may be removed. Existing nearby unrelated ink is not globally cleaned.
- Whole Stroke Erase: remove exactly the directly intersected stroke records.
- Partial Erase: retain existing swept segment-mask behavior, without expanding the target to neighboring letters.
- Persistent `gesture.eraseMode` preference; existing users default to Smart Word without a migration or data reset. Restore gesture defaults restores this mode. Existing erase-confirmation preference is respected; default immediate execution is unchanged.
- Scribble detection recognizes horizontal, vertical and diagonal reversals using four projected axes and density/zoom-scaled thresholds. A scratch with no genuine target follows the ordinary ink path.
- Gesture Studio is accessible from Settings > Stylus > Gesture Studio, editor More/Document options > Gesture Studio, or Tool Center > Smart Gestures > Gesture Studio. Radial action remains a direct toggle.
- Animated Smart Word demonstration draws a partial scribble over a handwritten word with a detached dot; the word and dot disappear while its neighbors remain. The isolated practice canvas uses the actual editor engine and prevents its parent scroll container from intercepting stylus strokes.
- A single existing page-history checkpoint covers each successful erase. Undo and Redo use existing vector snapshots. Continuous state, active writing instrument, color, and thickness remain unchanged. Existing compact Erased / Undo feedback is retained.

## Implementation and performance

`SmartWordErase` performs local geometric grouping without OCR or network access, using height estimates, same-line overlap, horizontal spacing, stroke dimensions and timestamp separation when available. Detached marks are assigned to compatible nearby body strokes rather than used to bridge separate words. Shapes, highlighters and wide horizontal bars are not expanded as handwriting bodies; explicitly intersected shapes remain actionable. Ambiguous competing lines favor preserving detached marks. This is conservative geometry, not semantic word recognition.

The scribble first queries a local spatial region. Normal pages build the existing EraseIndex over the current page only; Infinite Canvas reuses its spatial grid. No other page or PDF base content is scanned or mutated. The expansion window, local candidate count (480) and hit-pair work are bounded. Excessively dense neighborhoods fall back to direct stroke targets, and over-budget hit testing preserves the scratch as ordinary ink. These safeguards can leave uncertain fragments rather than risk deletion of unrelated content. Long words beyond the bounded local window and very tightly spaced words remain heuristic cases.

The existing checkpoint invalidates the committed ink layer and Infinite Canvas index before editing. Smart/whole modes delete actual records from the page list, which is the existing authoritative storage/export representation. Partial mode intentionally uses masks. No schema, package identity, signing identity, launcher icon, ink renderer, or core-ink implementation was changed.

## Verification

- Native Java compilation, D8 dex, AAPT2 resources, ZIP alignment and signed APK verification: passed.
- 46 JVM test programs (32 core-ink, 14 app) passed, including new `SmartWordEraseTest`.
- New synthetic tests: English letter-group deletion from a single hit; detached dots and cross strokes; Arabic-style disconnected ink and diacritic association; adjacent word/line protection; multiple target groups; math bar and shape protection; three mode target sets; synthetic snapshot undo/redo; horizontal/vertical/diagonal strokes; scale invariance; no-hit and non-gesture cases.
- Existing regression cases cover split viewport geometry, PDF strip coordinates, Infinite Canvas spatial queries, eraser masks, page history and pointer policy. These are not equivalent to real Android integration testing.
- Application ID `com.inkora.app`, version 0.9.15.1, code 33, API 26 minimum, target 36. Signing fingerprint matches 0.9.15: `bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de`.
- No physical device or emulator available. Actual stylus handwriting, mixed mathematical expressions, all zoom levels, saving/reopening, PDF export, split panes, upgrade and rendering ghost checks on the Huawei MatePad SE 11 and Galaxy S24 FE remain unverified. No performance measurements are claimed.

## Physical-device acceptance

1. Back up notebooks and install directly over 0.9.15 without uninstalling. Check existing documents.
2. Open a notebook and toggle Smart Gestures with the radial shortcut. Write `my ink page`, with a separate dot on `i`. Scratch only the middle of `ink`; confirm all intended letters/dot disappear and the neighbors remain. Repeat with Arabic letters/dots, cursive, equations and another line.
3. Test all three modes through Gesture Studio, repeated erasing, vertical and diagonal scratches, multiple target words, ambiguous detached marks, and ordinary ink on an empty region.
4. Undo and redo, zoom, scroll, change pages, save/reopen, restart and export PDF; verify no erased vectors reappear. Test PDF annotation without changing original PDF, Infinite Canvas and Split View without affecting the other pane.
5. Confirm writing remains immediate, the pen and Smart Gestures remain active, and the practice canvas works. Compare performance on the same device/workload with 0.9.15.
