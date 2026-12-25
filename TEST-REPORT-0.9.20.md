# INKORA 0.9.20 test report

## Build

Built the native Android source from the 0.9.19.2 baseline. The APK uses `com.inkora.app`, versionCode 42 and the same release certificate as 0.9.19.2. Signing and ZIP alignment were verified. Direct installation over an existing device installation still needs a device check.

## Evidence and automated checks

Reviewed the supplied 20.7-second video and the three design references. The video shows the user holding a cross-page line and moving the eraser past the seam. Source inspection identified a seam-triggered hold cancellation and an erase index restricted to the starting page. The library audit identified existing folder moves, grid/list, sorting, search, clipboard, Split View, Trash, a visual template gallery and a page overlay. Those components were extended through their existing entry points.

**57 host test classes passed.** The new cross-page fixture covers Smart Shape recognition in both directions, a shared seam sample on the finalized line, a swept eraser footprint spanning adjacent and intervening pages, and page identity, ink, text, bookmark, paper and template metadata after a reorder and snapshot. Existing tests cover pen pointer ownership, palm-contact rejection rules, pinch centroid, viewport locks, pull-to-add restrictions, undo batch geometry and bidirectional PDF text processing.

| Acceptance check | Host evidence | Physical status |
| --- | --- | --- |
| Draw and hold downward and upward, live preview and one Undo/Redo | Full-stroke recognition, seam split and existing batch-edit tests passed | Pending live stylus, preview, reopen and export |
| Erase across seam and back in each mode, cancel and undo | Swept footprint and existing eraser geometry tests passed | Pending live each mode and cancellation |
| Palm down before and during stylus writing, then pan/pinch | Pointer ownership, lock and pinch tests passed | Pending on MatePad |
| Reorder folders, files and pages, reopen | Page reorder/snapshot fixture passed. Folder and file ordering use saved local preferences. | Pending drag, persistence and full reopen |
| Arabic, English and mixed-direction selection | Existing PDF text-direction tests passed | Pending live hold, drag and contextual actions |
| Light, Dark, AMOLED and custom colors, phone and tablet layouts | Existing responsive layout tests passed | Pending visual checks in portrait and landscape, Arabic and English |

## Scope and remaining checks

- **Physical-device tests run: none.** No Huawei MatePad SE 11 or other Android device was connected. Playback of the supplied video was used for reproduction evidence, not post-fix verification.
- Quick Highlight is available from Document options and Smart Selection. Native PDF/PPTX text and editable notebook text have word geometry. Scan-only content uses the existing OCR review, which can copy recognized text but does not paint per-word highlights when the scan has no native word coordinates.
- Action icons appear with selected text and in the handwriting-recognition review. They are UI controls and are omitted from exports.
- Note lock gates access within INKORA using the Android device credential, suppresses previews and excludes text snippets and sharing when locked. It does not encrypt stored documents, existing exports or backups. The lock setting is accessed through document options, with credential setup under Settings. [Android Keyguard API](https://developer.android.com/reference/android/app/KeyguardManager)
- Page reordering is unavailable when the same notebook is open in both split panes. Close or replace one pane to manage pages. PDF and PowerPoint overlays retain their existing supported actions.
