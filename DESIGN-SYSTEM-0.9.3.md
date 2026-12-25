# INKORA 0.9.3 — Functional editorial minimalism

Original native Android UI, no glass, blur or reflective interface edges. Design references are layout guidance, not screenshots of the implemented build. Solid semantic surfaces, selective accent, visual hierarchy and functional 2–8dp depth on tools. Covers may have original illustrations or gradients, not interface glass. Primary/secondary/tertiary/destructive roles retained; destructive confirmations now recognize permanent-delete labels. Existing spacing tokens 4/8/12/16/20/24/32dp; typical touch controls 48dp, dense calculator keys adapt to viewport. Dialog button gaps increased to 8dp, new eraser/calculator/cover controls have explicit spacing. Some legacy adjacent button groups remain to be audited on device.

| Screen/component | Source-level change | Remaining acceptance |
|---|---|---|
| Home, Folders, Recents | Folder-first nav, legacy roots as folders, nested paths, colored folder icons, sort menu, pinned shelf and PDF thumbnails | Grid density and long title/RTL validation; manual sorting/drag-drop |
| Trash | Checked rows, selected/all operations, red irreversible confirmation | Narrow-window action layout, actual deletion/restore testing |
| Editor | Eraser panel 4–160, exact color, retained icons, calculator header icon | Actual latency, mask pixel artifacts, live/final fidelity |
| Split View | Compact movable expandable opaque Tools over workspace; independent pane controls | All pane combinations, collapsed/expanded touch routing, resizing, RTL/window tests |
| Calculator | Floating draggable resizable six-row keypad, expression/result, minimize/close, no scroll container | Small-screen usability and actual insertion/interaction |
| Settings | Separate Eraser category, prior master-detail themes and preferences retained | Screen reader, scaling, complete design audit |
| Study Hub | Prior actual review/timer/flashcard dashboard retained | New reference not fully reproduced; no invented study statistics |
| Create Notebook | Unified destination, original seven-style cover picker, prior live paper preview and physical sizes | More cover art, custom image and margin/grid studio not added |
| Palette/pens/shape dialogs | Existing live previews, three colors/widths; exact ARGB conversion | Full spacing/visual and pixel verification |

Light, Dark, AMOLED, System and English/Arabic remain supported by existing semantic design tokens. Paper appearance and stored ink color are independent. Reference designs inspired grouping, hierarchy and newly floating controls; real visual QA cannot be substituted with mockups.
