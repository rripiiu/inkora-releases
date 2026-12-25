# INKORA 0.3.0-dev — Engineering refinement report

## Scope and status

Native Android development update built from the 0.2.0 source, not a certified production release. Original 46-section requirements and ten provided images informed this update. The project originally contained five Java application files, one viewport controller and one JVM test. Existing features were retained, not rewritten into a WebView.

## Changelog and bug fixes

* Hierarchical system Back: editor → originating library/project/folder; folder → parent; project → Projects; settings → originating editor/library. Search clears before root exit. Native dialogs own their dismissal. Legacy Activity Back callback opted in by disabling predictive animation, for API 26–36. Predictive Back animation itself remains unimplemented.
* Notebook schema v2 accepts v1 files, preserving strokes, pages, original paper, PDF reference, title, folder, and viewport. Adds project ID, per-notebook and per-page appearance, PDF appearance, adaptive ink, tool, color and width. Migration is lazy on save, using existing AtomicFile writes. No destructive schema replacement.
* Follow application theme is default for white-paper legacy notebooks; custom legacy paper is retained. Light, dark, AMOLED, original and custom modes, ten pattern choices (some use variations of ruled/grid geometry). Adaptive ink is display-only. PDF six viewing modes use display color transforms, original bytes unchanged. Dark PDF transforms are whole-page, including photographs on screen only. Original/current flattened PDF exports and editable notebook export remain available.
* Strict ink eligibility is applied in drawing and erasing paths, including pointer-down and move events. Transactional gesture snapshots rollback canceled erasures/strokes and interrupted multi-pointer gestures; stylus takes precedence. Unknown and mouse input never creates ink. A passive pen reported as a finger is not supported in strict mode. Finger drawing and combined mode currently have the same drawing eligibility.
* Canvas lock continues to centralize all viewport transforms and page navigation in Viewport. No unlock reset. Per-notebook viewport and tool selection are persisted. Undo history is not persisted and is reset on opening or switching pages.
* SQLite-backed project metadata and folder records, stable project IDs in notebook manifests, nested folder navigation, new folders, project-scoped notebook/PDF creation and import, project search, edit metadata, favorite, color, soft-trash/restore, moving and duplicating notebooks/PDFs. Deleting projects hides their documents until restored; nothing is permanently erased. Existing notebooks remain unassigned and visible. Folder path is a logical path; notebook relationship is not a SQL foreign key because notebook records remain AtomicFile JSON.
* Compact rounded semantic menu containers, redesigned custom pen panel with live stroke preview, color swatches, opacity and size. Existing native tablet sidebar/compact editor and Arabic layout retained. Only selected workflows use these new components; remaining native forms/dialogs still need redesign.
* PDF import retains source display name and enforces a bounded copy. Original imported PDFs and ink remain on device. No internet permission or automatic upload is added. Local archive import/export remains per-notebook; not a full project backup.

## Coverage matrix (original specification versus implementation)

Status: **I** implemented in code, not necessarily device-verified; **P** partial; **N** unavailable. No claim of device certification.

| Original section | 0.2 | 0.3 | Remaining gap |
|---|---|---|---|
| 1 Product identity | P | P | Release certification |
| 2 Research | P | P | Detailed store reviews and hands-on comparison |
| 3 Devices | P | P | Samsung/Huawei physical verification |
| 4 Architecture | P | P | Room/Compose modular architecture; async IO |
| 5 Design system | P | P | Entire screen/menu audit, bundled fonts |
| 6 Appearance | P | P | Device visual verification, richer PDF rendering |
| 7 Responsive layouts | P | P | Split-screen/full layout testing |
| 8 Onboarding/auth | N | N | Real backend required |
| 9 Cloud sync | N | N | Explicit linked-device consent and conflict resolution |
| 10 Screens | P | P | Actual study/account/accessibility screens |
| 11 Library | P | P | Projects added; pin/archive/drag selection/sort gaps |
| 12 Ink engine | P | P | Latency profiling, prediction, advanced pressure/tilt |
| 13 Palm rejection | P | P | Physical hardware verification |
| 14 Diagnostics | P | P | Report capabilities vs observed values more comprehensively |
| 15 Brushes | P | P | Full brush set |
| 16 Eraser | P | P | Partial segment eraser |
| 17 Selection | N | N | Lasso/transforms |
| 18 Geometry | N | N | Shape recognition and rulers |
| 19 Notebook editor | P | P | Advanced tools, pages and toolbar configuration |
| 20 Rich text | N | N | Text objects |
| 21 Media | N | N | Image objects and attachments |
| 22 Scanner | N | N | Camera scan/OCR |
| 23 PDF engine | P | P | Search, vector fidelity, links and image-aware dark mode |
| 24 Pages/templates | P | P | Full template set and organizer |
| 25 Recognition | N | N | Offline handwriting recognition engine |
| 26 Math | N | N | Math recognition and tools |
| 27 Audio | N | N | Recording and timeline |
| 28 AI | N | N | Real service and configuration |
| 29 Study center | N | N | Flashcards/quizzes/calendar |
| 30 Search | P | P | Full text/ink search |
| 31 Import/export | P | P | Richer formats and vector PDF export |
| 32 Backup/autosave | P | P | Workspace backup/restore, recovery tests |
| 33 Privacy/security | P | P | Formal security review, encrypted backup |
| 34 Localization/accessibility | P | P | All strings, fonts, assistive testing |
| 35–41 Remaining production requirements | P | P | Architecture, performance, monetization, release polish and verification remain incomplete |
| 42 Acceptance criteria | P | P | End-to-end physical-device suite |
| 43–45 Execution/deliverables | P | P | Release key and certification |
| 46 Canvas lock | P | P | Device integration tests |

## Visual reference review

The ten supplied images depict a notebook shelf with colored covers and compact sidebar; a dark handwritten illustrative page with bottom tool dock; dual-pane academic PDF workflow; dark study dashboard; connected-device architecture; locked editor demonstration; semantic light/dark palettes; dark notebook grid; and two contextual floating menu references. Implementation follows the palette, compact sidebar, content-first dock, rounded menu surfaces and small pen panel. The dual-pane PDF, study dashboard, and linked device flow remain gaps. Actual visual QA screenshots cannot be captured without a running Android environment; no mockups are presented as real screenshots.

## Competitive research summary (30 Nov 2026)

Public product documentation and store listings, not hands-on testing, establish useful patterns. Country/device eligibility and feature parity are not guaranteed. Regional AppGallery and Galaxy Store availability was not exhaustively confirmed.

| Product and verified evidence | Relevant pattern / direction |
|---|---|
| [Goodnotes](https://support.goodnotes.com/hc/en-us/articles/12047509972367-System-Requirements-for-Goodnotes-on-Android-Windows-Chromebook-and-Web), Android/Windows/Chromebook/web; [PDF export](https://support.goodnotes.com/hc/en-us/articles/8537070839183-Choose-Between-Editable-and-Flattened-PDF-Export) | Separate editable vs flattened export; platform parity not assumed |
| [Notability](https://notability.com/android-2026), official Android beta waitlist | Do not claim general Android availability from iPad feature set |
| [Samsung Notes](https://www.samsung.com/us/support/answer/ANS10004548/) | Copy PDF before annotating; local original preservation |
| [Apple Freeform](https://support.apple.com/en-gb/guide/ipad/ipad7ae086e1/27/ipados/27) | Search multiple content types; useful future global search target |
| [Huawei tablet handwriting](https://consumer.huawei.com/en/support/content/en-us15879065/), [Notepad](https://consumer.huawei.com/en/support/content/en-us15994475/) | Reading annotations and handwriting; model-dependent support |
| [Huawei GoPaint](https://consumer.huawei.com/en/support/content/en-us16001780/) | Advanced drawing restricted to supported HarmonyOS 4+ tablets; not assumed available on HarmonyOS 2 |
| [Noteshelf](https://www.noteshelf.net/beta-program/faq.html) | iOS/Android, notebook-centric organization |
| [MyScript Notes](https://help.myscript.com/notes/versions/android/) | Android PDF performance and search, formerly Nebo |
| [Flexcil](https://support.flexcil.com/hc/en-us/articles/6696626355609-Beginner-s-Guide) | Combined PDF and notes workflow |
| [OneNote](https://support.microsoft.com/en-us/onenote/take-handwritten-notes-in-onenote-for-android) | Android handwriting alongside typed notes |
| [Noteful](https://apps.apple.com/us/app/noteful-notes-pdf-markup/id1587904334?platform=ipad) | iPad vector ink and compact pen switching |
| [CollaNote](https://apps.apple.com/mu/app/collanote-pencil-notes-pdf/id1540956268) | Apple Pencil menu and smooth handwriting |
| [Concepts](https://concepts.app/en/manual) | iOS/Android/Windows/ChromeOS, adjustable strokes and canvas |
| [Squid](https://help.squidnotes.com/article/713-how-do-i-import-a-pdf-thats-on-my-device-or-sd-card) | Android native document picker |
| [Penly](https://play.google.com/store/apps/details?id=com.penly.penly) | Play Store planner/notebook product; paid listing in US |
| [Xodo](https://feedback.xodo.com/support/solutions/articles/35000315527-march-2026-product-release) | Android/iOS PDF tools |
| [PDF Expert](https://pdfexpert.com/ios/features/pdf-annotate-ios) | iPhone/iPad annotation workflows |

Engineering research: [Android stylus palm rejection](https://developer.android.com/develop/adaptive-apps/cookbook/stylus-palm-rejection), [advanced stylus features](https://developer.android.com/develop/ui/views/touch-and-input/stylus-input/advanced-stylus-features), [Apple menus](https://developer.apple.com/design/human-interface-guidelines/menus), [Apple dark mode](https://developer.apple.com/design/human-interface-guidelines/dark-mode). The Android documentation explicitly warns that older OS versions cannot report every canceled secondary pointer; no universal palm-rejection promise is possible. The comparative review is preliminary; Apple Notes and market-specific subscriptions, store screenshots and user complaints need further examination.

## Functional verification and device compatibility

Build: ECJ Java 8 bytecode using Android SDK 36 bootclasspath and lambda stubs, D8 minimum API 26, AAPT2 packaging, zipalign, APK signature verification v2/v3. Package `com.inkora.app`; versionCode 3, minSdk 26, targetSdk 36. Development signing certificate matches 0.2.0. User should install over the previous APK, not uninstall it. Back up important notebooks first. Production owner-controlled release key not supplied.

JVM tests: Viewport full lock, 150% zoom, position, rotation, restore, coordinate transforms, unlock, partial locks, invalid input; input eligibility across stylus, eraser, finger, mouse, unknown. Android gesture dispatch, persistence, migration, PDF display, project lifecycle and UI are not executed by those JVM tests. No emulator/ADB or connected physical device available. No physical-device pass or measured FPS, latency, RAM, startup or visual parity is claimed.

Manual acceptance checklist on Galaxy S24 FE and Huawei AGS6-W09 (Android APK-compatible): install update without uninstalling; confirm old notes; create Mathematics project, five notebooks, nested folder and PDF; restart; verify project; move copy and restore; open notebook and Back twice; switch dark and AMOLED; check page override and original ink; simulate strict pen and finger erasure; test 150% lock/unlock; export original/current PDF; import archive; repeat Arabic, English, portrait, landscape and split-screen. Verify passive pen classification separately. Test offline and inspect local files before and after restart.

## Performance and remaining risks

Viewport updates avoid rebuilding ink storage; PDF previews are bounded to 1600 pixels on the long edge. New custom menu avoids expensive real-time blur. Existing synchronous JSON parsing/writing, page rerendering and export remain CPU/IO risks for very large notebooks; no profiling was possible. Full adaptive performance controls, all UI redesign, actual cloud, advanced object editing, backup, AI and study tools remain open. This is a functional development build, not the requested final production-complete product.

## Build/install

Use Android Studio with Android SDK 36, compatible Gradle and AGP as specified in the project. Run `gradle :app:assembleDebug` for a locally signed debug build; it cannot update development-signed installs unless signed with the same original keystore. The delivered APK was built directly via SDK command-line tools. Do not distribute the development signing key. Use owner-managed release signing for store publication. A fresh signing identity requires uninstall/reinstall and can destroy local data; do not replace it silently.
