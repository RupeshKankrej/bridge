# Product

<!-- impeccable:product-schema 1 -->

## Platform

adaptive

## Users
One owner with a MacBook and a 13-inch Android tablet (OnePlus Pad 3) on the same Wi-Fi, both within reach on a desk or
sofa. They open Bridge briefly, many times a day. On the tablet the most common jobs are sending files or the clipboard to
the Mac and checking that the connection is alive; trackpad and media controls come after those.

## Product Purpose
Gives a Mac and an Android tablet Continuity-style features: shared clipboard, files, notifications, remote input, media
keys. It succeeds when it works silently in the background and, when opened, answers "am I connected?" at a glance.

## Positioning
The two devices talk directly over the local network, end-to-end encrypted. No cloud, no account, no relay, no telemetry.
File sharing is compatible with any LocalSend client.

## Operating Context
- Tablet: a full-screen app in landscape or portrait, a share-sheet target, quick-settings tiles and a foreground service.
- Mac: a menu-bar icon with a popover, a small settings window, a floating Accept / Decline card, drag-and-drop on the icon.

## Capabilities and Constraints
- `docs/spec.md` is the source of truth for behaviour; decisions are in `docs/adr/`.
- Minimum macOS 14 and Android 10 (minSdk 29). No new dependency without asking the owner.
- Media controls are play/pause, next, previous and volume; the Mac can't report what is playing.
- AirDrop is plumbing only and hidden on tablets without Wi-Fi Aware. Screen mirroring is not built yet.
- The Mac waits for the tablet to dial; it never dials itself.
- Follows the system light or dark setting, with a manual Light / Dark / System choice.

## Brand Commitments
- Name: Bridge. App icon: a white arch bridge on blue (`tools/icon/render-mac-icon.swift`).
- Both apps share Bridge's own colours. Wallpaper colours are an option on the tablet, off by default.

## Evidence on Hand
No users, reviews or benchmarks to quote. Sample device and file names in previews are synthetic.

## Product Principles
1. Connection state and sending come first; everything else follows.
2. Every failure names its cause and, where there is one, the fix.
3. Feel native on each platform while being recognisably the same product.
4. Never claim something the apps can't do yet.

## Accessibility & Inclusion
Readable contrast in both themes, existing accessibility labels kept, state never shown by colour alone, system font size
and reduced-motion settings respected.
