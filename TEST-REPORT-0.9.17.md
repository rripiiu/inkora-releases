# INKORA 0.9.17 — Verification report

Date: 2026-12-06. Baseline 0.9.16.1. Scope: source-level and build verification only; no physical hardware or emulator was available.

## Executed

| Check | Result |
|---|---|
| Native Java compilation against Android SDK 36 | Pass |
| D8 dex generation / AAPT2 resources and packaging | Pass |
| APK alignment and Android signing verification | Pass |
| Package / version / SDK manifest inspection | com.inkora.app; 0.9.17; code 36; min 26; target 36 |
| Certificate comparison with 0.9.16.1 | Same SHA-256: bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de |
| 33 core-ink JVM test classes | Pass |
| 16 app JVM test classes | Pass |
| New CaptureGeometryTest | Pass: region scaling, edge and 3 MP allocation cap, rotation, clamping, invalid input |
| HighlighterLayerTest | Pass: 65,536 reference color/opacity cases; not an Android pixel rendering test |
| Existing regression coverage | Pass: spatial grid, image geometry, split viewport, radial layout, Smart Word Erase, gestures, history, page strip, icons, responsive layout and stylus jitter |

## Pending device acceptance

Run on Huawei MatePad SE 11 and Samsung Galaxy S24 FE, portrait, landscape, Split View. Before installation, back up the current workspace and verify the upgrade via adb install -r (never uninstall or clear app data).

| Scenario | Expected | Status |
|---|---|---|
| Toolbar icon below eraser; tap / long press | Direct, highlighted, remembered mode | Not run |
| Rectangular and freeform capture | Accurate bounds; transparent freeform exterior; no UI chrome | Not run |
| Resize/move handles and cancel | Region follows document coordinates / no accidental ink | Not run |
| Mixed-size PDF pages, zoom, pan, rotation | Correct crop; original PDF unchanged | Not run |
| Highlighter on white/dark PDF and notebooks | Capture matches editor contrast | Not run |
| Editable copy/cut of ink, images and text | Complete selected objects only; locked and neighboring objects preserved | Not run |
| Cross-page, cross-tab and split paste/drag | Correct pane and page; editable images selected | Not run |
| Image transform, paste/cut undo and redo | Transactional restoration; unrelated pane unaffected | Not run |
| Native English and Arabic PDF text | Correct reading order and editable paste on supported API | Not run |
| Scanned PDF English/Arabic OCR | No bundled OCR implementation; area capture remains available | Not implemented |
| Older Huawei PDF text extraction | API availability must be checked; otherwise image only | Unsupported without public text API |
| Clipboard history restart / clear / limits | Local retention and privacy behavior | Not run |
| Export/save/share | Valid PNG and PDF; pasted content persists; no editor controls | Not run |
| Reopen and cloud/backup compatibility | Existing data and asset references preserved | Not run |
| Extended writing and repeated large crops | No added latency, crashes or memory growth | Not run |

## Performance protocol

Use equivalent documents, native density/resolution, zoom, refresh rate and animation settings on both releases. Reset gfxinfo for each repeated workload; collect frame statistics and meminfo. Measure capture/encoding latency and UI responsiveness with tracing. Compare repeated captures, native text extraction, notebook/PDF paste, Split View transfer and a 20-minute writing session. No hardware measurements were available and none are inferred from JVM tests.
