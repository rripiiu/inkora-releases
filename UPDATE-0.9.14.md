# INKORA 0.9.14 — Fluid Icons & Ink Fold Identity

## Release changes

- Upgraded the existing 0.9.13 native project in place. Package `com.inkora.app`, versionCode 31, minimum API 26, target 36.
- Imported 243 approved vectors from `INKORA-Icon-System-Concept.zip` into native Android VectorDrawable resources. The 24-unit geometry, reference stroke widths, rounded endpoints, joins, and applicable licensing are retained. SVG primitive shapes and transforms were converted to Android paths/groups, not rasterized.
- Introduced `IconRegistry` with stable explicit vector identifiers. Localized menu labels are tagged at their callsites; changing language does not change the identifier. Legacy named glyph keys are centrally mapped. Unknown actions no longer default to ellipsis. Text-only rows remain visible and functional where no explicit icon was assigned.
- Updated document actions, creation menu, toolbar controls, writing instruments, study and editing menus, split controls, tool center and radial shortcut glyphs. Replaced translated-label classification in `Design.actionIcon`, `HigControls` and `MenuGlyph`.
- Corrected undo/redo and other supplied directional vectors, with physical rotation direction retained. Existing layout-aware navigation remains in place.
- Applied theme-aware vector tinting and cached drawable instances on icon views. No on-frame SVG parsing or bitmap decoding for these vectors.
- Adopted the supplied Ink Fold identity. Legacy launcher artwork preserves the approved image; adaptive foreground isolates its fold and nib, with a separate graphite background and API 33 monochrome layer. Includes a 512px store icon and original reference PNG. Android launcher masks apply to the adaptive layers, not an embedded rounded tile.
- Retained existing versioned ink engine, document formats, database and storage logic, editor navigation and toolbar lifecycle; no data reset or migration added.

## Source icon audit

The audit inventory `ICON-INVENTORY-0.9.14.csv` contains 1,412 indexed pre-update source observations: 825 explicit localized source assignments, 82 direct glyph-key observations, and 505 remaining labels (many are descriptions, values, status messages, dynamic names, or text-only actions). 217 distinct explicit vector IDs are used by tagged labels and every such ID resolves to a supplied resource. All direct keys observed in the original static inventory resolve to a native vector.

| Area | Change |
|---|---|
| Document menus | Separate zoom, actual size, fitting, rotation, input, split, tabs, page organizer, PDF export, calculator and flashcard symbols |
| Library | Distinct creation, import, document/folder, favorites, trash, restore, share and move actions; creation FAB remains single |
| Ink | Individual instrument silhouette mapping, eraser variants, lasso and shapes, toolbar controls and pinned-color behavior |
| Study | Distinct Ink Replay and Lecture Replay, tape, reference, math, flashcards, elements and recognition symbols |
| Selection | Copy, paste, duplicate, crop, rotation, locking and layer actions |
| Rendering | Native resource registry and per-view drawable cache; no translated substring fallback |
| Branding | Approved Ink Fold reference, legacy, adaptive, monochrome, store listing and round manifest entry |

The source inventory is not a claim of exhaustive runtime coverage: dynamic labels, text-only controls, some contextual state variants and native dialog surfaces require further device review. The old drawing engine was not rewritten. No existing drawing tools were intentionally removed.

## Build and automated verification

- ECJ Android Java compilation: PASS.
- D8 dex generation, AAPT2 resource compile/link and ZIP alignment: PASS.
- 44 JVM test programs: PASS (32 core-ink tests, 12 app tests including new semantic registry test).
- Registry test: identical EN/AR semantic identity, rejection of inference from untagged labels, same-text/different-action isolation, distinct pen and arrow mappings, destructive state.
- Resource static audit: 243 vector XML files parse, 24x24 viewports, every explicit tagged identifier resolves.
- Existing `core-ink` Java files compared with 0.9.13 source archive: byte-identical.
- APK signature verification: PASS for v2/v3 using existing INKORA development certificate. SHA-256 certificate fingerprint matches 0.9.13: `bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de`.
- APK metadata: `com.inkora.app`, version 0.9.14 / 31, API 26–36.

## Physical-device acceptance (not yet executed)

No Android device or emulator was connected in this build environment. Actual installation over 0.9.13, screenshots, visual icon clarity at native size, launcher masks, RTL/LTR visual alignment, all menu states, extended writing and real frame/memory benchmarks are **not verified**. No benchmark improvements are claimed. The supplied 0.9.13 APK certificate matches this APK, but installation compatibility on the user's particular device must still be confirmed.

1. Back up the existing notebook library. Install the new APK over 0.9.13; do not uninstall or clear application data.
2. Confirm all documents/settings are present, then inspect every nested menu in English and Arabic, portrait and landscape, light/dark/AMOLED. Verify icon semantics, rotation direction, clipping, tooltips, and disabled states.
3. Verify launcher and themed icon rendering with circle, squircle and rounded masks; inspect About and recents.
4. Confirm no pen toolbar on the library, folders, favorites, trash, or settings; test notebook/PDF/board and split writable panes.
5. Test representative pen strokes, lasso, erasers, undo/redo, split swap, study tools, and radial actions.
6. On the same MatePad SE 11 and Galaxy S24 FE, compare equivalent 0.9.13 and 0.9.14 workloads using `adb shell dumpsys gfxinfo com.inkora.app reset`, `adb shell dumpsys gfxinfo com.inkora.app framestats`, and `adb shell dumpsys meminfo com.inkora.app`. Preserve display resolution and density. Measure stylus latency separately; record actual observations.

## References and licensing

`ICON-MAPPING-REFERENCE.csv` retains the supplied mapping sheet. `FLUID-ICONS-LICENSE.txt` retains the supplied notices, also bundled as a raw app resource. `tools/integrate-fluid-icons.py`, `tools/refine-icon-mapping.py` and `tools/create-ink-fold-assets.py` document the conversion process. The initial importer is intended for the original 0.9.13 source and should not be rerun on an already tagged tree. The generated native resources in this release require no runtime conversion.
