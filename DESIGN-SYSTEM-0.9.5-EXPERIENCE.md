# INKORA — Experience Rebuilt design system

This revision adapts Apple Notes' direct tool access and Samsung Notes' folder/document organization to native Android, without copying their trademarks or assets. The supplied three reference screenshots informed instrument grouping, direct thickness/opacity customization, and folder hierarchy. No glass, real-time blur, glossy effects, or animated background rendering are introduced.

## Tokens

| Token | Value / behavior |
|---|---|
| Spacing | 4, 8, 12, 16, 20, 24, 32 dp |
| Touch target | 48 dp for the primary tool row and quick slots |
| Icon | 24 dp optical canvas inside the 48 dp target |
| Radius | Small 8; control 12; surface 16 dp |
| Typography | Android-scaled native text; titles 24–32 sp, section 20, body 14–16, captions 12–13 |
| Light | Semantic background #F2F2F7, surface #FFFFFF, secondary #E8E8ED, readable text #17171C |
| Dark | Semantic background #101014, surface #1C1C22, secondary #28282F, text #F5F5F7 |
| AMOLED | Background #000000; surface #111116 |
| Accent | User preference; existing contrast-aware adjustment and selected surface tint |
| Borders | Existing semantic design border; focus indicated by accent outline |
| Depth | 0–6 dp on revised chrome; high-performance profile reduces decorative elevation |
| Motion | Short 120 ms split-tools expansion; disabled when system animations are disabled or High Performance is active |

## Components and interaction

- **Writing toolbar:** grouped original pen, pencil, highlighter, eraser, lasso, Image Plus, Undo, Redo and More controls. Active non-default instrument remains visible. Expanded mode exposes favorite instruments and secondary actions; full pen library remains available. 48 dp controls wrap rather than shrink or use a hidden horizontal strip. Three pinned colors and three thickness slots retain their existing data and behavior. Visible tools can be reordered; header tool button toggles the dock, dragging the button up/down docks it at that edge. Left-handed alignment is retained.
- **Pen customization:** compact popover for thickness previews, opacity, pinned colors and favorites; long press edits shortcuts. Presets and the prior detailed instrument settings are available within the popover. Presets remain full configurations. No default brush parameters or rendering algorithms are redefined.
- **Library:** Home shelves and a single Folders destination; actual first-page thumbnails for persisted notebook documents and PDF page previews, with existing cover artwork as a loading/fallback state. Long press exposes contextual actions immediately.
- **Split View:** no duplicate writing toolbar; panel-specific commands collapse into one overflow when the pane is narrower than 330 dp. Repositionable shared tools panel remains available; editing still routes through the active pane.
- **Dialogs and settings:** shared solid background, consistent radius, bounded scrolling, semantic destructive actions, native screen reader semantics for standard controls.
- **Themes:** controls use semantic palette; stored ink and paper options stay independent. The exact existing contrast-assistance behavior is not modified.
- **Accessibility:** Android font scaling and RTL layout remain supported; primary controls have accessible names and tooltips. New quick slots expose selected state. All layouts still require device-level large-font and screen-reader verification.

## Reference access

- Apple HIG, toolbars and interaction principles: https://developer.apple.com/design/human-interface-guidelines/
- Markup tools: https://support.apple.com/en-om/guide/ipad/ipad6350b8dc/ipados (indexed official article available).
- Markup visuals: the supplied Apple reference images and provided Apple Help image URLs were reviewed; images are not embedded in the application.
- Handwriting selection: https://support.apple.com/guide/ipad/add-drawings-and-handwriting-ipada87a6078/ipados (indexed article available; no engine behavior taken from it).
- Folder management: https://support.apple.com/en-asia/guide/ipad/ipadc44c8c4a/ipados .
- Samsung organization: https://www.samsung.com/us/support/answer/ANS10004548/ and the supplied folder/pen reference screenshot.
- Direct Apple Support article URLs returned HTTP 429; the indexed official regional/alternative articles supplied the relevant guidance. Samsung community favorite-pen image redirected to a community landing page, so the supplied screenshot was used for that visual guidance.

## Validation status

This is implemented source-level design work and a signed development build. No actual runtime screenshots are available from the current environment. The supplied reference screenshots are not screenshots of INKORA; they are not represented as before-and-after evidence. A complete visual audit, font scaling, touch accessibility, and portrait/landscape/split verification remain required on Android.
