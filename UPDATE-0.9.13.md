# INKORA 0.9.13 — Fluid Graphite & Performance Engine

## Release identity

Incremental native Java Android update based on 0.9.12. Package com.inkora.app, versionCode 30, versionName 0.9.13, minimum API 26, target SDK 36. Signed with the same INKORA Development certificate (SHA-256 bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de). APK SHA-256 b759b3059bd31c1b44f09a9b495d762f907213e5916343cdf9834273f3cfc90d. No new permissions, display settings changes, mandatory GMS, schema reset or launcher replacement.

## Fluid Graphite design system

| Semantic token | Dark | Light | AMOLED |
|---|---|---|---|
| Background | #08090B | #F5F6F8 | #000000 |
| Surface | #17191E | #FFFFFF | #111317 |
| Card | #22252B | #E9EDF1 | #22252B |
| Border | #30343B | #CCD2DA | #30343B |
| Default accent | #55C6F5 | #00658B | #55C6F5 |
| Primary text | #F5F5F7 | #20242B | #F5F5F7 |
| Secondary text | #A1A7B0 | #58616D | #A1A7B0 |

Centralized Design tokens apply across existing native editor, study, settings, popovers, menus and library components. Custom accent preferences are not overwritten. Surface contrast is opaque, with thin static borders, rounded controls and contained elevation. No photographs as UI wallpaper, blur, refraction or continuous decorative animation. Paper and PDF appearance preferences are independent.

Monoline icons retain the shared original 24×24 native Canvas coordinate system, 1.65-unit rounded strokes, existing directional RTL behavior and selected/disabled tint. The launcher is unchanged. Existing 40–44 dp tab and radial sizing, vertical toolbar and three pinned swatches remain. Sidebar has a rounded graphite surface and margin; the toolbar remains an editor-only capsule. Existing motion preferences remain; reduced motion and constrained profiles shorten chrome animations, not stylus input.

## Changelog

- Your Library title; Continue Studying cards based only on actual last-opened timestamps, title, type and page count; no invented progress or sync status.
- Home folder previews navigate to actual folder destinations; document shelves retain pinned, notebook, PDF and board groups; favorite status shown. Thumbnail renderer/cache preserved; board preview is schematic.
- Rounded landscape rail and graphite theme across study and settings. Existing bottom navigation, folder context and creation button retained.
- Tools panel adopts graphite styling, category controls and existing search, recent/favorite tools and pin options. Search scans all categories; tool IDs are stable.
- Tool Center shares the editor popup lifecycle; opening it outside a writable editor is blocked. Toolbar construction guards non-editor destinations. Study entry saves and closes any editor workspace before rebuilding; closing PDF/editor releases radial activation and writing popup. Split document picker hides the toolbar until dismissal.
- Preserve pen studio, brush IDs, versioned geometry and original saved strokes. Radial controls retain six default actions and customization; opening requires a writable editor. Split panes preserve original resizing, swapping and independent viewport mechanics.
- Performance profiles: Balanced (adaptive default), Battery Saver, High Performance and Low Memory. Old profile preference maps to the new preference until the user selects one. Profiles adjust image, thumbnail and PDF cache budgets and chrome duration, without modifying device resolution, density, system settings or pen accuracy.

## Source audit and optimization report

The historical ADB counters supplied by the user identify a problem, not a confirmed code-level cause. Review of source found possible pressure points:

| Area | Source finding and action |
|---|---|
| InkView | Each move triggered invalidate; switched ordinary move branch to frame-scheduled invalidation. Existing sample history, pressure, smoothing, jitter, erase and hold logic retained. Added Android Trace section INKORA canvas. |
| FluidInk | Existing live path rebuild even when draw repeats unchanged stroke. Reuse the previously built live geometry when stroke identity, sample count and last sample identity match. Added trace section INKORA Fluid path. Committed cache and geometry construction retained. |
| ProfessionalInk / FluidBrush | Existing version dispatch and width/density formulas retained. No backend replacement or new stroke simplification. |
| InkLayerCache / InfiniteBoard | Existing separate committed layers, indexed board drawing and cache/erase paths inspected and retained; no unverified algorithm rewrite. |
| PDF | Existing single worker and visible-window LRU reviewed. Skip reconstructing identical requested page windows; quantize render caps with hysteresis to reduce cache flush churn; size caps based on bounded profile budget; skip redraw for obsolete completion. Current cap remains at most 1400 pixels as in previous viewer; original PDF source and export unchanged. |
| DocumentPane | Per-pane PDF budget initialized from profile: 20 MiB Low Memory, 32 MiB adaptive constrained/Battery Saver, 48 MiB High Performance. |
| FloatingTools / ToolCenter / radial | Existing shallow overlay controls and scroll bounds kept; popup cleanup tightened. Category filtering reduces initial visible tool groups when a category is selected. |
| Library / images | Actual thumbnails generated through pre-existing asynchronous bounded cache; profile adjusts cache budget, with no change to source covers or images. |
| Autosave / undo | Existing ordered coalesced worker saving and bounded history reviewed; retained to avoid data loss. |

These are source-identified hypotheses and conservative changes, not confirmed physical-device bottlenecks. Real UI/RenderThread profiling, GC investigation, bitmap upload measurement and long-running stress tests still pending. In particular, committed raster cache rebuilds and the cost of processing a growing live textured stroke may need further work after tracing. No claim of reaching 5% jank.

## Historical evidence, baseline and targets

| Metric | Historical user screenshot | Fresh controlled 0.9.12 | 0.9.13 | Target |
|---|---:|---|---|---:|
| Total frames | 2624 | Not measured | Not measured | — |
| Janky frames | 996 (37.96%) | Not measured | Not measured | <5% |
| P50 | 14 ms | Not measured | Not measured | — |
| P90 | 77 ms | Not measured | Not measured | <20 ms |
| P95 | 150 ms | Not measured | Not measured | <33 ms |
| P99 | 350 ms | Not measured | Not measured | <50 ms |
| Slow draw commands | 470 | Not measured | Not measured | Reduce |
| Missed VSync | 356 | Not measured | Not measured | Reduce |
| Slow UI thread | 310 | Not measured | Not measured | Reduce |
| Slow bitmap uploads | 18 | Not measured | Not measured | Reduce |

No ADB-connected Android device or emulator was available. The historical screenshot must not be used as a controlled baseline. No frame-time or memory improvement claimed. The build does not change physical 1200×1920 / 280 density settings. ADB gfxinfo is not a direct end-to-end stylus latency measure.

## Controlled Windows benchmark procedure

1. On MatePad SE 11 while still running 0.9.12, make a workspace backup and use duplicated test notebooks/PDFs. Preserve 1200×1920 and density 280; compare recorded display and animation settings. Use the same orientation, refresh rate, profile, battery/thermal conditions and zoom.
2. Put the supplied benchmark-inkora.ps1 on the Windows PC with authorized ADB already installed. Open PowerShell in that folder and run:

   `powershell -ExecutionPolicy Bypass -File .\benchmark-inkora.ps1 -Version 0.9.12 -Scenario writing-5min -Trial 1`

   The script verifies installed version, records display and memory info, waits for user-controlled workload, resets gfxinfo, records summary, framestats, memory after and elapsed duration. It does not install, clear data or change system settings. If script execution is permitted normally, invoke directly instead of using the per-process execution-policy flag.
3. Repeat at least three times for each scenario with equivalent workload: library/navigation, 5/15/30-minute writing, textured pens, heavy erase/lasso, large PDF, zoom/pan, split, infinite canvas, pen studio, radial actions, overlays, lecture, recognition. Keep the raw directories.
4. Upgrade in-place to 0.9.13 (do not uninstall). Repeat using -Version 0.9.13, same scenarios and trial numbers. Compare medians and range across trials; report actual Jank %, percentiles, missed VSync, slow commands, UI thread and upload counters, PSS and memory growth. Capture crashes/ANRs separately. Do not use different document contents as equivalent.
5. Use Android System Trace/Perfetto on the device to correlate frame stalls with UI/RenderThread, GC and new trace sections. For stylus latency use hardware/high-speed video or suitable input-to-display measurement. Track thermal and refresh differences.

## Regression verification

43 existing JVM test entry points passed, including 6,000 radial geometry cases, 15 distinct brush profile signatures, 48,000 synthetic stylus sequences, eraser grid, PDF layout, split resizing/swapping, viewport, history, color, storage geometry, creative tools and lecture WAV recovery. Java compile, D8, AAPT2, zip alignment, v2/v3 signing verification passed. Same package/certificate, increasing versionCode are prerequisites for in-place upgrade; actual migration of personal data has not been run on device.

## Physical-device acceptance checklist

- Back up 0.9.12; verify fresh controlled baseline before upgrading.
- Install on existing app without removing data; open old notes, verify original strokes, images, PDF annotations, links, recordings, folders, palettes and preferences. Export and restore a duplicate workspace.
- On Home, Folders, Favorites, Trash, Study, Settings, document picker, imports, read-only preview and rotation/background/Back, verify no writing toolbar/radial/writing popup remains. Check the single create action and intended folder destination.
- Open notebook, PDF, infinite canvas and all split combinations; check current active writable pane, independent navigation, divider swap/resizing, maximize/restore, tab close and toolbar collapse/drag.
- Compare all brush types, especially graphite, charcoal, chalk and watercolor, with 0.9.12. Check old saved strokes retain their rendering and pressure/tilt/historical samples are intact.
- Verify radial activation/cancellation and no committed dot, stationary hold, handwriting movement, Draw & Hold, eraser, lasso, palm, eyedropper, zoom window.
- Test portrait, landscape, EN/AR RTL, Light/Dark/AMOLED/System, reduced/disabled motion, Tool Center category/search/favorites/pins, all prior study tools and settings.
- Run benchmarks above. Verify no crashes, ANRs, lost data, unexpected clipping or memory growth; compare visual fidelity on Huawei and Samsung.

## Remaining scope

This is a signed installable refinement build, not a claim that every redesign and performance target is complete. Full screen-level redesign of every legacy panel, expanded settings search, new page/folder animations and comprehensive physical toolbar visibility testing remain pending. Existing recognition/lecture limitations from 0.9.11 and 0.9.12 are unchanged. The supplied mockups were interpreted as visual direction; no fake screenshots or device benchmark values are supplied. Follow the checklist before using the release for important study documents.
