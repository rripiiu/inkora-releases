# INKORA 0.9.17.1 — Test report

Date: 2026-12-06. Baseline: 0.9.17. Verification distinguishes JVM/host tests from physical-device testing.

## Executed

| Check | Result |
|---|---|
| Android SDK 36 Java compilation and D8 native application package | Pass |
| AAPT2 resources, signed APK, zip alignment, package and version validation | Pass |
| Certificate comparison with 0.9.17 | Same SHA-256: bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de |
| Existing JVM regression classes | 49/49 passed |
| New SideDockGeometryTest | Pass; swept different editor/toolbar positions, no overlap and bounds |
| New PdfTextDirectionTest | Pass; English, Arabic, neutral and mixed-direction first strong character |
| PDFBox-Android extraction smoke | Pass; real PDF fixture with English, Arabic, Unicode check mark, exact range 'selection copies real', rotated-page words and nearest positioned word |
| Offline OCR model validation | Pass; both packed models contain LSTM records |
| Bilingual host OCR smoke | Pass; Tesseract 5.5.0, bundled ara+eng models, PSM_AUTO, produced 'Smart selection copies real text.' and 'مرحبا بالعالم' |
| APK OCR native artifacts | Bundled four ABIs and both models; arm64 Tesseract load segments aligned to 16 KiB |
| Highlighter and previous gesture regression | Existing automated suites passed; not physical pixel tests |

The PDF smoke uses the same PDFBox-Android library and production PdfTextLayer code with minimal Android API compatibility shims. The OCR smoke uses the host Tesseract executable and identical models; JNI execution inside Android was not tested.

## Device acceptance — pending

| Scenario | Expected |
|---|---|
| Install as update over 0.9.17 | No data loss; existing history opens |
| Dock in portrait, landscape, Split View and RTL | Fits beside toolbar, follows drag, no dim; no toolbar overlap |
| Scroll cards, pin/unpin, outside tap | Responsive; writing remains active outside dock |
| Tap and repeated paste; long-press card and drag | Correct document and pane, pinned state respected |
| Image/text preview, share, remove and history limits | Data types retained; pinned entries protected |
| Native PDFs in Arabic/English, rotated and multi-column | Word overlay, handles, selected text, line order, actual Unicode |
| System clipboard paste into an external editor | Plain text, Unicode and multiline preserved |
| Text paste and formatting, edit and geometry | Genuine text object, undo/redo, persistent alignment |
| Scanned PDF selected-region OCR | Local recognition, review/correction, text copy; clear failure message |
| Existing selection/capture, intelligent highlight, Smart Word Eraser, tabs, PDF annotations/export | No functional or visual regression |
| MatePad SE 11 (4 GB), Galaxy S24 FE | JNI compatibility, memory, scroll and low-latency handwriting |

No device or emulator was connected. No comparative frame, startup, battery or latency values were measured. Run repeated equivalent workloads on the same device, using gfxinfo, framestats and meminfo, before declaring performance acceptance. Backup before installing and use an in-place update, never uninstall or clear user data.
