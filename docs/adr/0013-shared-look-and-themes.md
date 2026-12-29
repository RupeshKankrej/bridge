# ADR 0013 — One look for both apps, light and dark, own colours by default

**Status:** accepted · 2026-12-29 · changes ADR 0012's dynamic colour

## Context
After ADR 0012 the tablet took its colours from the wallpaper and the Mac from its accent colour, so the two apps didn't look
related. Both followed the system's dark mode, with no way to choose a theme in Bridge. The tablet used one 840 dp column.

## Decision
- One palette for both apps: `Theme.kt` on Android, `Theme.swift` on the Mac. The lists are kept in step by hand; `core` has no
  UI, so the colours don't belong there. Blue is for actions, green only for a live connection, a finished transfer or Accept,
  red only for failures and Decline. The rules are in `DESIGN.md`.
- Wallpaper colours (Android 12+) become a switch on the tablet, off by default. Green stays fixed under it, because
  wallpaper schemes have no green role.
- Theme: System (default) / Light / Dark, in both apps' settings, stored per device and never sent to the peer. Android 12+
  is also told through `UiModeManager.setApplicationNightMode`, so the window drawn before Compose starts matches. The Mac
  sets `NSApp.appearance`; the popover gets it explicitly, because by default it copies the menu bar's appearance.
- Tablet: two columns where there is room (landscape), one otherwise. No window-size dependency: `BoxWithConstraints`.
- Transfers lead with the file name instead of the device name; a list of several files opens on tap, as before.

## Consequences
- A colour change means editing two files.
- Changing the theme on Android 12+ recreates the activity; the open tab and sub-screen are saved.
