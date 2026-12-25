# INKORA 0.9.21 test report

## Scope and verification

Built from the supplied 0.9.20.2 source. Reviewed the two recordings for linked columns, the in-place preview, and interactions, and followed the final Folders and sparse Study images for the main surfaces.

| Workflow | Host evidence | Physical verification |
| --- | --- | --- |
| Home Continue and recent files | Source inspection confirmed Continue opens the saved viewport without requesting a new page. Home shows the last document and up to three previously opened files. | Pending tap, reopen, and saved-position check |
| Folders selection and preview | Source inspection confirmed independent lists, selection restored by stable IDs and a stepped narrow layout. Preview generation runs off the UI thread and reads only the selected notebook page's vector row from the SQLite store. | Pending live selection, preview, and editor opening |
| Reorder and move | New test exercised an existing notebook's implicit General section, moving a page to another section, reordering pages and sections, refusing invalid targets, and preserving a one-copy page identity, saved viewport, ink, text, image reference, template and bookmark through a notebook snapshot. Existing drag-classification fixture passed. | Pending finger/stylus drag, edge scroll, SQLite write/restart, and preview retest |
| Study | Source inspection confirmed two landing actions. Timer settings, decks, due-card review, card editing, Study Tape and Math Studio are available after choosing a workflow. | Pending tapping through actions and timer/review check |
| Editor, PDF/PPTX, input | Editor chrome was added as overlays. Existing navigation, continuous editing, PDF strip and PPTX host tests passed. Ink and document rendering engine sources are unchanged from 0.9.20.2. | Pending live clipboard, toolbar expand/collapse, zoom retention, finger/pen/palm and Split View checks |
| Themes, sizing, and RTL | Source inspection confirmed reuse of theme colors, native RTL layout, tablet columns, narrow steps, and the three-tab pill. Paper rendering uses the document settings. | Pending visual checks in Light, Dark, AMOLED, custom accents, Arabic and English, phone/tablet, portrait/landscape |

The optional sections data stores ordered section IDs and membership keyed by existing page IDs. The existing notebook format version is unchanged. Existing flashcards with index-only source links are assigned a stable page ID when rearranging the source notebook in Folders. Original PDF and PPTX page/slide ordering is protected. Page moves between sections apply within the selected notebook.

## Physical devices

- **Huawei MatePad SE 11 (4 GB RAM)** — zero post-build runs. Verify upgrades over 0.9.20.2 with populated notebooks and imported documents, direct drag and persistence, preview responsiveness and the editor flows above.
- **Samsung Galaxy S24 FE** — zero post-build runs. Verify portrait steps, landing screens, controls and accessibility, as well as upgrade retention and drag.
- **Emulator** — unavailable. The host suite exercises the data model and editor geometry. Android touch, UI rendering and database restart persistence remain unverified.

## Build and signing

- 60 host test classes passed.
- Android build, APK ZIP alignment, and APK v2/v3 signatures passed.
- Package `com.inkora.app`, versionName `0.9.21`, versionCode 45. The release certificate matches 0.9.20.2.
- APK SHA-256 `a10278d9de28a97beaf363d358d9a9baaa7abbcd733465e0af3568147c71c938`.
