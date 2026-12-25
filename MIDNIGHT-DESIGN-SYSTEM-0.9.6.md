# INKORA 0.9.6 — Midnight Studio design system

## Identity

Midnight Studio uses matte graphite and warm paper, restrained blue accents, a completely opaque interface, and original notebook artwork. Decorative illustrations occur only on the notebook cover artwork. The editor continues to use the existing native handwriting canvas; this is an Android presentation system, not an iOS clone.

### Semantic colors

| Token | Dark | Light |
|---|---|---|
| Background | #111318 | #F6F3ED |
| Sidebar | #171A20 | #EEEBE5 |
| Surface | #1C2027 | #FFFFFF |
| Elevated surface | #252A33 | #F8F6F1 |
| Border | #3A414D | #D9D8D4 |
| Text | #F3F0E9 | #20242B |
| Secondary text | #A1A8B3 | #646C78 |
| Accent | #6894E9 | #426FC8 |
| Selection | #273B58 | #DCE6FA |
| Destructive | #EF6671 | #C93D4B |

AMOLED retains its opt-in black foundation. Existing custom accent preferences are respected. Accent text is chosen for contrast. Document color remains governed by its stored paper and ink values; the existing explicit contrast-assistance option remains separate.

### Typography, spacing and components

- Android system sans-serif with native Arabic fallback; 30sp greetings/screen titles, 20–22sp sections, 14–16sp primary controls and content, 12–13sp metadata. Decorative serif can be used on covers only.
- 4, 8, 12, 16, 20, 24 and 32dp tokens; 48dp main control targets; 24dp optical vector icon canvas.
- Reusable matte surfaces, thin borders, ripple/focus/selected states. No liquid glass, real-time blur, gloss, or continuous animation.
- The floating toolbar uses 180ms opacity/scale motion when system animation policy and performance profile allow it. On constrained devices it changes immediately.
- Original distinct instrument, lasso, image-plus, folder, calculator, grip and collapse glyphs. Writing controls retain their existing action handlers and stored pen configuration.

### Library composition

- Single Home and Folders destinations; no redundant Recents, Files or Projects tab. Favorites, Trash, Study Hub and Settings retained.
- Compact 196dp tablet sidebar, warm or midnight surfaces, blue New action, welcome header and search.
- Cover-first shelves, no repeated document IDs across shelves, compact resume card and real PDF preview cards. Empty shelves are omitted; actual document data is used.
- Horizontal folder tiles with colored folder silhouettes, counts and existing contextual actions/drag and drop.

### Editor composition

- Header and slim typed document tabs above the existing canvas. No default editor sidebar.
- A separate overlay controller owns the writing-toolbar surface, independent of the document layout hierarchy. Regular editor uses the main pen/color/width controls; Split View uses a compact grip, pen, highlighter, eraser, lasso, pinned colors, More and collapse.
- Collapsed state is one 56dp panel with a 48dp active instrument icon and small grip dots. The icon reflects pen, highlighter, eraser or lasso. Both states are draggable, with independent normalized position preferences for regular/split contexts.
- Expansion/collapse changes only overlay hierarchy and dimensions, never the protected canvas.
- Pen, color and eraser customization is available with anchored popovers on wide editor windows; phone fallback uses the shared dialog layout.

### Covers

36 original static 360×480 indexed PNGs: 6 Classic, 12 Midnight, 10 Editorial, 8 Textile. Includes restrained clothbound designs, gold lunar and mountain line art, botanical branches, orbital plates, modern geometric compositions, and paper/fabric/leather-inspired textures. Textures are baked into assets; nothing is generated per frame. The gallery decodes asynchronously with a 6 MiB bounded LRU and at most 12 pending keys. Custom colors, first-page preview, optional title and local photo covers remain selectable; photo covers are selected from document options after creation.

### Reference sources

The seven attached designs were reviewed semantically (the image-board order differs from the numbered prose): collapsed split, expanded split, library/folders, dark/light editor, study/settings, pen/color/eraser, image/crop/calculator. The screenshots are design references, not evidence of actual Android rendering.

Official design references: Apple [layout](https://developer.apple.com/design/human-interface-guidelines/layout), [buttons](https://developer.apple.com/design/human-interface-guidelines/buttons), [toolbars](https://developer.apple.com/design/human-interface-guidelines/toolbars), [sidebars](https://developer.apple.com/design/human-interface-guidelines/sidebars), [menus](https://developer.apple.com/design/human-interface-guidelines/menus), [typography](https://developer.apple.com/design/human-interface-guidelines/typography), [color](https://developer.apple.com/design/human-interface-guidelines/color), [accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility), [Markup](https://support.apple.com/guide/ipad/ipad6350b8dc/ipados), and Samsung [note organization](https://www.samsung.com/us/support/answer/ANS10004548/).

## Validation boundary

This document describes implemented source-level tokens and layout architecture. The actual visual fidelity gate, contrast and large-font verification, and device screenshots require Android runtime testing; they have not been completed in the current build environment.
