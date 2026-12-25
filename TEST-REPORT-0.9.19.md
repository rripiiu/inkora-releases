# INKORA 0.9.19 — Verification report

## Build and signature — PASS

- Compiled existing native Java Android sources and core-ink with SDK 36 / ECJ.
- D8 produced native DEX; AAPT2 compiled and linked Android resources; APK aligned and signed.
- APK signature verification and alignment verification succeeded.
- Package `com.inkora.app`, versionName `0.9.19`, versionCode 39, minSDK 26, targetSDK 36.
- Release certificate SHA-256 for both 0.9.18 and 0.9.19: `5a3addc053cb5a82e113aa7f2b6af06580399c469df778f39f6be30ec630f142`.
- Release signer: CN=INKORA Release, O=INKORA, C=OM.
- Device installation and preservation of live user data are not verified; same-signature compatibility is verified at the APK level.

## Automated host tests — PASS

35 core-ink and 18 app-side host test classes passed (53 total). App tests used the existing host Android API stubs; these are logic tests, not device instrumentation.

| Area | Result |
| --- | --- |
| New PPTX source parser | Passed: generated 4:3 fixture, relationship order, original slide dimensions, internal relationship paths, external relationship exclusion and unsafe XML rejection |
| Input policy | Passed: standalone finger accepted despite recent hover and reported contact size; pen-contact exclusion; viewport lock and gesture exclusivity |
| Split viewport | 500 independent viewport resizing/lock/page scenarios passed |
| Radial gesture geometry | 6,000 pane/edge configurations passed |
| Stylus diagnostic geometry | 48,000 synthetic sequences passed |
| Smart Word Eraser | English/Arabic-style geometry, detached marks, adjacent lines/words, synthetic undo/redo and three modes passed |
| Fluid layout | 17,572 synthetic safe-area configurations passed |
| Highlighter | Layer routing and 65,536 reference blending combinations passed; not device pixel rendering |
| Existing core tests | Brush behavior, history, toolbars, page layout, selection geometry, erasing, viewport, folder paths, navigation, replay and study logic passed |

## Device/manual regression — NOT RUN

No physical Android device or emulator was available in this environment. The following are necessary before declaring full production acceptance:

1. Update an existing signed 0.9.18 installation on the Huawei MatePad SE 11 AGS6-W09 and Samsung Galaxy S24 FE. Check existing notebooks, PDFs, preferences, clipboard history and gestures.
2. Import real 16:9, 4:3 and custom PPTX files from the FAB, document picker, Open With and Share. Validate dense Arabic and English slides, diverse fonts, gradients, images, tables, charts and layout/master fidelity.
3. Annotate slides with pen and highlighter; test eraser, Smart Gestures, radial shortcuts, undo/redo, text selection handles, OCR and cross-document clipboard. Verify genuine Unicode text in external apps.
4. Swipe to open the navigator, pin/unpin, switch slides, enter presentation mode and leave it, test portrait/landscape and split panes. Confirm no viewport shift.
5. Finger taps and long presses on overlay controls, finger edge swipes and toolbar drags; repeat while handwriting with a real palm contact. Check hardware-specific palm rejection and controlled multi-touch.
6. Insert, move and remove notes pages, reopen, inspect annotations and page mapping, duplicate, export annotated full/selected/current-page PDF and PNG, copy original PPTX, archive/restore and backup/restore.
7. Test large decks and 20-minute handwriting in both orientations; compare startup, import latency, jank, RAM and stylus latency to 0.9.18. No performance numbers are claimed without device measurements.

## Acceptance status

Build and signing passed. The implemented presentation and input changes are present in the APK and source. Full Microsoft PowerPoint visual fidelity, device end-to-end behavior, export pixels, OCR accuracy, physical input handling and performance are not yet verified. See the update documentation for unsupported or approximate renderer elements.
