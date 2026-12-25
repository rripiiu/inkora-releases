# INKORA 0.9.20.1 test report

Built from the supplied 0.9.20 project. Android build and APK alignment checks passed. The APK declares `com.inkora.app`, versionCode 43, and versionName 0.9.20.1. APK signatures v2 and v3 verified. The release certificate is identical to the supplied 0.9.20 APK. An in-place installation on a device remains to be verified.

**58 host test classes passed. No Android device or emulator was available.**

| Check | Evidence | Device verification |
| --- | --- | --- |
| Folders workspace and global navigation | Source inspection confirmed the Folders branch owns breadcrumbs, subfolders, files, and Search, Sort, Grid/List, and Edit. The sidebar and drawer list app destinations only. | Pending live navigation and Edit scroll retention |
| Reorder and cancel | Host fixture covered before/after insertion, preservation of filtered-out IDs, invalid source/target combinations, and no-op drops. The workspace saves order by folder only after a valid reorder. | Pending finger and stylus dragging, edge scrolling, cancel, and restart persistence |
| Move into a folder | Host fixture distinguished center drops from insertion and rejected self/descendant targets. Moves use the existing folder relocation path and document ID. Saved ordering follows relocated subfolders. | Pending actual document move followed by reopen and content comparison |
| Themes and RTL | Source inspection confirmed existing theme colors, 24 dp glyph frames, 48 dp controls, relative spacing, and mirrored grid insertion. | Pending visual and touch verification in Light, Dark, AMOLED, and custom accents, for both List and Grid, in Arabic and English |
| 0.9.20 editor | Cross-page editing, continuous stroke, and other existing host regression tests passed. The source archive comparison showed no changes in editor or pen engine classes. | Pending in-place install and live editing smoke test |

## Physical acceptance checks

On the **Huawei MatePad SE 11** and **Samsung Galaxy S24 FE**, install over the existing signed 0.9.20. In **Folders → Edit**, drag a PDF such as **Chapter 4.pdf** between two items, restart, and confirm the order. Drag **Revision Notes** into **Assignments** and confirm the item appears exactly once and opens with its original content. Repeat in Grid and List with finger and stylus, cancel a drag, attempt a self drop, and check layout and contrast in Arabic RTL and the four theme configurations.

## APK identity

- APK SHA-256 `f980ed501da1eaf21a5261fc8f8951f1e19d306598c36d58342435f8ed326406`
- Release certificate SHA-256 `5a3addc053cb5a82e113aa7f2b6af06580399c469df778f39f6be30ec630f142`
