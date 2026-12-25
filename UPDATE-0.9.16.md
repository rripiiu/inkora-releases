# INKORA 0.9.16 — Fluid Interaction

## Release implementation

Native incremental upgrade on the 0.9.15.1 source. Reviewed all eight supplied reference images and the NameThatUI floating navigation/tool bar patterns. The update replaces or refines common native UI components while retaining the existing storage, rendering and study workflows.

- `FluidLayout`, `FluidNavigation`: central responsive dimensions, inset bottom navigation with More on compact screens, persistent 64/208dp landscape rail with width transition, shared library/Study Hub/settings navigation.
- `MainActivity`, `LibraryHome`, `FolderNavigation`, `MidnightShell`, `StudyHub`, `SettingsScreen`: adaptive library card space, shared navigation, compact headers, floating tab visuals, true editor action capsule, centered page capsule and narrow-window overflow. Existing destinations, real metadata and covers retained.
- `CreationFab`: labeled native action pills, single 56dp FAB, frequent actions close to the expansion origin and scrollable overflow.
- `FloatingTools`: 52dp capsule, 48dp touch rows, existing pinned collapse control, active pane positioning, no whole-toolbar scaling. Split retains default collapsed state and existing divider behavior.
- `FluidMenus`, `DocumentActions`, `FolderNavigation`, `MainActivity`: native anchored semantic action lists with destructive styling, viewport bounds, and fallback dialogs when no anchor is available.
- `SelectionBar`: icon contextual bubble, responsive action count and overflow, existing copy/cut/paste/delete/duplicate/transform workflows.
- `ToolCenter`: searchable native Command Palette with English/Arabic entries, categories, recent/favorite/pinned tools, Gesture Studio, Smart Word Erase Settings, Page Organizer and Ctrl+K. Existing IDs (including default radial Smart Gestures) preserved, new IDs appended.
- `HigControls`, `Design`, `UiPerformance`: consistent surfaces and timing, 48dp row/field targets, mobile draggable/tappable sheet sizing handle, native form state retained during resizing, larger-window dialogs, reduced motion. Existing pen popover and studio controls retained.
- `FluidFeedback`, `ContinuousGestures`, `IntelligentTools`: single compact notification capsule for gesture and selection feedback, guarded existing Erased/Undo operation.

## Compatibility and source audit

Package `com.inkora.app`, versionName 0.9.16, versionCode 34, minimum Android API 26, target 36. No database migration or preference reset. Existing 0.9.15.1 signing certificate retained. All core-ink Java files, PDF/persistence implementation and drawable resources (including Ink Fold identity and Fluid Icons) are unchanged. SmartWordErase and GestureGeometry recognition files are unchanged. No rewriting of the input sampling or drawing engine. No new WebView or third-party UI dependency.

## Build verification

- Java compilation, D8 dex generation, AAPT2 resource linking, zipalign and APK signature verification passed.
- Certificate SHA-256 matches 0.9.15.1: `bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de`.
- 47 JVM test programs passed (32 core-ink + 15 app): existing 46 regression programs plus `FluidLayoutTest`.
- New responsive test: 17,572 synthetic safe-area configurations, navigation breakpoints, selection widths, font-scale policy and stable radial/command registry.
- Existing synthetic tests include Smart Word Erase, gesture recognition, tablet/split viewport geometry, drawer/toolbar bounds, PDF strip and document state, radial layout, stylus coverage and jitter correction, history, file/folder safety, and study/recording models.

## Verification limits

No connected Android device or emulator was available; actual APK installation over existing data, rendered screenshots, accessibility/screen-reader checks, touch workflows, all language/theme/orientation combinations and hardware stylus performance are not verified. No ADB benchmark data or fabricated screenshots are supplied. A 20-minute writing test and before/after frame/memory comparison must be run on the Huawei MatePad SE 11 and Galaxy S24 FE before declaring complete physical acceptance. The design-system document describes actual implementation decisions and deviations, including reserved editor chrome strips, fade-only toolbar transition, unchanged tab loading, and remaining legacy secondary UI/Toast surfaces.

## Manual acceptance checklist

1. Backup the library and install over 0.9.15.1 without uninstalling. Check existing documents, annotations, gesture preferences and pen settings.
2. Rotate a compact phone/tablet and enter multi-window; verify Bottom More, expanded/collapsed rail, destination retention, list/grid filters, search, FAB position/actions and folder/document context menus.
3. Open a notebook, PDF, and board. Verify tabs, long titles, undo/redo, page navigation and lock controls, narrow overflow and real command actions.
4. Test tool expansion/collapse, left/right drag, pen/eraser popovers, selection bubble and its overflow, Split View active-pane toolbar and double-tap divider.
5. Toggle Smart Gestures through radial 600ms hold; write, scratch erase whole words including Arabic dots, use Undo, and continue writing. Confirm preference persistence, three erase modes, Gesture Studio and previews.
6. Verify light/dark/AMOLED, Arabic/English, increased font scaling, reduced motion, system insets, keyboard and Ctrl+K. Check all forms survive sheet resizing and close correctly.
7. Compare equivalent workloads on both devices: startup, library scrolling, notebook/PDF opening, tabs, repeated popups/toolbar toggles, 20-minute handwriting and erasing, memory, frame timing and stylus diagnostics. Record real observations; do not reduce display resolution.
