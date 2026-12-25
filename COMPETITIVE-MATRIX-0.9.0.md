# INKORA 0.9 — competitive feature matrix

Reviewed 30 November 2026. Public product/help pages and individual community posts are qualitative evidence, not a representative market survey. Features may differ by OS and hardware. Earlier reports contain the broader product comparison; this release rechecks the most actionable gaps against the actual 0.8 source.

| Evidence / competitor | Observed need or pattern | INKORA 0.8 | INKORA 0.9 / gap |
|---|---|---|---|
| [Goodnotes Android FAQ](https://support.goodnotes.com/hc/en-us/articles/7922907940367-Frequently-requested-features-for-Android-Windows-and-Web) | Tabs, offline, search, page ordering, links now available; Android flashcards still listed as requested | Offline, page ordering, title search | Tabs, typed search, manual flashcards added; links still gap |
| [Goodnotes feedback](https://feedback.goodnotes.com/forums/950440-improve-goodnotes-for-android-windows-web?status_id=889086) | Multi-tab request received thousands of votes and is marked completed; offline and PDF links also requested | Single active notebook, local storage | Persistent document-tab IDs, offline; PDF links not implemented |
| [Notability user thread](https://www.reddit.com/r/notabilityapp/comments/1xlzy76/feature_requests_suggestions_and_improvements/) | User values pen stabilization, automatic handwriting refinement and lecture audio; reports some calculation-conversion errors | Geometric stabilization only | Maintains original raw ink, validated basic calculator; OCR/AI/audio remain absent |
| [Samsung Notes handwriting](https://www.samsung.com/us/support/answer/ANS10003634/) and [tab request](https://www.reddit.com/r/samsungnotes/comments/1up5th8/when_are_we_getting_tabs_in_samsung_notes/) | Editable handwriting; individual community request for convenient tabs | Stroke editing, no tabs | Tabs and prior manipulation retained; handwriting-to-text absent |
| [Apple Notes](https://support.apple.com/en-am/guide/ipad/-ipada87a6078/ipados) | Supported stylus and finger drawing, handwriting workflows | Strict input mode and smoothing | Prior verified core math retained; no claim of Apple-equivalent recognition |
| [Huawei Notes](https://consumer.huawei.com/en/support/content/en-us16007783/) and [Huawei community](https://www.reddit.com/r/Huawei/comments/1vh96gy/matepad_12_x_syncing_handwritten_notes_to_a/) | Integrated handwriting and management; individual user wants desktop access | Local native notes, backup | New home/library organization and tabs; optional sync still not configured |
| [MyScript Notes](https://help.myscript.com/notes/overview/getting-started/) / [Math FAQ](https://help.myscript.com/math/faq/) | Recognition, editing, math/LaTeX workflows | No model | Basic explicit mathematical expression calculation; no equation recognition or LaTeX conversion |
| [Nebo community](https://www.reddit.com/r/NeboApp/comments/1h87vsg) | Exportable handwriting and hiding UI during screen sharing | Editable archive, hide toolbar | Retained, recognition remains absent |
| [Noteful listing](https://apps.apple.com/om/app/noteful-notes-pdf-markup/id1587904334) | Note/PDF markup product benchmark | Basic PDF annotation | Existing annotation retained; deeper feature parity not established |
| [Noteshelf features](https://www.noteshelf.net/features/) | PDF markup, sticky notes, audio, typing and recognition | PDF annotation, typed boxes | More templates and tabs; audio/recognition/sticky notes open |
| [Notein Help](https://help.notein.ai/category/getting-started/standard-note-vs-infinite-canvas?lang=en) | Standard page notebook and continuous infinite canvas | Vertical notebook pages | Real template gallery; infinite canvas still open |
| [Flexcil export](https://www.flexcil.com/support/exporting-documents-and-notes/) | PDF and notes export | PDF and editable archive | Retained, advanced PDF tools open |
| [Freenotes App Store](https://apps.apple.com/om/app/freenotes-ai-notes-docs-pdf/id6464237904) | Notes, PDF, planning | Basic templates and notes | Expanded template gallery; no AI claim |
| [StarNote Android listing](https://play.google.com/store/apps/details?id=com.onyx.galaxy.global.note) | Student notes, PDFs, review and optional AI | Notes/PDF only | Local study hub/card review and focus timer; optional AI not configured |

## Actionable priorities

1. Fast and coherent core editor, visual navigation, durable local storage and low memory: addressed only partially; actual device verification remains a release gate.
2. Fast access to pinned colors and widths, distinct instruments, templates and tabs: implemented in code, physical-device verification pending.
3. Manual study workflow without cloud or AI dependence: flashcards, source note links, review schedule, focus timer and calculator implemented. Quizzes, exams, audio, task calendar and learning analytics remain.
4. Validated recognition, accessible PDF text, true infinite canvas, cross-device synchronization: substantial architectural gaps. No unconfigured services or unsupported hardware capability exposed.
