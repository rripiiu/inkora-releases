# INKORA 0.9.9 — Advanced Color Studio

## Changelog

- Rebuilt the contextual Color Studio (not the application or handwriting engine) around Palettes, Wheel, RGB, HEX and Recent sections. Includes previous/current chips, writing preview, hue wheel, saturation/brightness, precise RGB sliders and text entry, exact HEX/ARGB input, opacity, reset, cancel and Apply.
- Palette/recent swatches apply with one tap; long press opens preview/adjust, save, pin, edit/name and remove actions. Hold and drag the current color into an editable palette or pinned slot. Editable palette reorder uses a distinct drag mode. Built-in collections are immutable and can be copied for editing.
- 14 eight-color coordinated collections: Classic, Pastel, Soft Neutral, Earth Tones, Academic, Sakura, Ocean, Midnight, AMOLED, Highlighter, Monochrome, Vintage, Autumn and Professional.
- Versioned local palette catalog with UUIDs, optional color names, create/rename/duplicate/delete, global and document-specific ownership, and saved active palette per document. Global default is available to other documents. Document-scoped palette assignment enables existing document-specific pinned slots and initializes missing slots, while retaining already stored pin values. Legacy named palettes and recent/favorite colors remain accessible.
- Three floating toolbar slots retained, with pin-target selection, palette swatch assignment, manual sampling, drag/drop and active RGB indication. Pinned colors and visible eyedropper samples preserve the active pen's opacity, while explicit custom ARGB selection preserves stored opacity. Highlighter-only pins remain separate.
- Eyedropper: stationary finger hold (420ms, 5dp motion threshold, no multipointer hold) or explicit Sample action in Color Studio. Finger hold may be disabled under stylus settings to retain previous long-press behavior. Dragging samples a 17×17 bitmap patch of the existing document drawing; circular loupe displays sampled region and visible composite color. Release applies RGB, haptic feedback where supported, and offers save to palette. When a nearby editable stroke segment is identifiable, offers its original stored color separately; this is a geometric candidate, not inverse-compositing.
- Sampling excludes eraser, lasso, image object editing, PDF loading and outside-page positions. Existing stylus input is untouched unless explicitly armed for sampling. Gesture cancels on extra pointers, cancellation, lifecycle changes or pane release. The picker targets the active document. No full-page bitmap creation is required by the sampler; reuse valid committed cache or render the clipped patch directly. Updates throttled to roughly 22 samples/s during drag, with forced release sample.
- Gallery extraction: locally decode a downsampled image (maximum dimension approximately 256px), create a weighted 4-bit RGB histogram, remove near-duplicates, choose up to 5, 8 or 12 representative colors, edit HEX values, name/save palette and optionally pin first three. A source with fewer distinct colors intentionally yields fewer results rather than generating invented colors.
- Recent color history stores exact ARGB, deduplicates, persists up to 40 colors, and supports clearing, saving and pinning. Legacy favorites are still available.
- Versioned JSON palette document (format inkora.palette, version 1), Storage Access Framework export/import and backup of all custom palettes, individual JSON sharing through a grant-only provider. Import validates structure, identifiers, names and color strings, assigns new IDs, preserves existing palettes and retains owner only for locally known notebooks. No fixed palette count; 8 MiB safety limit for catalog/import. Palette list swatches page in 48-color batches.
- Native theme and RTL controls reused; no network, paid API or Google Mobile Services dependencies.

## Verification

| Area | Evidence |
| --- | --- |
| Exact color values | 10,000 random ARGB round trips; invalid HEX rejection |
| Curated collections | 14 distinct IDs, 8 colors each; duplicate independence |
| Extraction | 5/8/12 output, near-duplicate exclusion, monochrome exactness, transparent-pixel exclusion |
| Existing handwritten precision | 48,000 synthetic stroke sequences across 100 cells; 0.9.8.2 tests retained |
| Regression | 36 JVM test programs passed: 28 core + 8 app |
| Protected engine | Core ink files, Notebook, GraphiteBrush, ProfessionalInk, StylusJitter, StylusAudit, StylusDiagnostics, EraseIndex and PDF strip/window files byte-identical to 0.9.8.2. InkView changes limited to sample-render cache selection; handwriting input function unchanged. |
| Upgrade signing | com.inkora.app, versionName 0.9.9, versionCode 26, minSdk 26, targetSdk 36. Prior certificate SHA-256 bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de; signed APK and alignment verified. |

No emulator or connected physical Android device was available. Android gesture routing, JSON persistence/import/export end-to-end, actual GPU-versus-software sampling equivalence, visual layout, performance on the MatePad/Samsung devices, and installation over real user data remain unverified. The exact-color tests concern stored ARGB values, not display calibration. Existing optional adaptive ink appearance and PDF dark/sepia transforms intentionally alter visible colors; the eyedropper targets the visible composite, not hidden original image channels. The nearby editable-ink candidate may not identify the topmost composited object.

## Physical acceptance checklist

1. Back up and install over 0.9.8.2 without uninstalling. Open a notebook. Long-press a pinned swatch or open Color Studio from the pen panel.
2. Draw several opaque and highlighter colors, hold a finger and drag across strokes, page background, imported image, text, shapes and PDF. Compare loupe with rendered content; ensure release applies sampled RGB and preserves opacity. Use Sample explicitly and test optional save/nearby original color.
3. Test slow/fast stylus writing, palm rejection, finger scroll, two-finger zoom, lasso, image selection (disable finger-hold sampler when using the former long-press image selection gesture), Draw & Hold, erasers, orientation, split pane changes and long sessions.
4. Create named global/document palettes, save a color, reorder by drag mode, rename/edit individual colors, duplicate/delete, reopen app and switch documents. Verify pins and assigned palettes independently in Split View. Test all appearance/language modes.
5. Extract 5/8/12 colors from a photograph, edit and pin. Export individual palette, share JSON, export backup, import into catalog and verify existing entries remain. Reject malformed JSON.

The screenshot/48-second ibisPaint video served as interaction reference (color sampling, swatch grid, current-color save and color picker); no ibisPaint visual assets were copied.
