# DivWigi • Android design specification

DivWigi lets someone choose a polished widget, see how it will look, and place it on their home screen in under a minute. The first version works offline. Every design and editing feature stays free, open source, ad-free and available without an account. Distribution is a signed APK on GitHub Releases.

## Approaches

| Approach | Benefit | Cost |
| --- | --- | --- |
| A · Curated collection | Fastest path to coherent designs | Users stay within presets |
| B · Start with an editor | Creative freedom immediately | Layout tools and validation delay the first usable widgets |
| C · Collection, then editor | Useful first release and room to grow | Stable preset IDs and migration tests from day one |

The owner selected C. Keep built-in designs immutable. The future editor will save user copies so a catalog update cannot overwrite a customization. Defer a general layout language until the editor milestone.

## First build · 0.1.0

One native Kotlin app, application ID `io.github.d1vyom.divwigi`, Android 8.0+ (API 26). Use Compose for the gallery and configuration, XML RemoteViews for launcher layouts and previews, and Preferences DataStore for per-widget settings. Direct RemoteViews give access to TextClock and allow the same layout to render in both places. Reconsider Glance if it reduces future layout code. No network, telemetry, ads, accounts, runtime permissions or persistent background service. Disable cloud backup of widget IDs.

| Family | Stable IDs in order | Layouts in the same order |
| --- | --- | --- |
| Clock | c1–c5 | Centered time, stacked hours and minutes, time with date below, time beside weekday, date above oversized time |
| Calendar | d1–d5 | Day tile, week strip, month grid, weekday beside date, day with month progress |
| Battery | b1–b5 | Ring, horizontal bar, segmented gauge, vertical cell, percentage with charging status |

These are 15 distinct compositions. Tints and sizes do not count. Calendar uses local dates only. Week start follows locale. Show today clearly and support six-week months. Clock follows device time format. Battery shows a recent snapshot with charging state, an em dash if unavailable, and tap to refresh via its control. Never invent a percentage.

## Gallery and placement

- Launch straight into **Widgets**. Use a scrollable filter row (All, Clock, Calendar, Battery) and a two-column preview grid, collapsing to one column when space or font size requires it. Each preview has a name and footprint. Retain filter and scroll position on back.
- Selecting a design opens a full-width preview and controls for tint (Frost, Sky, Mint), surface opacity (40–90% in 5% steps, default 70%) and corners (16, 24 or 32 dp). Defaults are Frost and 24 dp. Cancel discards edits.
- **Add to Home Screen** requests launcher confirmation. Carry the draft via a unique request token and bind it only to the ID returned on success. Handle cancellation without claiming success. Expire orphan drafts after 24 hours. If pinning is unavailable, explain long-press → Widgets → DivWigi and offer the same design in configuration.
- If confirmation never arrives, keep the draft editable and offer retry with a reminder to check the home screen first. Each retry gets its own token. A delayed successful callback binds only its own instance. An expired token opens with safe family defaults and allows editing.
- Expose one resizable launcher entry per family. Label preview sizes as preferred. Picker placement starts in a family-specific configuration screen. Return canceled until saved. On save, update that ID and return success. Tapping an existing widget opens its settings. Keep battery refresh separate. Remove settings on deletion and remap restored IDs when provided.
- Target compact 2 × 2 and wide 4 × 2 cells. Choose layout from actual available dp, switching at 250 dp width. Below 130 dp height or width, show only the essential value. Preserve selected style on resize. Launcher controls final size and placement.

## Visual direction

Use an iOS-inspired dark interface with original artwork, Android navigation and system type. Canvas #0B0C10, surface #181A20, headings #F6F7FB, secondary #B1B6C4, action #A9C8FF. Use 20 dp screen margins, 12 dp gaps, 30 sp title, 16 sp body and 13 sp labels. Keep one primary action per screen. No persistent bottom bar, promotional banners or ornamental gradients.

Glass comes from a translucent graphite fill, a fine light edge and a subtle top highlight. Use a local dark backing behind text for bright wallpapers. No dependency on live blur or wallpaper access. Aim for 4.5:1 normal text contrast, 48 dp controls, meaningful TalkBack labels and non-color indicators. Test light, dark and busy wallpapers, RTL and 200% text. Prefer removing secondary detail over clipping the main value.

## Data and lifecycle

Store schema version 1, stable preset ID, tint, opacity and radius per widget ID. Missing or invalid values fall back to family defaults. Re-render on add, edit, resize, system update, reboot and relevant date, time zone and locale changes. Use system TextClock for live time and a shared best-effort 30-minute widget refresh for calendar and battery. Doze can delay snapshots. No exact alarms or polling loop. Refresh on app open. Do not retain deleted IDs.

## Shipping criteria

Run local unit tests, Android lint, debug assembly and connected tests. Exercise API 26 and the latest stable Android emulator, plus a physical launcher before public release. Check pin rejection, two independent copies, resizing, removal, restart and upgrade without data loss. Publish only after signature verification and clean install. Keep signing credentials outside source control. See [release checks](../../RELEASING.md).

Weather, media, photos, health, lock screen support and user-authored layouts are outside v0.1. See the [roadmap](../../../ROADMAP.md). Dependency patch versions, internal class boundaries and artwork details are implementation choices.
