# INKORA 0.9.17.1 — Side Dock & True Text Extraction

Upgrade from 0.9.17. Native package com.inkora.app, versionCode 37, minimum SDK 26 and target SDK 36. Existing signing identity retained.

## Clipboard Side Dock

- The former centered clipboard history dialog is replaced by a native, non-modal matte floating dock beside the writing toolbar (reference B).
- Dock placement follows toolbar drag and layout updates, selects the side with available space and clamps to the editor. Narrow split panes fall back to the full editor area; the dock hides rather than overlap the toolbar if neither side has usable space.
- Scrollable large image preview cards preserve aspect ratio. Text cards show real Unicode text. New items retain source document and page metadata; older history entries migrate without invented metadata.
- Header count, pin/unpin, close, management controls. Outside tap dismisses an unpinned dock without swallowing the editor touch. Pinned dock stays after paste. Tap pastes; long press starts drag-and-drop. Image/text card overflow supports preview, pin, share and remove.
- History retains existing image, Unicode text, vector ink and serialized object types. Individual pins protect entries from ordinary history eviction.
- Previews load on demand via worker with bounded 512-pixel decoding and a separate 8 MiB preview cache.

## True PDF text

- Bundled PDFBox-Android 2.0.27.0 replaces the Android 15-only extraction dependency. It reads real PDF glyph mappings with positioned TextPosition data and preserves Unicode. It does not use a screenshot as the extracted text.
- PDF text pages are cached (four entries) and parsed on a worker. Actual whitespace positions split text into words, including PDFs that pass literal spaces in one text span. Logical reading order is reconstructed for RTL text with PDFBox normalization and line ordering.
- Text mode highlights selected word bounds in blue and provides two movable word-range handles with Copy Text, Select All and Cancel. Word hits use document coordinates; two-finger navigation is routed through existing viewport input.
- Plain text is passed to Android ClipData.newPlainText as well as the typed internal clipboard. System plain-text paste is available via page options.
- Pasted text is a native TextObject, not an image. A transient selection outline and floating formatting controls expose font size, bold, italic, underline, alignment, RTL and pen color. Edit opens the existing keyboard text editor with geometry, style and caret-based text editing. Alignment is persisted as an optional backward-compatible field.

## Offline OCR

- Bundled Tesseract4Android 4.9.0 plus Arabic and English tessdata_fast LSTM models. No Google services or network recognition dependency.
- When no text is available for a selection, choose Arabic, English or both. Rasterize only the PDF region at bounded resolution for recognition, show a reviewable native text field and then store the reviewed Unicode string as text. An empty or failed recognition reports an error; no image substitute is copied.
- Native libraries include arm64-v8a, armeabi-v7a, x86 and x86_64. Third-party licenses are supplied.

## Usage

Long press Smart Selection directly below Eraser and choose Clipboard History or Text Selection. In Text Selection, tap/hold a word, drag either handle, then Copy Text. Hold the destination page and choose Paste, or open the Side Dock and tap/drag a card. Text objects can be edited using the floating format controls or the existing Text Objects manager.

## Verification boundary

The APK is a real signed native build. Existing regression tests, an independent PDF extraction smoke fixture and host bilingual OCR were run. Actual Android touch interaction, PDF alignment on diverse real documents, clipboard interoperability, device upgrade, performance and JNI execution on Huawei/Samsung hardware still require physical-device acceptance. The source and design are not a static mockup. Complex mixed-direction, multi-column and unusual PDF font encodings can still affect reading order. The text editor uses a native editing panel; the canvas itself is not a full word processor.
