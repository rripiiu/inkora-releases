# INKORA 0.9.11 — Intelligent Learning

Release engineering and verification report · 4 December 2026

## Build identity

- Native Android Java application, upgraded from the existing 0.9.10 source tree.
- Package: `com.inkora.app`; version name 0.9.11; version code 28 (previously 27).
- Minimum API 26; compile/target SDK 36.
- APK verified with Android APK Signature Scheme v2 and v3, zip alignment verified.
- Signing certificate SHA-256 matches the original 0.9.10 APK: `bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de`.
- APK SHA-256: `c9b7add2648da714ba8a2a3607731ddadf61b7d55e5c069d74b499d5bd2bb2ee`.
- No Google Mobile Services, mandatory account, paid API, or network handwriting service was added. The only new manifest permission is RECORD_AUDIO, requested in response to explicit recording initiation.
- Same package, greater version code and identical certificate satisfy the package-level prerequisites for an in-place upgrade. Actual installation and old-document migration on a physical tablet have not been tested.

## Changelog and user workflows

### Lecture Replay

Open a notebook or PDF and tap the microphone in the editor bar, or use Document options → Lecture Replay. Name the recording and explicitly grant microphone access. The floating recording panel shows elapsed captured audio and a real amplitude waveform. Pause/resume excludes paused audio samples. Stop finalizes the recording. Reopen Lecture Replay to play, rename or remove a session. The floating playback bar includes play/pause, waveform seek, ten-second seeking and playback speeds 0.5×, 1×, 1.5× and 2×; waveform interaction also works without the separate slider on compact screens.

Newly started strokes receive the active recording ID and captured-audio offset. The page's stable identity and notebook identity provide the enclosing association. Playback can progressively show recorded strokes or show complete ink, highlighting the latest eligible stroke on the displayed page. Tap a linked stroke to seek. Page changes within the same document do not stop recording. Backgrounding or leaving the editor stops recording; recordings never start automatically. Removing a recording removes its notebook association and deletes the corresponding WAV only when no stored notebook references it.

### Smart Pen Gestures

More Tools → Smart Pen Gestures → Enter Gesture Mode. A contextual badge indicates the mode and exits it on tap. Gestures use the actual stylus trajectory, independent of ordinary ink sampling. Scribble crossing selects implicated strokes and asks for explicit erase confirmation; cancel preserves the content. Circles and closed frames select content. Rectangular frames can instead apply a highlight when enabled; underline adds a reversible line. Preferences contain individual toggles and sensitivity. Existing pen selection and Back exit Gesture Mode.

### Smart Math

Lasso → select ink → selection menu → Smart Math. The original geometric recognizer compares actual normalized trajectories with original symbol templates and reconstructs simple stacked fractions and raised exponents heuristically. An editable expression is displayed before calculation. Unrecognized shapes may appear as question marks; all recognition should be confirmed by the user. Solve evaluates numerical expressions using the existing deterministic parser or rearranges supported single-variable polynomial equations (degree at most two), with intermediate algebraic results. Invalid and unsupported expressions give an error. Graph plots a function of x with adjustable symmetric range, grid and axes; insert adds vector curve segments and axes. Copy and insertion of editable equation or result are available. The original handwritten equation remains intact.

### Infinite Canvas

Library creation button → Infinite Canvas. Choose blank, graph grid or dot grid, and name the board. It is a distinct document flag and unbounded signed document coordinate system, rather than a large fixed bitmap or enlarged fixed sheet. Finger pans, stylus draws, pinch changes zoom. Page organizer becomes board navigation with Fit all content, Home position and a tappable minimap. The board maintains its viewport through the same persisted viewport structure. Existing compatible ink, image, text, selection, elements, tape, link and reference workflows operate over signed coordinates. Export menu provides selected/visible region or all-content PDF and PNG, each bounded to 2048 pixels on the longest exported side, plus editable INKORA export.

### Handwriting Recognition and Search

Lasso → selection menu → Convert to Text. Recognition consumes actual stroke points asynchronously. The local original glyph library targets separated Latin uppercase print, digits and symbols. The editable preview can be copied, inserted beside ink, saved for handwriting search, or explicitly used to replace selected ink with Undo support. Teach this handwriting example associates a confirmed word or phrase with its normalized vector pattern; up to 128 personal examples are supported, including user-entered Arabic and mixed-language labels. This is an optional personal template mechanism, not a pretrained Arabic-language recognizer.

Document options → Handwriting search offers current-page or whole-document search of confirmed/indexed regions. Library search includes indexed handwriting text. A matching region is reached using its stable page ID, centered and temporarily highlighted. Unicode NFKC and combining-mark normalization support Arabic text queries. Fingerprints of committed geometry and eraser marks invalidate edited/deleted ink and allow restoration after undo.

### Iconography and UI

The existing centralized `Design.Icon` vector system now uses a 1.65-unit monoline weight on its 24 × 24 coordinate system, with rounded caps and joins. The existing glyphs are original and scale independently of hit targets. Added microphone, infinite canvas, gesture, mathematical, text recognition, copy, paste, rotate and eyedropper vectors; refined undo and redo curves. Common dialogs map English/Arabic action labels to the shared semantic glyph system, keep template mini-previews, and distinguish destructive actions. The launcher icon, Midnight Studio colors, vertical floating toolbar, compact tab header and previous creative shortcuts are preserved. New compatible shortcuts can be selected without growing the default toolbar.

## Architecture

| Component | Responsibility |
|---|---|
| `IntelligentTools.java` | Native UI, gesture dispatch, recognition jobs, lecture recording and playback controls, search, graph and minimap. |
| `LectureAudio.java` | Mono PCM 16 kHz WAV via Android AudioRecord; bounded worker buffer; peak samples and repairable WAV header. Android MediaPlayer handles playback. |
| `StudyIntelligence.java` | Pure Java geometric classification, trajectory-to-feature matching, personal template matching, fraction/exponent heuristics, restricted polynomial parser. No downloaded model or third-party model licensing dependency. |
| `RecognizedInk.java` | Stable-page geometry fingerprints, normalized indexed text and validity checks. |
| `InfiniteBoard.java` | Signed document coordinates, existing tested SpatialGrid index, visible candidate lookup, deterministic layer order, independent live stroke layer and direct vector rendering. |
| `Notebook.java` / `PageStore.java` | Additive optional JSON fields within the existing version-2 document metadata; existing rows remain readable. New stroke session fields default to no recording. |
| `PdfExport.java` | Bounded image and PDF export of infinite canvas regions. |
| `WorkspaceBackup.java` / archive export/import | Include valid lecture WAV files and optional metadata; existing image and PDF assets remain supported. |
| `Design.java` / `HigControls.java` | Shared monoline icon system and context-menu action glyph mapping. |

Audio uses app-private local files identified by validated UUIDs. WAV headers are refreshed during capture and can be rebuilt from saved sample bytes on playback after an interruption. Audio data and notebook timeline offsets represent captured sample duration rather than wall-clock time, excluding pauses. Approximate captured-audio alignment can lag by a recording buffer and is not a hardware latency calibration. Audio backup files are bounded and names validated. Personal templates remain in local preferences (included by workspace backup). Recognition does not use camera OCR or transmit content. No external recognizer or model redistribution is included.

## Protected handwriting verification

Byte-for-byte SHA-256 comparison with the 0.9.10 source archive established that **all pre-existing core-ink production Java sources** are unchanged. The following app-level files are also unchanged:

| File | SHA-256 |
|---|---|
| ProfessionalInk.java | d5bd67faa3dd16ff2af33ce2e51e3f34ddcccc41c77597e5c17a80026952a055 |
| GraphiteBrush.java | 5c4ddd406038820ace68991764d0443a9bdd271d8579954fa00598cc6d1c3f18 |
| StylusJitter.java | 577411e9c06dd692aaef4db91f7e9c9c52374ab31b253b95af3f0b9197f3e968 |
| StylusAudit.java | dabadc9ba7552dedb9fdcbb5eb9c71a1eef187bbe66b066273034f69c26d123b |
| EraseIndex.java | 89198abbd753c2aef4f291f51ec556429fb6382757a018793860580a0282efe3 |
| EraserSettings.java | e28f59759ff08b431143311b389b67d2c79f19e3520c009273c8e15181a03ec0 |
| InkLayerCache.java | 44c32b822f0d5239d4fa8d9ff9217ade5431e9cebb2a97732e90f66f818f21ef |

InkView has targeted extensions for stroke-session metadata, infinite-board dispatch and optional non-destructive replay highlights. Its existing normal pen smoothing, sample interpolation, pressure mapping, palm-rejection logic and stroke brush algorithms were not rewritten. These source comparisons do not establish identical physical-device behavior; that requires execution on the target hardware.

## Test results

All **41 JVM test entry points** completed successfully, including all previous regression suites and four new test entry points:

| Test | Result |
|---|---|
| StudyIntelligenceTest | PASS: synthetic trajectories, simple fraction recognition, Latin capital, math operators, numerical arithmetic including percentage, linear/quadratic equation roots, unsupported cubic rejection, ordinary line/closed/scribble classification and personal Arabic-label example matching. |
| InfiniteGridTest | PASS: 20,000 entries across signed coordinates ±100,000; 1,000 spatial queries; 1,107 candidate visits; spanning large-entry retrieval. |
| LectureAudioTest | PASS: synthetic recoverable WAV header; sample count and actual amplitudes; validated archive filenames. Does not exercise Android microphone or MediaPlayer. |
| RecognizedInkTest | PASS: Arabic search normalization, geometry validity, invalidation after deletion and partial erasure, restoration after undo. |
| Prior core-ink and application tests | PASS: previous pen/erase, viewports/locks, Split View, toolbar bounds, folder deletion, PDF page geometry, color accuracy, creative study objects, timers, undo history and navigation. |
| FullScreenStylusAuditTest | PASS: 48,000 **synthetic** input sequences covering 100 regions, orientation, split widths, zoom, motion directions and sample cadences. |
| APK build | PASS: SDK 36 Java compilation, D8 dex, AAPT2 packaging, zip alignment, signing verification and package/version metadata. |
| 0.9.10 vs 0.9.11 certificate | PASS: exact SHA-256 equality. |

No Android emulator, ADB-attached physical tablet, or Samsung phone was available in this execution environment. Consequently physical microphone recording, audio recovery after real process death, S24 FE/MatePad digitizer accuracy, visual portrait/landscape/RTL rendering, real memory/latency/fps measurements, end-to-end backup and restore, and in-place installation with existing personal documents remain **not verified**. No fabricated runtime screenshots or benchmark results are included.

## Limitations and release readiness

This is an installable development-signed build with functional implementations of all five feature areas, not a fully validated production release. The full specification is not satisfied in the following areas:

- **Recognition:** the original lightweight recognizer supports isolated print symbols and user-trained templates. It is not a general cursive English, connected Arabic, mixed-paragraph or full mathematical handwriting model. Arabic text editing/search and personal examples work at a data/algorithm level; Arabic language recognition accuracy is not established. Automatic all-library recognition and automatic background re-indexing of modified regions are not implemented; users confirm indexed text manually. Region fingerprints prevent invalid search hits.
- **Math:** only supported deterministic expressions and single-variable linear/quadratic polynomials can be solved. Complex roots, symbolic algebra beyond the constrained grammar, arbitrary exact radical/rational simplification and every 2D math layout are not supported. Results use decimal numerical arithmetic; recognition is heuristic and must be corrected where needed. Graph range is adjustable but full gesture pan/zoom and graph-coordinate editing are not implemented.
- **Lectures:** foreground recording only; the optional explicit background-recording service/notification is not implemented. Recording ends when the editor is left or the activity backgrounds. Playback highlights/reveals existing linked strokes on the displayed page and does not automatically turn pages. Newly recorded strokes have captured-sample offsets, not calibrated digitizer-to-microphone hardware time. Audio file format uses 16 kHz mono PCM, approximately 115 MB/hour; each session is capped at about 256 MiB.
- **Infinite Canvas:** the board renders indexed visible vector strokes without a giant bitmap. All board metadata/stroke data still load from one logical page storage record; disk-paged distant-region loading, tile caching and per-spatial-region incremental persistence are not implemented. Coordinates are signed floats with a ±10,000,000 guard, zoom uses the existing 0.25–8× viewport, and precision decreases at very large distances. The minimap is on demand. Export is bounded; very large boards may be downscaled. Some inherited paginated workflows (particularly zoom-writing-window placement and page-specific tools) retain page-relative constraints.
- **Gestures:** recognition is intentionally restricted to dedicated stylus mode. Rectangular selection acts as a group selection, not a new persistent group entity. Gesture thresholds and real false-positive rates require physical stylus testing.
- **Visual verification:** shared icon refinements and new glyphs are implemented; an exhaustive audit of all custom drawn controls in every screen and orientation requires device screenshots. Existing graph, handwriting, audio, and style panels may require further refinement after on-device review.

Before upgrading a primary study device, create an editable/workspace backup in 0.9.10. Install 0.9.11 over 0.9.10 instead of uninstalling. Test with a duplicate notebook, audio session, lasso, a large board, PDF and backup/restore before depending on new features for important study notes.
