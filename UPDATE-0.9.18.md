# INKORA 0.9.18 — Immersive Canvas

Upgrade base: INKORA 0.9.17.1. Native Android package com.inkora.app, versionCode 38, min SDK 26, target SDK 36. The release was built as an aligned **unsigned APK**; see Signing below before installation.

## Canvas-first editor

- The editor's weighted root contains the document workspace only. The previous permanent filename row, footer and inactive tool row are not attached to the writing layout. Split panes no longer reserve a title/header strip.
- A top-right floating six-action pill provides undo, redo, audio, split view, documents and more. The library and all existing options are available through the overflow.
- The root's existing Android system-bar/cutout inset handling is retained. Floating positions are calculated from measured workspace/pane bounds rather than raw screen dimensions.
- Overlay visibility, expansion, clipping, position and focus transitions do not alter document layout parameters. Existing fitted viewport state remains unchanged when restoring a previously viewed notebook or resizing/rotating panes; a new document is fitted on initial display. Deliberate Fit remains available.
- Open document sessions still use the existing tab ID registry and local document persistence. Document Switcher offers real PDF/notebook thumbnail previews through the existing bounded thumbnail cache, names, type, page count, active indicator, close, and opening another document. Long-press moves a document earlier, preserving the prior tab ordering action.
- A two-second floating filename indicator appears when opening or switching documents if enabled.

## Smart Lock and navigation

- The collapsed navigation is a 48 dp padlock. Closed lock and accent surface indicate movement locked; open lock with neutral tint indicates unlocked.
- Tap expands the page/zoom navigation capsule. Hold for the system long-press timeout and release to toggle the lock without expanding. Drag beyond the touch-slop threshold moves the control instead. Committing a hold on release prevents a subsequent drag from also toggling the lock.
- The expanded pill includes previous, page and zoom status, fit/view options, movement lock, page thumbnails, next and collapse. On narrow displays the inner row scrolls horizontally while collapse remains accessible. Drag the page/zoom status to reposition.
- Placement uses bounded normalized coordinates, edge snapping and obstacle avoidance. Positions persist when enabled; reset/default corners are configurable. The active pane's viewport determines the lock state.
- Movement lock blocks panning, scrolling and pinch zoom without restricting ink or explicit page navigation. Explicit Fit is also allowed as a deliberate command. Editing a visible adjacent page re-anchors the page-relative coordinate system without shifting its screen-space pixels.
- Existing full-lock and custom advanced lock settings are retained; unlocking a legacy full lock clears its old full mask. Advanced custom rotation/page flags can still be configured.
- A stylus stroke starting on the canvas collapses the expanded navigation when enabled and dismisses unpinned temporary controls without modifying the active stroke or viewport.
- Page thumbnails are now an independent floating panel, with actual PDF page previews generated on the existing bounded thumbnail worker.

## Palm protection, pen toolbar and focus

- Activity-level input routing classifies tool type, pointer identity, active pen, hover time, contact size and platform-reported palm tool type. It guards the actual editor overlay hit regions instead of globally disabling finger interaction.
- When pen and extra fingers share an event stream, pen samples are forwarded independently using public MotionEvent APIs, preserving pointer properties, pressure, tilt and historical samples. A pen joining an existing finger gesture cancels the preceding gesture before forwarding the pen down.
- Anchored popups and editor dialogs receive separate touch protection. On API 29+ anchored popups are non-touch-modal; simple menus also support older versions without a focus trap. Device contact-size/hover availability varies, so hardware testing and calibration remain necessary.
- The writing toolbar remains movable, collapsible and independent from the canvas; an optional horizontal floating layout keeps all existing controls scrollable. The Clipboard Side Dock adapts beside or above/below the writing bar when room is available.
- Focus Mode hides surface overlays without removing or remeasuring the document workspace. Use Android Back to restore, or enable the deliberate hold-to-restore control. Audio recording is not stopped merely by hiding its control.
- Settings > Immersive Canvas includes auto-collapse, four default positions, position persistence, palm sensitivity, temporary title, haptics, focus restore behavior, handedness, horizontal pen toolbar and position reset.

## Preservation

Earlier notebook/PDF storage, existing image and text object persistence, intelligent highlighter, handwriting engine, Smart Gestures, Smart Word Eraser, true PDF extraction, offline OCR, Side Dock and other tools remain in the same project. No destructive database migration or package identity change was introduced.

## Signing — required to install over the existing app

The earlier ephemeral workspace containing the development signing keystore was pruned. The verified source archive and prior engineering checkpoint were recovered, but neither contains that private key. The previous APK certificate is public and cannot recreate it.

The aligned unsigned package is provided separately as INKORA-0.9.18-unsigned.apk. It is not an installable Android update until signed. No incompatible replacement key was generated. To produce INKORA-0.9.18.apk, sign using the original private keystore and alias (the previous alias was inkora-dev):

    apksigner sign --ks /path/to/original-keystore.jks --ks-key-alias inkora-dev --out INKORA-0.9.18.apk INKORA-0.9.18-unsigned.apk
    apksigner verify --print-certs INKORA-0.9.18.apk

Expected previous signing certificate SHA-256:

    bec506f138526b29a0fc29197d52dda25c8b24c45e86156682a86af2b28616de

Only install over the previous release after that fingerprint matches. Do not uninstall the existing app or clear its data.

## Verification boundary

Source-level and JVM tests were performed; an Android device/emulator was not connected. The exact visual match, real stylus/palm interactions, app upgrade, Split View behavior and extended-device performance require device acceptance. In especially narrow windows controls scroll or move away from their preferred positions; no absolute guarantee of nonoverlap is possible when several large temporary panels exceed the available screen.
