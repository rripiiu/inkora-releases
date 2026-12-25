# INKORA 0.9.18 — Test report

Baseline INKORA 0.9.17.1; date 2026-12-06. Actual host and build checks are distinguished from physical acceptance.

## Executed checks

| Test | Result |
|---|---|
| Recovered source archive SHA-256 | Matches original 0.9.17.1 delivery |
| Java compile against Android SDK 36 | Pass |
| D8 dex, AAPT2 resources and native dependency packaging | Pass |
| APK alignment; ZIP integrity; manifest | Pass: com.inkora.app, 0.9.18, versionCode 38, minimum 26, target 36 |
| Existing regression tests | 51/51 passed |
| ImmersiveEditorTest | Passed: tap/hold/drag/cancel exclusive; multiple screen positions; bounds/nonoverlap where space permits; movement lock, explicit page navigation, adjacent-page rebase, independent viewports, palm heuristic |
| All JVM test classes | 52/52 passed |
| Actual PDFBox-Android production extraction code with host compatibility shims | Pass: English, Arabic, Unicode check mark, word-range selection and rotated page |
| Host Tesseract bilingual OCR using the packed models | Pass: English sentence and Arabic مرحبا بالعالم |
| Previous signing certificate continuity | Blocked: original private signing key not available after workspace pruning. No replacement key created. |
| Native install / actual on-device UI | Not run; no Android device/emulator connected |

## Physical acceptance checklist — pending

Run with the original signing key on Huawei MatePad SE 11 and Galaxy S24 FE. Back up before upgrading; use an in-place install only after certificate fingerprint verification.

| Scenario | Expected |
|---|---|
| Open notebook and PDF in portrait/landscape | Canvas reaches workspace boundaries; no reserved filename/footer region |
| Expand/collapse controls at many zoom levels | Underlying layout, zoom and scroll remain unchanged; no stroke dropped |
| Smart Lock tap / hold-and-release / drag / cancellation | Exactly one action; open/closed icon and neutral/accent state |
| Movement locked | Pan, scroll and pinch blocked; ink, lasso and explicit page navigation work |
| Drag nav to every corner, restart, rotate | Position restored and safely clamped; no unnecessary overlap |
| Start stylus writing outside overlay | Nav auto-collapses if enabled; unpinned temporary panels dismiss |
| Finger palm rests on top/nav/pen controls while pen writes | Unintended gesture rejected; genuine pen input and deliberate finger input remain possible |
| Hover, hardware palm events, stylus plus multi-touch | No dropped pen stroke or extra button command |
| Document Switcher and close, reorder, reopen | Real thumbnails, type/title/count, current document indicator; session state retained |
| Split View switch active pane, swap and close | Independent viewport/lock states; no title rows; existing selection/clipboard transfer |
| Floating PDF/notebook page thumbnails | Select, manage and add pages where applicable |
| Horizontal and vertical pen bar, pinned colors and dock | No canvas resize; controls remain reachable |
| Focus and restoration (Back or intentional hold) | Same viewport; no permanent overlay strip |
| OCR, text paste, highlighter, eraser, audio, export, backup | Existing functions preserved |
| Continuous writing and repeated switching | Check frame statistics, memory, latency and errors on real devices |

The palm policy uses adjustable device-dependent heuristics and hardware tool types. It is not a proof that all possible palm contacts will be rejected. No comparative frame-rate, battery or latency values are claimed. APK is aligned but unsigned and requires the original user-owned key before the actual upgrade can be tested.
