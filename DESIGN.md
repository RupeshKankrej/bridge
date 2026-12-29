---
name: Bridge
description: One calm, native look for the tablet and Mac apps, where colour means something.
colors:
  bridge-blue: "#0B57D0"
  bridge-blue-dark: "#A8C7FA"
  on-bridge-blue: "#FFFFFF"
  on-bridge-blue-dark: "#062E6F"
  mac-action-dark: "#2B6BDB"
  tonal-blue: "#D6E3FF"
  tonal-blue-dark: "#1B3F78"
  on-tonal-blue: "#0A2F70"
  on-tonal-blue-dark: "#D6E3FF"
  live-green: "#146C2E"
  live-green-dark: "#7FDA93"
  on-live-green: "#FFFFFF"
  on-live-green-dark: "#07381A"
  mac-accept: "#1B7A37"
  failure-red: "#B3261E"
  failure-red-dark: "#F2B8B5"
  on-failure-red: "#FFFFFF"
  on-failure-red-dark: "#601410"
  failure-tint: "#F9DEDC"
  failure-tint-dark: "#5C1A16"
  on-failure-tint: "#5C1511"
  on-failure-tint-dark: "#F9DEDC"
  ground: "#F4F6FA"
  ground-dark: "#101216"
  card: "#FFFFFF"
  card-dark: "#1B1E24"
  inactive: "#E3E7EF"
  inactive-dark: "#2B2F37"
  ink: "#1A1C20"
  ink-dark: "#E4E6EB"
  ink-quiet: "#4A4E58"
  ink-quiet-dark: "#BDC1CB"
  hairline: "#D5D9E2"
  hairline-dark: "#3A3F49"
typography:
  display:
    fontFamily: "monospace"
    fontSize: "57px"
    fontWeight: 400
    lineHeight: "64px"
  headline:
    fontFamily: "system-ui, sans-serif"
    fontSize: "28px"
    fontWeight: 400
    lineHeight: "36px"
  title-large:
    fontFamily: "system-ui, sans-serif"
    fontSize: "22px"
    fontWeight: 400
    lineHeight: "28px"
  title:
    fontFamily: "system-ui, sans-serif"
    fontSize: "16px"
    fontWeight: 500
    lineHeight: "24px"
  body:
    fontFamily: "system-ui, sans-serif"
    fontSize: "16px"
    fontWeight: 400
    lineHeight: "24px"
  body-small:
    fontFamily: "system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: "20px"
  label:
    fontFamily: "system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 500
    lineHeight: "20px"
  mac-code:
    fontFamily: "ui-monospace, monospace"
    fontSize: "32px"
    fontWeight: 600
rounded:
  tablet-card: "24px"
  tablet-tile: "20px"
  mac-card: "14px"
  mac-offer: "16px"
spacing:
  tablet-columns: "24px"
  tablet-card-padding: "24px"
  tablet-stack: "20px"
  tablet-tile-padding: "16px"
  tablet-tile-gap: "12px"
  mac-popover-padding: "16px"
  mac-stack: "12px"
  mac-card-padding: "12px"
components:
  tablet-card:
    backgroundColor: "{colors.card}"
    textColor: "{colors.ink}"
    rounded: "{rounded.tablet-card}"
    padding: "{spacing.tablet-card-padding}"
  tablet-card-dark:
    backgroundColor: "{colors.card-dark}"
    textColor: "{colors.ink-dark}"
    rounded: "{rounded.tablet-card}"
    padding: "{spacing.tablet-card-padding}"
  action-tile:
    backgroundColor: "{colors.tonal-blue}"
    textColor: "{colors.on-tonal-blue}"
    typography: "{typography.title}"
    rounded: "{rounded.tablet-tile}"
    padding: "{spacing.tablet-tile-padding}"
    height: "112px"
  action-tile-dark:
    backgroundColor: "{colors.tonal-blue-dark}"
    textColor: "{colors.on-tonal-blue-dark}"
  action-tile-disabled:
    backgroundColor: "{colors.inactive}"
    textColor: "{colors.ink-quiet}"
  failure-notice:
    backgroundColor: "{colors.failure-tint}"
    textColor: "{colors.on-failure-tint}"
    rounded: "{rounded.tablet-tile}"
    padding: "16px"
  mac-prominent-button:
    backgroundColor: "{colors.bridge-blue}"
    textColor: "{colors.on-bridge-blue}"
  mac-prominent-button-dark:
    backgroundColor: "{colors.mac-action-dark}"
    textColor: "{colors.on-bridge-blue}"
  mac-accept-button:
    backgroundColor: "{colors.mac-accept}"
    textColor: "{colors.on-live-green}"
  mac-decline-button:
    backgroundColor: "{colors.failure-red}"
    textColor: "{colors.on-failure-red}"
---

# Design System: Bridge

## Overview

**Creative North Star: "Connection first, then send"**

Bridge answers "am I connected?" first and "send this" second, on both devices. It is two native apps with one palette: Material 3 on the tablet, SwiftUI and standard macOS controls on the Mac. The look is deliberately standard, held to the polish of Google Quick Share on the tablet and Control Center on the Mac.

There is no decoration. Plain cards sit on a quiet ground, and strong colour is kept for actions and state.

**Key Characteristics:**
- One palette, two native apps, system fonts on each.
- Blue acts, green is live or finished, red has failed.
- Every state has words or an icon as well as a colour.
- Light and dark are equals. The theme follows the system, or can be set to Light or Dark in each app's Settings.

## Colors

Cool, quiet neutrals with one blue, plus a green and a red that only report state. Names ending in `-dark` are the dark theme's values.

The palette lives in two files, kept in step by hand: `apps/android/src/main/kotlin/dev/bridge/android/Theme.kt` and `apps/macos/Bridge/Theme.swift`. **Change both together**, then update this file.

### Primary
- **Bridge Blue** (#0B57D0 light, #A8C7FA dark): buttons, links, progress and send icons. Tablet button labels are white in light and #062E6F in dark.
- **Mac Action Blue** (#0B57D0 light, #2B6BDB dark): only behind the white labels of prominent Mac buttons, and the settings switch.
- **Tonal Blue** (#D6E3FF light, #1B3F78 dark): action tiles, badges, the selected rail item and notices that offer a fix. Content on it is #0A2F70 light, #D6E3FF dark.

### Secondary
- **Live Green** (#146C2E light, #7FDA93 dark): "Connected", a finished transfer, and Accept. The Mac's Accept button is #1B7A37 in both themes, behind a white label.

### Tertiary
- **Failure Red** (#B3261E light, #F2B8B5 dark): failed transfers and error text, and Decline. The Mac's Decline button is #B3261E in both themes.
- **Failure Tint** (#F9DEDC light, #5C1A16 dark): behind failure messages and a failed transfer's badge. Content on it is #5C1511 light, #F9DEDC dark.

### Neutral
- **Ground** (#F4F6FA light, #101216 dark): the tablet's background. The Mac uses the popover's own material.
- **Card** (#FFFFFF light, #1B1E24 dark): tablet cards. Mac cards are white at 75% in light and 8% in dark, so the material shows through.
- **Inactive** (#E3E7EF light, #2B2F37 dark): disabled tiles, the offline badge and the trackpad surface.
- **Ink** (#1A1C20 light, #E4E6EB dark) and **Quiet Ink** (#4A4E58 light, #BDC1CB dark): main and supporting text on the tablet. The Mac uses the system's primary text colour with Quiet Ink (`Palette.quiet`) for supporting text on the popover, because the system's secondary grey is too faint on cards in light mode.
- **Hairline** (#D5D9E2 light, #3A3F49 dark): dividers between transfers on the tablet.

### Named Rules

**The Three Meanings Rule.** Blue is for actions. Green is only for a live connection or something finished. Red is only for failure. The one exception is the offer prompt, where Accept is green and Decline is red.

**The Say It Too Rule.** State always has an icon or words as well as colour. If a screen stops making sense in greyscale, it is wrong.

**The White Label Rule.** On the Mac, `action` goes behind white labels and `accent` colours text, icons and progress. They are separate because macOS always draws prominent button labels white, and the dark theme's pale accent would make them unreadable.

**The Fixed Green Rule.** Wallpaper colours are an option on the tablet (Android 12 and later), off by default. When on, they replace the whole scheme except green, because wallpaper schemes have no green role.

## Typography

**Display / Body Font:** the system font on each device.
**Label/Mono Font:** the system monospace, for pairing codes and crash logs.

Sizes follow each platform's text styles, so they respect the system font size on the tablet. The frontmatter gives the tablet's Material 3 defaults, where 1px stands for 1sp.

### Hierarchy
- **Display** (400, 57/64, monospace): the pairing code on the tablet. The Mac's is 32pt semibold monospace.
- **Headline** (400, 28/36): the screen title. The Mac popover's title is `.title2` semibold.
- **Title Large** (400, 22/28): the connected device's name. `.headline` on the Mac.
- **Title** (500, 16/24): card headings, file names and action tiles. Mac headings use `.headline`; file names are medium-weight body.
- **Body** (400, 16/24): messages and status. The Mac uses the default body style.
- **Body Small** (400, 14/20): transfer details, link quality and error text. `.callout` on the Mac.
- **Label** (500, 14/20): buttons and the Send screen's type tiles.

Long file names are cut in the middle, so the ending stays visible.

## Layout

**Tablet:** a navigation rail (Home, Send, Settings) beside a scrolling page, at most 1240dp wide with 24dp side and 16dp top and bottom padding. With 840dp or more of content width there are two equal columns 24dp apart; below that they stack in the same order. Blocks are 20dp apart and tiles 12dp apart. Cards have 24dp padding. Pages without columns stop at 840dp.

Home order: connection, three action tiles, media controls, with recent transfers in the second column.

**Mac:** a 360pt popover with 16pt padding and 12pt between blocks. Cards have 12pt padding. Order: device card, Send files, recent transfers, footer links. Settings is a separate window of native grouped forms, at least 520 by 480pt.

## Elevation & Depth

Flat. Cards stand out by tone, not shadow: one step lighter than the ground on the tablet, a translucent white on the Mac. The only shadow is the system one under the Mac's floating offer card, which sits on regular material above other windows.

## Shapes

Rounded groups, with radii that fit each platform. On the tablet, cards are 24dp and tiles and notices 20dp. On the Mac, cards and banners are 14pt and the floating offer card is 16pt, all with continuous corners. Badges are full circles. Buttons, switches, fields and dialogs keep the platform's own shapes.

## Components

Use the platform's own component first; the shared pieces below live in the two theme files and the screens that use them. Pressed, focused and hover states are the platform's own.

### Buttons
- **Tablet:** Material filled for the main action, tonal or outlined for secondary ones, text for Clear and Cancel.
- **Mac:** one prominent button at a time in the popover, tinted `action`: "Pair a device…" before pairing, "Send files…" after. The rest are bordered or borderless.
- **Offer prompt:** Accept in green and Decline in red, both filled.

### Action Tiles
Big, friendly targets on the tablet. Tonal Blue, 20dp corners, 28dp icon. Home tiles are at least 112dp tall with the label at the bottom left; Send's type tiles are centred. Tiles that need a connection are disabled while offline: Inactive fill, Quiet Ink at 70%.

### Cards
`Panel` and `TitledPanel` on the tablet, `Card` on the Mac. A heading goes inside a `TitledPanel` so side-by-side cards start level. `Section` puts its heading above a card of rows.

### Setting Rows
`SettingRow` on the tablet: icon, title, optional summary, then a switch, chevron or button. The whole row is tappable when it does something. The Mac uses native form rows.

### Badges
An icon on a tinted disc that leads devices and transfers. Tonal Blue normally, Inactive for an offline device, Failure Tint for a failed transfer. The device badge is 56dp on the tablet and 40pt on the Mac; transfer badges are 40dp and 32pt.

### Connection Card
The first thing on both home views once paired: badge, device name, then a green tick with "Connected", or quiet text saying "Offline" and what happens next. Link quality sits at the end in words and milliseconds; the Mac adds the tablet's battery.

### Transfer Rows
Badge with an up or down arrow, file name, then who, status and size in words. Running transfers show a progress bar and Cancel, finished ones a green tick, failed ones a red mark with the reason below.

### Notices
Failures use Failure Tint with a warning icon (`Notice` on the tablet, `Banner` on the Mac). On the tablet, a notice with a fix button is a request, so it is a plain card with an info badge.

### Navigation
A Material navigation rail with icon and label on the tablet; sub-screens have a back arrow. On the Mac, a gear button and footer links open the settings window, which has General and Diagnostics tabs.

### Inputs
Material outlined fields with a label on the tablet. Theme choice is a segmented control on both.

## Do's and Don'ts

### Do:
- **Do** put connection state first and sending second on both home views.
- **Do** change `Theme.kt` and `Theme.swift` together when a shared colour changes.
- **Do** pair every state colour with an icon or words.
- **Do** say what failed and, where there is one, how to fix it.
- **Do** set every Material colour role a component uses; unset ones fall back to Material's default purple.
- **Do** check light, dark and wallpaper colours when you add something to the tablet.

### Don't:
- **Don't** use green or red for decoration, emphasis or categories.
- **Don't** use `accent` behind a white label on the Mac; use `action`.
- **Don't** add custom fonts or restyle native controls beyond tint.
- **Don't** add shadows to cards; use the card tone.
- **Don't** add a second prominent button beside the main one in the Mac popover, except Accept and Decline on an offer.
