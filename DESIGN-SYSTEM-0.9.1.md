# INKORA 0.9.1 — Refined edges, soft depth

This extends the prior semantic tokens in `Design.java` and the original icon library. It intentionally removes large gradient material backgrounds. It is an Android-native interpretation of Apple HIG, not a port of Apple's proprietary UI.

| Token | Default |
| --- | --- |
| Spacing | 4, 8, 12, 16, 20, 24, 32 dp |
| Standard touch target | 48 dp (dense quick slots retain 44×48 dp) |
| Content | Opaque semantic surface; thin border where grouping matters |
| Interactive controls | Subtle 3.5% upper light blend, 1.5% lower shade, rippled press feedback |
| Tool dock | 24 dp radius, lightweight elevation; no blur |
| Cards / popovers | 16–26 dp radius, solid surface |
| Themes | Existing System, Light, Dark, AMOLED; custom accessible accent |
| Paper | Independent appearance. Shared template renderer; increased dark template line contrast |

## Adaptive patterns

- Wide library: scrollable 230 dp navigation, content grid and search; compact phone navigation otherwise. Keep section shell resident and update selected state.
- Wide editor: combined dock when actual tool widths plus the quick-row budget fit; secondary row otherwise. Single tab avoids extra row. Minimal balanced paper margins and portrait/landscape independent fit modes.
- Wide settings: 205 dp category rail and centered detail up to 640 dp. Only existing meaningful settings categories are presented.
- Wide study: review and focus cards with 16 dp separation; timer and its controls inside its card. Compact math shortcut; actual counts, no fabricated data.
- Creation: form plus live actual paper renderer; compact layout on phones. Template lines use same rendering as documents.

Existing semantic design controls and color/pen/eraser settings remain. Runtime screen-by-screen visual and accessibility certification is not yet performed. This document describes implemented source behavior, not a certified Apple interface or measured device result.
