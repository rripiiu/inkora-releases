# INKORA Fluid Design System — 0.9.16

Native Android UI, existing Fluid Graphite color system and Fluid Icons. The eight design boards supplied in `INKORA-0.9.16-Design-References.zip` are the visual references. NameThatUI's floating pill bar (https://namethatui.com/web/floating-pill-bar) is a conceptual reference for separating destination navigation from page actions, with expandable/collapsible capsules. No HTML, WebView, backdrop blur or web component dependency is used.

## Tokens

Central implementation: `FluidLayout.java` (geometry/motion), `Design.java` (color, surface, ripple and icon), `HigControls.java` (native controls), `UiPerformance.java` (motion policy). Values are dp except typography (sp) and durations (ms).

| Token | Target | Actual implementation / exception |
|---|---:|---|
| Micro / related / compact / content / section / major | 4 / 8 / 12 / 16 / 24 / 32 | Existing Design spacing constants retained; used for new navigation, rows and surfaces. |
| Standard / compact icon | 24 / 20 | 24-unit vector geometry; compact header/toolbar visual scaling independent of the cell. |
| Touch target | 48 | Standard buttons, toolbar and selection cells; header width 44 on sub-360dp windows. |
| Writing toolbar | 52 | 48dp cells plus 2dp edge padding. |
| Document tab | 44 visual | 48dp cell, 2dp top/bottom inset; close cell 48dp. |
| Bottom navigation | 64 | Expands up to 88dp for increased font scale. |
| Sidebar | 64 / 208 | Persistent collapsed/expanded rail. |
| Creation FAB | 56 | Existing native button and real commands. |
| Menu / field | 48 minimum | Wrap content for translations and increased text scale. |
| Default gap / inset | 8 / 12 | Shared components; existing screen-specific spacing remains where needed. |
| Dialog radius | 24 | Modal/compact sheet surface. |
| Label / secondary | 14–16 / 12–14 | Standard; compact labels 12, larger headings 19–24. |
| Press / expand / popover / sheet | 120 / 180 / 200 / 220 | Android ripple/property animation; runtime reduced-motion/system animation controls override motion. |

Colors remain the existing `Design` theme tokens: dark `#08090B` background, `#17191E` surface, `#22252B` secondary, `#30343B` border, `#F5F5F7` text, `#A1A7B0` muted, cyan `#55C6F5`. AMOLED background remains black and surface `#111317`; light uses existing neutral surfaces and darker cyan. User accent preferences remain active. Destructive rows use existing red semantics. Selected states use accent-soft backgrounds plus semantic selected state, not color alone.

## Component inventory

| Component | Source | Interaction and preservation |
|---|---|---|
| Adaptive bottom capsule | FluidNavigation, MainActivity, MidnightShell | Four compact destinations (Home, Folders, Study, More); six wider destinations; More anchors Favorites/Trash/Settings. Inside non-editor shell only. Content reserves space for navigation and creation controls. |
| Landscape sidebar | FluidNavigation | 64/208dp width with persistent `fluid.rail.expanded`; width animation (library shell only), icon labels/tooltips, all six destinations. Available window width/height rather than device model. |
| Library cards/search/filter | LibraryHome, LibraryFilters, FolderNavigation, MainActivity | Actual notebook cover/PDF preview and existing document metadata; responsive card width derived from rail reservation. Existing grid/list/filter state retained. |
| Creation capsule | CreationFab | Single 56dp FAB, unified labeled pills, upward scrollable stack, frequent creation actions closest to FAB, outside dismissal and action dismissal. |
| Document tabs | MainActivity | Inset 44dp visual capsule inside 48dp cell; horizontal scrolling, real document title, close, existing tab state. |
| Editor commands / footer | MainActivity | Separate action capsule; narrow width hides secondary commands into document options. Inset centered page capsule reserves its own layout strip, not over paper. |
| Writing toolbar | FloatingTools | 52dp vertical capsule, 48dp controls, existing scrolling/pinned footer and active-tool collapse. No whole-toolbar icon scaling. Active-pane bounds in Split View; existing drag and placement preferences. |
| Anchored action menus | FluidMenus, DocumentActions, FolderNavigation, MainActivity | Safe-area clamping above/below anchor, semantic icons, destructive divider/red. Focusable native PopupWindow; dismiss before invoking action. Modal fallback when no live anchor. |
| Selection bubble | SelectionBar | Copy, cut, duplicate, move affordance, delete and overflow; narrow pane reduces direct controls but overflow retains actions including paste. Existing selection transforms; no gesture preference mutation. |
| Pen/highlighter/eraser/color popover | PenQuickPanel, FloatingTools, existing studio classes | Existing anchored real brush controls and rendered previews retained; shared material/motion. Advanced dialogs remain. |
| Compact sheets/dialogs | HigControls | 24dp surfaces, semantic icons, native forms, responsive scroll height, visible handle with 48dp touch area and expansion/compaction without losing form data. Larger windows retain centered dialogs. |
| Command Palette | ToolCenter | Native search list, bilingual matching, real command IDs, existing pin/favorite/recent, category chips. New Gesture Studio / Smart Word settings / Page Organizer IDs appended; Ctrl+K in editor. |
| Sliders/switches/fields | HigControls, SettingsScreen | Existing live values and callbacks retained; setting row wraps labels; value limits. |
| Feedback | FluidFeedback, ContinuousGestures, IntelligentTools, SelectionBar | Compact single nonmodal feedback for gesture/selection events; erase Undo remains guarded by active pane/page and cancelled on subsequent edit. Other existing native Toasts remain. |
| Motion | UiPerformance, FluidNavigation, CreationFab, FloatingTools, HigControls | No expensive blur; alpha/translation, sidebar width animation; toolbar size switched immediately with fade (not icon scale). |

## Responsive and accessibility policy

- Sidebar only when width >=720dp, height >=480dp and landscape-shaped window. Otherwise bottom navigation. Wider bottom navigation requires >=520dp and font scale <=1.3; compact More retains all destinations.
- Editor navigation is separate from library navigation. Existing system bar/cutout inset handling remains. Anchored menus clamp against Android's visible window frame; selection controls clamp within active ink pane.
- Compact editor header and footer expose secondary commands in document options, preventing tiny direct controls. Settings rows wrap content, and native focusable controls provide content descriptions and tooltips. RTL layout mirroring follows root direction; existing physical icon meanings remain unchanged.
- Motion checks `ValueAnimator.areAnimatorsEnabled` and existing `motion.mode`; high/low-memory performance settings retain their behavior. No new animation runs in the ink draw loop.

## Known deviations and verification boundary

This is an implemented native redesign, not a pixel-matched recreation of the concept images. The reference's fully floating editor chrome is implemented as inset capsules occupying reserved layout strips to avoid covering writable content. Toolbar switching uses final size plus opacity, not literal continuously interpolated height. Existing tab loading/navigation behavior remains unchanged; no new tab cache architecture was introduced. Some advanced forms, feedback messages and deep secondary screens retain their existing native layouts and styles, sharing central tokens where applicable. Full per-screen visual/accessibility audit, actual screenshots, and performance comparison remain pending on Android hardware or emulator. Synthetic dimension tests are not screenshot or interaction tests.
