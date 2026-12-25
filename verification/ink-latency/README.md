# Ink latency and save batching

Source baseline: INKORA 0.9.29, the newest complete source archive recovered.
The 0.9.30 APK is a separate binary and its source was unavailable.

## Finding from code inspection

Single-page pen append previously ran preview cache comparisons and prepared
a notebook snapshot before each completed stroke returned to input handling.
The 350 ms autosave window coalesced disk writes after that preparation.
This release coalesces snapshot preparation too, for ordinary appends only.
Snapshots are still handed to the ordered writer after preparation on the UI
thread. Eraser edits flush pending appends before starting, and the existing
navigation and background flushes remain in effect. The preview cache evicts
the changed page and waits 250 ms before requesting new previews after append.

## Device measurements outstanding

No physical device was connected. There are no before/after latency, p95,
memory, or screen recording results for this release. This release has no
sync changes or SQL migration. The library filters metadata in memory in
MainActivity.books(), so a PageStore index would not speed up that path.

On each physical device run the signed baseline and new APK with identical
pens and copies of the same empty and dense sheets. Capture Perfetto with
input, frame timeline, scheduling, application traces and GC. Compare first
down, sustained movement, lift followed by down, and writing after 5, 10,
and 15 minutes. Include ballpoint and highlighter. Trace slices are named
INKORA input down, INKORA input up, INKORA input event, INKORA canvas,
INKORA snapshot page, and INKORA prepare save batch. The new stylus sample
age counter measures event age at app dispatch, so it does not measure
display output. Use external high-speed video for contact-to-visible ink.

Verify last stroke after immediate exit and background, plus reopen, split
view, undo/redo, erasing, and both pen slots.
