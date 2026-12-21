# DivWigi

A collection of glass-style home screen widgets for Android. Choose a design, adjust its tint and transparency, then place it on your home screen.

**Pre-development · v0.1.0 planned · Android 8.0+ target · [MIT](LICENSE)**

This repository currently contains the design and implementation plan. There is no installable APK or Gradle project yet.

[First build](docs/superpowers/plans/2026-12-22-divwigi-v0.1.md) · [Design](docs/superpowers/specs/2026-12-22-divwigi-design.md) · [Roadmap](ROADMAP.md) · [Contributing](CONTRIBUTING.md)

## The first collection

| Family | Five planned designs |
| --- | --- |
| Clock | Centered, stacked, date below, weekday beside, date above |
| Calendar | Day tile, week strip, month grid, weekday and date, month progress |
| Battery | Ring, bar, segments, vertical cell, charging status |

The gallery will use a dark canvas, generous spacing and full-size previews. Each widget will have independent tint, opacity and corner controls. The glass effect uses translucent surfaces and highlights so it can work without reading your wallpaper.

The first build is designed to run offline without an account, ads, analytics, subscriptions, paid designs or companion apps. Calendar widgets use local dates. Battery readings are snapshots and may lag while Android limits background work.

## Getting the app

Once the first public release is available, open **Releases** in this repository and download **DivWigi.apk** under Assets. The source archives are for developers. Check the published SHA-256 digest before installing. Android may ask you to allow installs from the app that opened the APK.

Open DivWigi, pick a design and tap **Add to Home Screen**. If your launcher lacks that shortcut, long-press the home screen and choose **Widgets → DivWigi**. Placement and resizing depend on your launcher.

For updates, install the newer official APK over the existing app to retain settings. The initial release plan uses manual updates.

## Development

The planned stack is Kotlin, Compose, Android RemoteViews and Preferences DataStore. Start with the [build plan](docs/superpowers/plans/2026-12-22-divwigi-v0.1.md) for the test sequence and the [release checklist](docs/RELEASING.md) for signing and distribution. Build instructions will accompany the Gradle wrapper.

Original contributions are welcome under the [MIT license](LICENSE).
