# INKORA 0.9.1-dev — Adaptive design and performance

## Release status

This is a signed incremental development build of the existing native Android application, not a claim that the complete roadmap is implemented or device-certified. Package `com.inkora.app`, versionCode 10, minimum API 26, target API 36. The existing development certificate is retained. All storage remains local; no network or account requirement was added.

## Evidence and root-cause review

Reviewed the existing 0.9.0 source, APK identity, `UPDATE-0.9.0.md`, `DESIGN-SYSTEM-0.9.0.md`, the competitive matrix and supplied reference images. The supplied 1280×800 screen recording is 58.929 seconds long. Frames were inspected at four-second intervals. Approximately 0–28s shows repeated navigation through library sections; 28–36s shows the stretched settings layout; 36–44s shows the create workflow; 44–52s shows the undersized notebook page followed by manual zoom. The separate 1536×960 Study Hub screenshot shows adjacent full-width actions, a disconnected timer and extensive empty space. These are observations, not measured tap-to-render benchmarks.

| Source | Root cause | Change |
| --- | --- | --- |
| MainActivity / Notebook / PageStore | Every library scan decoded all page strokes, and section changes rebuilt the root/sidebar | Metadata-only SQLite summary reader, background catalog scan, cached filter results; persistent navigation shell for primary section changes; 48-card incremental display |
| Autosave / MainActivity | Synchronous `Future.get()` on routine saves and tab switches | Routine coalesced snapshots are queued; document transitions dispatch pending writes then enqueue file loading on the same ordered worker; lifecycle pause submits pending writes |
| Viewport / InkView | Height-fit initial page size on wide window; centered tall page can hide its top | Landscape defaults to width-fit, top inset for tall pages, aspect-ratio preservation, rotated bounding box, previous viewport dimensions and reading-anchor recalculation |
| Projects | `get()` scanned both project lists repeatedly per notebook | Indexed primary-key lookup; bulk project map for library filtering |
| PdfPreviewRenderer / MainActivity | UI constructed an extra PdfRenderer even though worker handled display | PDF preview opens directly on the worker, existing stale-generation cancellation retained; renderer for export created only on export |
| StudyHub / Design | Oversized contiguous actions, artificial panel shading | Responsive review and focus cards, timer controls grouped with timer, compact mathematics shortcut, solid panels and subtle interactive edges |

## Before/after comparison (source and geometry, not a new runtime screenshot)

| Workflow | Observed in 0.9.0 recording | 0.9.1 implementation |
| --- | --- | --- |
| Landscape notebook | Small centered paper, roughly one quarter of width at the shown initial zoom | Default width fit, vertically scrollable content. In a 1280×650 test viewport with 10 unit margins and an 800×1100 page, fitted width is 1260, scale 1.575, top/left 10; no distortion. |
| Editor controls | Tabs, tool row and quick row use separate vertical bands | Single reusable tool dock with side-by-side quick slots when its calculated width fits; single document hides the multi-tab strip. Narrow windows retain secondary row. |
| Settings | Long rows span nearly the complete landscape width | Category navigator on wide windows (Appearance, Writing, Storage), centered bounded content panel; phone scroll layout retained. |
| Study Hub | Buttons occupy almost entire display, timer visually separated | Two-card responsive dashboard with real due count, empty guidance, timer start/stop in same card, separate math shortcut. |
| Notebook creation | Small configuration dialog without live paper display | Adaptive form with live cover/paper preview, actual template gallery, paper appearance and project selection. |
| Materials | Repeated tinted panel gradients | Solid semantic content surfaces, thin borders, subtle depth on interactive controls; no live blur. |

## Adaptive layout and view preferences

- Use actual InkView layout dimensions for page fitting; the page remains in original document coordinates. Fit to Width, Fit to Page, Actual Size, Keep Custom Zoom, Continuous Vertical and Single Page are available in Page View. Width and page fit persist per notebook and orientation. Existing manual zoom remains available; custom mode can retain it. Canvas zoom or position lock prevents automatic repositioning.
- Activity handles orientation/screen-size configuration changes in the active editor instead of tearing down the model. Layout changes trigger re-evaluation. Existing page, pen, stroke data and locks stay in the current model. First-time older notebooks lacking viewport dimensions get orientation-appropriate fit on opening.
- The primary library shell stays resident while switching standard destinations. Project/folder/detail operations can still reconstruct the library. Sidebars are scrollable in short windows. Phone navigation selection is updated in place. Library card rendering is bounded in batches; Show more exposes all remaining items.
- The new notebook form uses two columns on wide windows and one column otherwise. Palette/template changes update the actual PaperTemplates renderer. Existing folder context is passed through, and changing project clears the old folder.

## Data and migration

No database tables or identities were replaced. Existing JSON version 1/2 and per-page SQLite data are still readable. The metadata change is additive (`viewW`, `viewH`), defaulting to zero in old documents; viewing preferences are additive. Summary objects contain placeholder empty *lists only for page count*, never actual persisted page data. They are explicitly marked, cannot be saved, and full content is loaded before opening or modifying a notebook. Legacy JSON documents require a full parse once per catalog refresh, off the UI thread. Existing page transaction and original ink schemas are preserved. Back up before installation; a real migration/backup restoration run on Android remains a release gate.

## Automated verification

ECJ Android compilation, D8, AAPT2, zipalign and APK signature verification succeeded. Fourteen pure-JVM algorithm suites passed: AdaptiveViewport, Viewport, InputPolicy, StrokeMath, PageFlow, EraseMath, SmartShape, PenDynamics, SelectionMath, PageDiff, QuickSettings, SweepMath, ReviewSchedule and MathExpression. The new AdaptiveViewport suite checks width fit, top positioning, aspect ratio/inverse transforms, resize anchor, page preservation, lock invariance, portrait fit, rotated fit. Existing PageDiff covers 500 pages and 10,000 committed stroke references with one dirty page. Existing eraser/shape/quick settings tests are regression checks of the mathematical core, not Android end-to-end tests.

No Android runtime emulator, adb-connected physical device or hardware acceleration environment was available. No actual post-update screenshots, measured startup time, input latency, memory, frame timing, navigation response or save duration can be claimed. The build itself and independent geometry tests are verified. Device-specific Huawei and Samsung compatibility remains to be tested. Signing verification proves APK authenticity and compatibility of the development certificate, not successful installation on any particular device.

## Remaining release gates

- Full Android regression: in-place upgrade, large document opening, repeated navigation, rapid tab switching, rotation during ink/eraser use, PDF page transitions, stylus-only behavior, backup/restore and crash interruption.
- Full lazy page decoding within an opened document and indexed content search are not yet implemented. Metadata includes typed objects; legacy JSON parsing and full active-document decode remain. Library/project actions and backup/import/export still have some synchronous I/O and may block on large inputs. Snapshot list copying remains on the UI thread; full journal/crash recovery beyond transactional storage is not yet implemented. PDF preview remains single-page raster display without tile cache; PDF export retains existing rasterization limitation.
- No continuous horizontal/two-page PDF layout, split editor, drag-and-drop tabs, advanced folder picker, custom page dimensions/orientation, actual PDF library thumbnails, full template catalog search/favorites or complete settings category inventory. Existing supported features are preserved. These are not represented as working controls.
- Accessibility, RTL, font scaling, menu fit, tablet/phone layouts, and before/after visual quality require real Android runtime review in all themes. No production performance certification is claimed.

## Installation and build

Back up the workspace first. Install the new APK over the installed 0.9.0-dev version (do not uninstall or clear data). If Android reports a signing conflict, stop; do not uninstall the prior app. The signing identity is the same INKORA Development certificate used for the prior builds. The signing private key is not included in the source archive.

Open this source in Android Studio with JDK 17+, Android SDK 36 and the configured Android Gradle Plugin; run `gradle :app:assembleDebug` or use a securely configured signing configuration with the original owner-controlled key. A newly generated debug signature will not update the existing development APK. Run the JVM tests by compiling all `core-ink/src/main/java` and `core-ink/src/test/java` files with JDK 17+ and invoking each `com.inkora.ink.*Test` main class.

## Design references

- https://developer.apple.com/design/human-interface-guidelines/layout — adaptive layouts, visual grouping and progressive disclosure.
- https://developer.apple.com/design/human-interface-guidelines/materials — separate functional controls from content; avoid applying decorative glass to content.
- https://developer.apple.com/design/human-interface-guidelines/sidebars — leading-side navigation, compact alternatives when space is limited.

