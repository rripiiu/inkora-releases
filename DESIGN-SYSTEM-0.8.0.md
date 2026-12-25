# INKORA — Design system 0.8

Original native Android design informed by Apple HIG. No Apple assets, iOS runtime, or real Liquid Glass rendering are used.

## Principles and sources

- [Materials](https://developer.apple.com/design/human-interface-guidelines/materials): keep controls separate from the writing content, retain legibility. INKORA uses near-opaque elevated control surfaces as its low-memory fallback; paper/PDF remain content surfaces.
- [Menus](https://developer.apple.com/design/human-interface-guidelines/menus): clear grouped rows and readable compact choices. INKORA uses a consistent adaptive sheet or tablet panel instead of stock application dialogs.
- [Sliders](https://developer.apple.com/design/human-interface-guidelines/sliders): recognizable track/thumb, leading-to-trailing value direction, live feedback. INKORA retains Android SeekBar's native input semantics, draws its own 7dp rounded track and 22dp thumb, and supplies numeric readouts/HSV gradients.
- [Toggles](https://developer.apple.com/design/human-interface-guidelines/toggles): labeled binary state with distinct appearance. INKORA retains native Switch semantics and custom accent/neutral tracks.

## Semantic tokens

| Role | Light | Dark | AMOLED |
|---|---|---|---|
| Background | #F2F2F7 | #101014 | #000000 |
| Surface | #FFFFFF | #1C1C22 | #111116 |
| Secondary | #E8E8ED | #28282F | #28282F |
| Text | #17171C | #F5F5F7 | #F5F5F7 |
| Secondary text | #686875 | #A1A1AE | #A1A1AE |
| Border | #DADAE2 | #34343D | #34343D |
| Default accent seed | #625BF6 | #928BFF | #928BFF |

`Design` resolves tokens once for each screen, including system theme and custom accents. Accent colors are adjusted towards sufficient contrast against the soft accent surface; button foreground chooses higher contrast. Native starting-window styles follow the OS light/dark configuration. App-selected theme is applied on Activity content.

## Component grammar

- Spacing: 4/6/8/10/12/14/16/18/20/24/32dp used in the current native implementation (not yet a strictly normalized spacing scale). Grouped forms and dialog rows use 12–18dp margins.
- Typography: system sans-serif, regular labels 13–16sp, medium headings 19–36sp; Arabic shaping provided by Android font fallback. The system font scale is respected; no bundled proprietary font.
- Rounded corners: 10–14dp controls; 16dp color/preview; 24–26dp toolbar and sheet. Thin semantic borders, modest elevation, no expensive blur.
- Buttons/icon controls: shared ripple feedback, 48dp minimum row/button height; quick slots 44x48dp; toolbar icons 44–48dp depending on width. Accent-filled primary confirmation buttons, neutral cancel, red delete actions.
- Dialogs: `HigControls.Builder` renders app-owned lists, single/multiple choices, forms, confirmations and actions. `BoundedScroll` caps content; fixed footer remains accessible. Narrow screens bottom-align; tablet centers panel. OS-owned file picker/permission UI is deliberately retained. No stock `AlertDialog.Builder` call remains in MainActivity.
- Pen settings: anchored tablet popup or bottom phone popup, fixed Done footer, scrollable content, instrument selector, live preview, unified controls. Not a full collapsible advanced settings architecture yet.
- Editor: compact primary tool row with More overflow on narrow layouts, second toolbar row of three width previews and exactly three pinned color circles. Independent global/notebook and highlighter palettes, long-press customization. Expanded mode intentionally scrolls.
- Color Studio: hue wheel, contextual gradient sliders, swatch preview, HEX/RGB/HSV entry modes, recent/favorite colors and named palettes, explicit slot assignment.

## Accessibility and performance

Native SeekBar/Switch/Editor semantics, content descriptions on quick slots and icons, text labels on actions, RTL panel layout, visible selected state, neutral material fallback. No expensive live background blur or animations during handwriting. Screen-reader, font-scale, IME, split-screen, contrast at every custom accent and real low-memory visual testing still require Android runtime verification. No accessibility certification is claimed.
