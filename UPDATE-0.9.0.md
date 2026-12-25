# INKORA 0.9.0-dev — Experience, visual libraries and study update

## Scope and review

Starting point 0.8.0-dev APK/source and design reports. Reviewed previous screenshot evidence and the existing source, including local page-store, ink/rendering, menu, library and editor flows. Competitive qualitative research is in `COMPETITIVE-MATRIX-0.9.0.md`; design tokens, material and icon inventory in `DESIGN-SYSTEM-0.9.0.md`. This is a substantive development build, not the fully implemented 50-section production specification.

## Changelog

- Primary phone navigation with Home, Library, Projects, Study and Settings; tablet sidebar separates workspace and collection actions, including Search. Home has last-opened notebook continuation and real quick create/import actions. Pin/unpin notebook from contextual menu; pin order persists locally and takes priority in document lists. Existing project, nested folder, favorites, trash and PDF paths retained.
- Search now matches notebook titles, folder/project names and typed text case-insensitively; opening a typed-content result navigates to the first matching page. A 250ms debounce reduces repeat scanning. Still synchronous document scans, not a background index or handwritten/PDF OCR search. Search result highlighting and separate project index are open.
- Persistent document tabs for notebooks and PDFs, open another document, switch, close, long-press move one tab earlier; title cache and maximum 12 tabs. Active document saved before switching, and only active editor/PDF renderer retained. No actual split view, cross-document drag, or tab restoration of unsaved ink; persisted viewport from previous save is restored.
- Shared lightweight material with subtle edge highlight and ripple, spacing token constants, standard control surfaces. Contextual menu rows include leading miniature or action glyph for common cases. Visual Pen Library with original tool icons and state/ink dot, instead of text-only picker. New gallery uses actual shared paper rendering, not misleading static previews; 22 template choices total, including lecture/Arabic practice/daily/weekly/monthly/habit/study/exam/finance/network/chemistry/meeting variants. Existing geometry for IDs 0–9 preserved. Page dimensions and orientation customization remain open; new template headings are a mixture of English and Arabic.
- Permanent felt-tip, neon (bright core + wider translucent halo), dashed and dotted pens, plus transient laser pointer (no committed stroke on release or shape conversion). Existing 12 ink profiles unchanged. New pen IDs 13–17 appended, named preset parser accepts them. Total 17 writing/pointer tools + eraser. Dashed/dotted use actual path effects/spacing; no fake pressure support. The base vector renderer still approximates physical ink, not true optical simulation. Geometry effects require actual Android visual tests.
- Existing quick colors and widths preserved, eraser color controls disabled visually so tapping color cannot unexpectedly change eraser into a writing tool; width presets remain active. Existing precision mask eraser, shape recognition, highlighter, lasso, typed text and PDF preview retained.
- Study Hub offline manual flashcards, study set label, question/answer edit/delete, optional source notebook/page index, reveal-answer review, correct/retry rating, local due dates using deterministic interval scheduling, 25-minute focus timer based on persistent timestamp. Source link may become stale if a page is moved; no stable page-ID link yet. No notification permission or fake AI service. Not full quiz/tasks/calendar/analytics system.
- Math Studio reachable from Study Hub or More tools: explicit scientific expression parser with parentheses, precedence, exponentiation, trig (degree/radian), square root, logarithm/exponential/absolute and constants. Copy result to clipboard. Invalid or non-finite calculations reported as invalid. No handwritten equation recognition, matrices, graphing or statistical-table features.

## Feature implementation matrix

| Requirement area | 0.9 status | Outstanding |
|---|---|---|
| 1–11 HIG, research, architecture and design | Partial: original shared components, new navigation, materials, icons and galleries | Complete structural redesign for every screen, strict token normalization, all menu glyphs, runtime accessibility/motion audit, true blur |
| 12–17 pen library/toolbar/quick controls/color/sliders | 17 instruments including ephemeral pointer; preserved quick controls; visual gallery | Exact physical nib model, toolbar reorder/layout/preset pinning, eyedropper and palette file I/O |
| 18–23 ink/stylus/eraser/shapes/highlighter/lasso | Existing functional core preserved, new stroke types | Validated recognition, advanced calibration, all canonical shapes/control points, PDF text highlighting, layers/groups |
| 24–28 whiteboard/diagrams/objects/text/images | Existing page editor and typed text only | Infinite canvas, spatial indexing, connectors, unified objects, editable tables, images, stickers and layers |
| 29–32 pages/templates/zoom writing/lock | Real 22-template gallery, existing page operations, lock and swipe add | Horizontal/two-page, bookmarks, stable page IDs, dimension/orientation options, zoom-writing window, structural undo, independent per-axis lock |
| 33 PDF Studio | Existing async page preview, annotation and export | Continuous/tiled PDF, text/search/OCR, outlines, merge/split/insert/rotate, vector annotation export |
| 34–35 smart library/tabs | Home, pin, typed search, persisted tabs | Tags/smart folders/semester, split-screen, drag-drop, cross-notebook clipboard |
| 36 recognition | Not implemented | Verified Arabic/English/math handwriting recognition and OCR |
| 37 mathematics | Basic scientific calculator | Equations/graphs/reference tables/LaTeX |
| 38 audio | Not added | Actual recording, timestamps and playback |
| 39 study hub | Manual flashcards, set labels, due schedule, focus timer | MCQ/quiz, scheduling/calendar/tasks, exam countdown, stats, weak-topic analytics |
| 40–41 AI/search | No AI, typed search | Configured consent-based services, background index/OCR/PDF text |
| 42–45 local/sync/security/monetization | Existing local SQLite, backup, editable archive; new prefs included | Version history, encrypted/biometric lock, optional secure sync backend; no paywall added |
| 46–49 performance/accessibility/quality | Build and thirteen pure JVM test suites; lightweight material, active-only editor | Physical-device visual, data migration, performance and accessibility regression gates |

## Screen and component source audit

Home/library/filters/projects/folders/search/pinned/trash use previous semantic layout plus new navigation and contextual icons. Note creation and paper settings open actual template gallery. Editor/PDF use tabs, existing quick toolbars and visual Pen Library. Pen/color/eraser/shape settings retain 0.8 shared controls; no stock app-owned AlertDialog use introduced. Page organizer uses existing real notebook thumbnails. Study Hub and Math Studio use the same controls. Appearance/storage/import/backup remain shared panels. System file picker remains Android-owned. No separate Whiteboard, OCR, audio, account, cloud or AI screens were created because their engines are not implemented. This is a source/component review, not an executed screen-by-screen visual audit.

## Migration, testing and installation

- Package `com.inkora.app`, versionCode 9, versionName 0.9.0-dev, min API 26, target 36. Same development signing identity as 0.8. Existing notebook v1/v2 reader and per-page SQLite storage preserved, no destructive migration. New template and brush indices appended; new preferences additive (including tabs, pins and study cards). Workspace backup already includes preferences. Old builds may not understand new pen/template indices; do not downgrade after editing. Export important documents/workspace first, then install over the previous APK without uninstalling.
- 13 JVM suites: viewport lock/coordinate behavior, input policy, smoothing, page flow, partial eraser geometry, shape recognition, existing 12 pen profiles, selection intersections, 500-page dirty planner, pinned settings, swept erase, review intervals and calculator grammar. These are pure algorithm tests, not Android device execution. Command-line ECJ/D8/AAPT2/zipalign/apksigner build and signature verification. No emulator or physical device available, no actual migration/backup round-trip, app screenshot or performance measurement claimed. New render paths and UI need actual testing.
- Suggested manual verification on Huawei AGS6-W09 and Samsung: upgrade and compare old documents, pin/unpin, typed search result opens correct page, launch/dismiss nav, open multiple PDF/notebook tabs and switch after edits, add template and ensure actual paper matches preview, check new pen styles/laser non-persistence, create/review card and restart, calculator with known inputs, test Arabic and English, theme/rotation/large text and Android back. Backup and restore on another test device, measure memory and writing latency. No physical platform support claims beyond APK API range.

## Known risks and next release gates

Priority P0 remains runtime regression and user-visible layout quality, especially 4GB Huawei hardware. Page store still loads full documents on library scan and synchronous save barriers can block; large notebooks need dedicated lazy loading and background indexing. Tabs cache only text/IDs, no true simultaneous renderer. All remaining advanced P1–P5 services are documented above rather than represented by fake buttons. No production certification or benchmark claims.
