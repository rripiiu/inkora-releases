# INKORA 0.9.8.1 — Compact Interface & UX Fixes

## Changes

- Shared button, icon and input surfaces now use 3dp visual insets, providing a 6dp gap between adjacent surfaces without shrinking general-purpose hit regions. Dialog actions retain 8dp gaps; menu rows use 6dp vertical gaps rather than separator lines.
- Undo and Redo use independent inset backgrounds. Disabled transparent controls no longer generate filled gray blocks.
- Document header and scrolling tab strip: 44dp high, 42dp tab content, 6dp tab corners, 26dp document icon region, 36dp close region, single-line ellipsized titles. Tabs, new tab, overflow, close and reorder interactions remain available. Compact phone layouts retain separate header/tab rows.
- Floating toolbar: 36dp rows instead of 48dp (25% reduction in row height); 48dp width and compact icons, with 44dp rows at enlarged font scales. All existing controls and three pinned colors remain in the hierarchy. Colors remain visible but disabled for erasing.
- Toolbar height is explicitly bounded by measured document workspace, not the entire application surface. Position uses planned final dimensions rather than stale measured dimensions, and updates on host, surface and panel layout changes.
- Explicitly sized scroll viewport reserves space for the non-scrolling collapse footer. On unusually short workspaces, drag grip and More join the scrollable controls while collapse stays fixed. Existing active-tool collapsed button and drag behavior are retained.
- Open Split View action added prominently to the existing creation speed dial. Select the first document using the visual picker, select a different second document, review their two covers/thumbnails, then confirm Open Split View. Uses the existing document loading and split workspace architecture with independent pane state.
- Split picker: 8dp section spacing, transparent list dividers, separated document cards, 54×72dp thumbnails, single-line ellipsized titles and paths, search, category filters, recently opened documents, and actual folder destination filtering. Duplicate cards removed in All documents view; category views remain available.

## Verification

- Native Android application package: com.inkora.app; min SDK 26; target SDK 36; version code 24; version name 0.9.8.1.
- All 34 JVM test programs passed (28 core and 6 app tests). New CompactToolbarMetricsTest checks 9,192 height/density/font-scale combinations, fixed footer allocation and 25% compact row reduction.
- Protected core ink source, InkView, ProfessionalInk, GraphiteBrush, StylusJitter, EraseIndex, InkLayerCache, PdfPageStrip and PdfPageWindow compared byte-for-byte against the 0.9.8 source archive; unchanged.
- No document data format or migration changes. Existing package and signing certificate retained.
- APK verified using Android signing and alignment tools; matching prior certificate SHA-256: bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de.

## Device acceptance still required

The supplied 14.7-second recording and two screenshots were inspected. This build environment does not provide an Android emulator or a connected Huawei device. The compiled APK, pure layout tests and source comparison do not establish actual device visual correctness, installation over real user data, full UI accessibility conformance, or measured performance improvement.

Recommended manual checks: install over 0.9.8 without uninstalling (backup first); open a long tab strip and check Undo/Redo separation; drag expanded toolbar to every edge, rotate, collapse/expand and scroll all tools; test both split orientations; select two documents from the speed dial, compare previews, confirm each notebook/PDF combination, swap and replace panes; inspect picker spacing in English/Arabic and in each theme. Verify extended handwriting and PDF scrolling on Huawei MatePad SE 11.
