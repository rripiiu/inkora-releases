# INKORA design system — 0.9 extension

Extends `DESIGN-SYSTEM-0.8.0.md`; existing original brand, native Android semantics and user-selected accent preserved.

## HIG reference and implementation

Apple HIG [layout](https://developer.apple.com/design/human-interface-guidelines/layout), [materials](https://developer.apple.com/design/human-interface-guidelines/materials), [color](https://developer.apple.com/design/human-interface-guidelines/color), [typography](https://developer.apple.com/design/human-interface-guidelines/typography), [buttons](https://developer.apple.com/design/human-interface-guidelines/buttons), [toolbars](https://developer.apple.com/design/human-interface-guidelines/toolbars), [popovers](https://developer.apple.com/design/human-interface-guidelines/popovers), [sheets](https://developer.apple.com/design/human-interface-guidelines/sheets), [sliders](https://developer.apple.com/design/human-interface-guidelines/sliders), [accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility), [motion](https://developer.apple.com/design/human-interface-guidelines/motion). Layout, color, toolbar, accessibility, motion, material and popover guidance reviewed, together with 0.8 shared slider/toggle/menu research. Exact Apple numeric spacing values are not claimed.

## Tokens and materials

- `Design` defines intended spacing steps 4 / 8 / 12 / 16 / 20 / 24 / 32 / 48dp. Legacy individual screens still contain some intermediate constants.
- Semantic palette retained from 0.8: system/light/dark/AMOLED, adaptive accent contrast. Original indigo default deliberately retained; no global reset of custom accents.
- `Design.material` uses nearly opaque, subtly tinted upper edge and lower surface, 1px adaptive reflective border, 18–26dp corners, modest 4dp elevation on toolbar. `Design.interactive` uses subtle top highlight, lower shade and ripple pressed state. No costly live background blur, no artificial neon glow on UI. Neon ink tool is a drawing instrument, not a UI material.
- Native typography 12–16sp captions/body, 20–24sp sections and 32–36sp major headings; 11sp compact tab/nav labels remain. No proprietary font copied.

## Information architecture

- Home: continue from last opened notebook, new notebook and import PDF shortcuts, recent/pinned ordering.
- Library, Projects, Study, Settings as primary phone destinations; search accessible in library. Tablet sidebar separates workspace actions from collection filters and provides dedicated Search. Existing project/folder/PDF/favorite/trash paths retained.
- Document editor: persistent tab strip (title + close), active highlight, opening another document, long-press move one slot earlier; compact tools, additional instrument library, fixed quick-control row. Inactive document tabs store IDs and titles, not a second loaded rendering engine.

## Icon inventory

- Navigation: home, book, folder, study cap, search, settings, favorite star, trash, PDF, list/grid, plus.
- Editor: undo/redo, back/next, lock/unlock, fit, text, shape, lasso, palette, more, export, page organizer and tool indicators.
- 17 original writing instrument glyphs: ballpoint, fountain, gel, fineliner, technical, graphite, mechanical, brush, felt, calligraphy, reed, marker, highlighter, neon, dashed, dotted, laser; plus eraser. Existing outline drawings retained; new felt/neon/pattern/laser symbols added. `Pen Library` uses visual cards rather than a text-only list.
- `MenuGlyph`: miniature paper style/theme/orientation patterns for common appearance choices, contextual delete/color/search/duplicate/folder/pen/lock/import/export/rotate/scroll symbols, generic action fallback for unmatched labels. Not every semantic action yet has a manually mapped bespoke glyph.
- `PaperTemplates` is shared by document and gallery. All 22 template previews are actual paper-renderer output, with legacy ID geometry preserved and twelve new planner/study/professional variants.

## Accessibility and constraints

48dp target on major controls, native input semantics, visible selected states, icon descriptions, RTL inherited layout, modest horizontal gaps, phone compact overflow. Tabs/quick controls keep some 44dp targets. Full screen-reader, font scale, keyboard navigation, accessibility contrast and motion/transparency audit are pending runtime testing. No accessibility compliance certification or genuine iOS Liquid Glass rendering claimed.
