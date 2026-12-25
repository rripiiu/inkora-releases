# INKORA 0.9.12 — Fluid Experience

## Release scope

Native Android update of the existing 0.9.11 code, informed by the three Fluid Experience concept boards. Package `com.inkora.app`, versionCode 29 (previously 28), versionName 0.9.12, minimum API 26, target SDK 36. Existing document IDs, database schema, storage directories, preferences, launcher icon, backup architecture and local-first operation are retained. The development signing certificate matches 0.9.11. No new permissions, cloud dependency or Google Play Services requirement.

## Changelog and access

| Feature | Access and behavior |
|---|---|
| Pen Quick Actions | Rest a writing stylus on the canvas for 600 ms, drag without lifting toward a button, release to run it. Release at the contact/neutral center to cancel. |
| Radial customization | Settings → Stylus → Pen Quick Actions. Enable, haptics, handedness, 350–1200 ms delay, 40/42/44 dp preferred button size, 3–8 actions, shortcut slots, motion. |
| Tool Center | Grid icon at the bottom of floating toolbar. Searchable Write, Insert, Study, Edit, View and Settings categories, recent and favorite tools. Long-press a card for favorite or pin/unpin; one independent additional toolbar pin, alongside existing creative shortcut. |
| Pen Studio | Tap active pen, or long-press to open the visual instrument library. Horizontal nib cards, engine-rendered samples, active preview, width, opacity, pinned colors, palette, advanced controls, named presets and per-pen reset. Advanced controls expose pressure, smoothing, nib angle and tilt shading on applicable instruments. |
| New brushes | Watercolor, Charcoal and Chalk are selectable in the pen library, with persisted stable IDs 18–20. |
| Library | Library heading, compact horizontal document-type filters, distinct board cover, unified document card surfaces and metadata, actual cached PDF thumbnails via existing renderer, retained folders and pinned/continue/recent sections. |
| Creation | Existing single bottom-right create button, separate circular action icons and compact label pills, staggered motion. Eight existing actions retained. |
| Editor | Board tab icon, preserved scrollable thin tabs, compact vertical toolbar, three colors and protected collapse, independent tool pin and visual tool center. |
| First-use help | One-time editor hint explaining the stylus gesture and tool center. Settings contains instructions and customization. |
| Motion | Settings → Accessibility → Motion: Full, Reduced, Disabled. System animation setting also respected by the shared helper. |

Default radial order is Ink Replay, Smart Math, Lasso, Eraser, Study Tape, Color Studio. The registry also includes the requested alternatives: Highlighter, Lecture Replay, Smart Reference, Elements Studio, Smart Links, Zoom Writing Window, Undo, Redo, Shapes, Handwriting Recognition and Insert Image. Smart Math or handwriting recognition starts a freeform selection when no ink is already selected and automatically opens recognition after the region is completed. Table elements insert the existing editable 3 × 3 vector table. Focus Mode invokes existing full-screen editor mode. The previous advanced features remain wired to their original functional implementations.

## Radial interaction design

- Default visual circles: 42 dp diameter; configurable 40 or 44 dp.
- Six default buttons: approximately 132 dp total ring footprint including button diameter (45 dp radius with default spacing), without a central modal panel or glow.
- Neighboring button centers have at least 3 dp separation between visual edges; hit radius extends to 0.64 × diameter.
- Shift ring center inward near edges rather than clipping; narrow panes shrink the ring safely. Neutral zone covers the original contact and ring center, so a stationary release cancels.
- Optional highlighted label only, bounded to the pane; selected button uses existing accent and contrast text.
- No delayed drawing: a normal stroke begins at down. A hold timer is armed only for a valid ordinary stylus stroke; historical/current movement beyond 5 dp cancels pending activation. A successful hold rolls back the uncommitted stationary stroke before showing the overlay, preventing a committed dot or undo history entry.
- Active highlighter, eraser, laser, selection, smart gesture mode, armed study objects, replay, zoom window, color sampling and image edit modes are excluded from radial activation. Additional pointers cancel pending holds, retaining the existing input/palm and pinch behavior.
- Split View uses independent controllers on each pane and cancels the old pane's menu on activation change. Orientation, backgrounding, detachment, Back and cancellation remove the overlay and pending callback.

## Versioned ink rendering

New ordinary strokes use engine 3. Engine 0/1/2 saved strokes keep their pre-0.9.12 rendering algorithm; highlighter, neon, dashed, dotted and laser retain engine 1 behavior. The optional tilt field is additive (default -1 for old data), copied through stroke transforms and immutable history. No existing brush IDs are renumbered.

| Brush | New engine behavior |
|---|---|
| Ballpoint | Controlled mild pressure/velocity variation, rounded geometry, dense line. |
| Fineliner | Fixed narrow width; clean tips. |
| Fountain | Direction/nib-dependent and pressure-dependent geometry, tapered ends. |
| Brush | Strong pressure response and strong endpoint taper. |
| Gel | Smooth wider saturated coverage, rounded edges. |
| Technical | Fixed-width precision. |
| Pencil | Low-density textured grain, pressure-dependent coverage; tilt-adjusted shading width. |
| Mechanical pencil | Fine restrained graphite width and textured density. |
| Calligraphy / Arabic calligraphy | Direction-dependent thickness and opposite default nib angles, adjustable nib angle. |
| Marker | Broad, square or round nib with reduced density. |
| Felt-tip | Moderately variable width and grain. |
| Watercolor | Translucent layered edges and controlled pigment accumulation. |
| Charcoal | Low-density irregular granular edge, pressure and tilt-dependent coverage. |
| Chalk | Coarser grain, medium density, varied edge. |
| Highlighter | Existing transparent blending, square/round tips and Draw & Hold retained. |
| Neon / dashed / dotted / laser | Existing specialized rendering retained. |

The new engine uses paths, not a full-page bitmap or per-stroke bitmap textures. The committed path cache is budgeted to 16,000 input samples / 128 entries; live paths cap resampled points around 2,048 and texture dots per segment at 24. Pressure is read through existing device motion input; tilt is only stored when the device advertises its tilt axis and the value is finite. Tilt is captured at stroke onset, rather than per-point tracking; unsupported hardware uses sentinel -1 and a non-tilted profile. Existing stylus smoothing and jitter protection are preserved; new engine geometry uses smoothed samples and independent brush dynamics without altering stored old strokes. Preview cards call the actual versioned renderer with synthetic pressure samples, not static icon drawings.

## Updated design system and iconography

- Keep Midnight Studio material tokens and original theme accent, existing Light, Dark, AMOLED and System modes. Use the existing Arabic/English localization and RTL layout.
- Compact contextual floating panels use approximately 14–24 dp radii, restrained surface/background contrast, 1 px borders, and small elevation without real-time blur.
- Primary tool cards are two-column, 42 dp icon region plus readable 12 sp labels; 48 dp creation actions; 40–44 dp radial visual buttons with enlarged hit regions; toolbar retains compact internal scroll and protected collapse.
- Existing shared `Design.Icon` renderer uses a 24 × 24 vector coordinate system, 1.65-unit outlines, rounded line caps/joins and theme-aware tint. New watercolor, charcoal and chalk vectors and existing grid icon form the visual nib/tool center vocabulary. Board icon distinguishes infinite documents from notebooks and PDFs. The launcher is unchanged.
- Library covers preserve existing artwork and actual asynchronous PDF thumbnail cache; new board cover is a schematic vector grid rather than a live full-board thumbnail. Cards use consistent compact material surfaces and type metadata.
- Tool Center and Pen Studio are native popups positioned beside the toolbar where space permits and clamped by the existing placement routine.

## Motion specifications

| Interaction | Nominal duration | Motion |
|---|---:|---|
| Radial reveal | 160 ms | Individual circle scale 0.76→1 and alpha 0.2→1; instantaneous hit highlight. |
| Vertical toolbar | 180 ms | Height-axis scale/fade around its positioned edge. |
| Creation | 140 ms per item | Fade and 8 dp translation, 10 ms stagger capped at 70 ms; plus/close rotation 180 ms. |
| Pen Studio / Color Studio / Tool Center | 180 ms | Subtle fade and scale, no input delay. |
| Reduced / constrained hardware | 120 ms | Shared duration policy shortens effects; system animation-off and Disabled suppress shared motions. |

Existing ripple/selected-state effects are preserved. Animation never queues ink samples or delays stylus down. Radial dismissal removes the input overlay immediately rather than waiting for a transition; some existing document, folder, page and Split View transitions remain immediate, and not every legacy popup has a new animation.

## Implementation files

- `RadialLayout.java`, `RadialQuickActions.java`: radial geometry, lifecycle and input arbitration.
- `ToolCenter.java`: one shared semantic action registry with search, history, favorites and pin dispatch.
- `FluidBrush.java`, `FluidInk.java`, `PenPreview.java`: new brush profiles, versioned geometry and real previews.
- `ProfessionalInk.java`, `Notebook.java`, `InkView.java`: engine dispatch, additive tilt and gesture integration. Old `PenDynamics.java` remains unchanged.
- `PenQuickPanel.java`, `MainActivity.java`, `Design.java`, `FloatingTools.java`, `CreationFab.java`, `LibraryFilters.java`, `LibraryHome.java`, `SettingsScreen.java`, `UiPerformance.java`, `DocumentPane.java`: native UX integration.

## Automated verification

43 Java/JVM test entry points passed, including the existing 41 regression suites.

| Test | Result |
|---|---|
| RadialLayoutTest | PASS — 6,000 combinations of pane widths/heights, edge/corner locations, count and handedness. No overlapping visual circles or bounds clipping. Center/contact cancellation, six central hit targets and 5 dp movement tolerance passed. |
| FluidBrushTest | PASS — 15 distinct new profile width/density signatures across pressure, direction, phase and tilt; graphite width increases with tilt. |
| Existing full-screen stylus synthetic audit | PASS — 48,000 synthetic sequences, 100 regions, orientations, pane widths, zoom and stroke velocity/cadence. |
| Existing precision/refinement, stylus jitter, toolbar, split viewport and divider tests | PASS — retained logic regression tests. |
| Existing PDF, folder, color, intelligent learning, creative study, timer and storage geometry tests | PASS. |
| Native Java compilation, D8, AAPT2, zip alignment, APK v2/v3 verification | PASS. |
| Upgrade package prerequisites | PASS — same package and signing certificate, versionCode 28→29; no database reset or migration that requires deleting documents. |

## Verification boundaries and remaining limitations

No attached Huawei or Samsung physical device and no Android emulator were available. The APK is real, native and signed, but physical stylus hold timing, cancellation with actual palm contact, tilt hardware, rendering feel, real memory/fps, installation over a populated 0.9.11 database, RTL screenshots and all visual layouts still require on-device testing. The concept's 35–40% visual reduction is a design target; the code uses the explicit 40–44 dp circle specification, not a measured screenshot comparison. Existing supported features are retained in code, not individually verified by physical end-to-end tests. Existing background lecture and handwriting recognition limitations remain unchanged from 0.9.11.

The new brush distinctness test is mathematical, not a rendered screenshot or physical-stylus visual comparison. Tilt is initialized per stroke. Very long live strokes can be resampled by the new bounded renderer; actual handwriting latency on 4 GB devices needs validation. A complete visual overhaul of every legacy floating surface, richer interactive tutorials, and every requested navigation/page animation are not completed; existing functional surfaces remain available. The one-time gesture hint and configurable quick actions provide practical feature discovery now.

Before upgrading, create a workspace backup using 0.9.11. Install 0.9.12 directly over the installed app (do not uninstall). Verify a duplicate notebook and PDF, then try stationary 600 ms hold, moving writing, corner and Split View activation, central cancellation, highlighter Draw & Hold, pressure and tilt, brush samples, favorites/pin, theme changes and backup/restore. Report any device-specific issues with the model, screenshot and reproduction steps.
