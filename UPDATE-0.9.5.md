# INKORA 0.9.5-dev — Library & navigation refinement

Base: 0.9.4-dev. Package com.inkora.app, version code 14, Android API 26–36. Existing signing certificate retained.

## Navigation
- Home and Folders are distinct destinations. Standalone Recents and separate PDF/Files navigation filters were removed. Home search replaces the redundant search destination. Tablet sidebar and compact bottom navigation no longer duplicate Folders or settings.
- Compact navigation: Home, Folders, Study, Settings; Favorites and Trash remain accessible via collection controls. Wide layout: sidebar with the same workspace destinations and collections; hiding the sidebar exposes compact navigation.
- Section switching reuses the existing library shell and clears duplicate destination history. Back first exits multi-selection, then ascends folder hierarchy, then returns Home.
- Previously persisted Recents/PDF/Search/Pinned destinations resolve to Home; legacy Project destinations resolve to Folders.

## Home
- Dedicated Pinned documents, Continue writing, Recently opened, and Recently created shelves. Both notebooks and PDFs are represented.
- Opened order uses the existing recorded last-opened timestamps, not modification time. Newest-created order uses stored creation time.
- The existing search field searches notebook names, folders and typed content. Layout toggle changes list/grid without rebuilding the whole screen. Home sort options: default per section, name, created, opened, modified.
- Shelf expansion remains within Home. No standalone Recents destination is created.

## Folder browser
- Existing root and nested paths are retained. Legacy project namespaces appear as folders; their existing details and trash/restore options remain available.
- Folder creation, renaming, nested folder movement, custom colors and six selectable original icons, grid/list, scoped search, name/item-count sorting and immediate item counts.
- Multi-selection of folders and documents, then Move selected. Native internal drag-and-drop is initiated by long-pressing a folder icon or a document's grip; drop targets include visible folder cards and the parent breadcrumb. For nonvisible destinations use the move picker.
- Folder move validates segment boundaries and prevents self/descendant moves and destination collisions. It saves affected notebook manifests on the background ordered autosave worker before removing old folder paths. On a caught write failure, attempts to roll back previously written documents and retains the source paths.
- Folder customization preferences move with descendants. Moving a legacy root namespace transfers its contents into a normal folder; the old project record is retained and hidden via a preference after successful transfer. No original image or PDF assets are deleted.
- Workspace backup now includes empty root folders, and restore adds folder paths even when a legacy project already exists.

## Visual direction
Existing INKORA solid surfaces, native vector icons, 48dp targets, responsive grid columns and 8dp inter-card spacing. Arabic and English labels provided; existing RTL layout inherited. Apple's HIG tab-bar and sidebar principles informed the reduced number of primary destinations and adaptive navigation. References: https://developer.apple.com/design/human-interface-guidelines/tab-bars and https://developer.apple.com/design/human-interface-guidelines/sidebars .

## Verification
- Java compilation, resource link, DEX creation, zip alignment and signed APK verification: PASS.
- 26 JVM test programs passed, including new FolderPathsTest (segment boundaries, nested relocation, root namespace mapping, ancestor reconstruction, name validation) and existing navigation/history, ink, eraser, shape, viewport and image tests.
- Package: com.inkora.app. Version 0.9.5-dev, versionCode 14. Signing certificate SHA-256: bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de.
- No Android device/emulator available in the build environment. Runtime drag-and-drop, visual layouts, folder migration on real data, multi-selection, rotation, backup/restore and extended navigation performance have not yet been device-tested.

## Limitations
- Multi-folder moves use ordered per-folder updates, not one cross-document database transaction. A process interruption or failure mid-batch can leave a partially completed move; source paths are not removed before each folder's affected manifests are saved. Keep a workspace backup before bulk reorganization.
- Native drag-and-drop targets visible folder cards; the move picker handles distant folders. Actual touch/stylus ergonomics remain to be verified on Huawei MatePad SE 11.
- Folder counts are immediate children (documents plus subfolders), not recursive totals. Existing search does not claim handwriting or PDF OCR.

## Upgrade
Backup the workspace, then install the signed APK over 0.9.4-dev without uninstalling. The package and signing identity match. Existing notebooks, PDFs, image assets, annotations and settings use the same storage schema.
