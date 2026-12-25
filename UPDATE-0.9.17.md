# INKORA 0.9.17 — Smart Selection & Universal Clipboard

Base: 0.9.16.1. Package: com.inkora.app. Version code: 36. Minimum SDK 26; target 36.

## User workflow

- Expand the writing toolbar and tap the dashed rectangle/scissors control directly below Eraser. Long press opens the anchored mode selector: Area Capture, Lasso, Text Selection, Freeform Capture and Clipboard History.
- Drag a rectangle (or trace a closed freeform boundary). Eight handles allow adjustment; drag within the region to move it. Tap outside to dismiss.
- Copy Image captures the actual page into a PNG. Copy Text uses native PDF text where supported or editable notebook text. Copy Editable Content and Cut operate only on fully contained editable ink, images and text, never the imported PDF itself. Locked images are not cut.
- Hold a finger on a destination page, select Paste or Clipboard History. Ctrl+V pastes the most recent internal item. Pasted images are independent editable image objects selected for transformation. In Split View a short-lived drag pill allows dragging copied content to the other pane.
- History provides thumbnails, text/ink/group entries, removal and clear, retention across sessions, a 5/10/20-item limit and 1024/2048 pixel capture edge options. Its metadata is private no-backup application storage. Clearing history removes its references, not image assets used by documents.

## Engineering

- SmartSelection.java handles document-space touch routing, native contextual controls, capture, PDF text API integration, clipboard and Split View drop handler.
- CaptureGeometry.java provides bounded bitmap dimensions, rotated-image bounds and guarded placement.
- Capture uses a page-local snapshot and detached renderer; Infinite Canvas queries the existing spatial index. PDF region decoding uses a translated/scaled PdfRenderer matrix, not the interface or a full-page bitmap. The worker decodes relevant images, composites, encodes PNG and stores the asset. Maximum 3 MP and configurable longest edge.
- The existing HighlighterLayer composites directly onto the original rendered background before ordinary ink and text. No selection affordances or editor interface are captured.
- Native text selection uses Android 15+ or Android S SDK Extension 13+ where the public API is present. Text and Unicode are transferred without fabricated recognition. Older devices retain visual capture and editable notebook text.
- Clipboard stores image content on disk and editable entries in a capped 8 MiB atomic private history file. Cut only mutates the source after retaining the corresponding content. Cut/paste checkpoint existing per-page undo state. Existing document image assets are reused.
- Existing image editing, selection, handwriting, highlighter, Smart Gestures, Smart Word Erase, radial menu, study tools, document formats, backend, themes and launcher branding remain in place.

## Outstanding requirements

This is a real signed native APK, not a fully accepted release. The project does not include an Android offline OCR engine or Arabic and English OCR model assets. Scanned pages therefore support image capture, not local OCR in this build. Native PDF text extraction is unavailable on older Android/HarmonyOS devices without the public text API. The native PDF selection range is represented by rectangular handles rather than fully tested per-line text selection handles. Native extraction ordering on real bilingual PDFs needs device verification. No physical Android device or emulator was connected; rendering, touch, split transfer, upgrade, capture quality, undo, persistence, export and performance need the checks in TEST-REPORT-0.9.17.md. No benchmark claims are made.
