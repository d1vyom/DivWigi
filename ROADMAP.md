# DivWigi roadmap

Only planning and repository setup are complete. Versions below are targets. Each milestone depends on the previous release meeting its checks. No feature will require payment.

| Target | User outcome | Ready when |
| --- | --- | --- |
| 0.1.0-alpha.1 | Place a working clock from the dark gallery | Both launcher paths work, two clocks keep separate styles and a reboot preserves them |
| 0.1.0 | Choose among 15 offline designs and download a signed APK | All [first-build tasks](docs/superpowers/plans/2026-12-22-divwigi-v0.1.md) and [release checks](docs/RELEASING.md) pass |
| 0.2 | Add weather, music controls and photos | Manual city selection works without GPS, stale weather is labeled, media access is optional and revoked photo access has a recovery action |
| 0.3 | Add local notes, checklists, shortcuts and steps | Edits survive restart, missing apps are handled and step tracking can be declined or disabled |
| 0.4–0.9 | Expand collections, favorites and matching wallpapers | Every pack passes resize, accessibility and upgrade tests. Record artwork origins and licenses |
| 1.0 | Browse 100+ distinct layouts and find designs quickly | Search, favorites, backup and migration are tested. Color variants do not count |
| 1.1 | Duplicate a preset and edit its components | Original survives editing. Undo, reset, save and both size previews work offline |
| 1.2 | Build layouts from text, date, time, battery and shape elements | Grid snapping, alignment and bounds checks prevent broken exports. Existing widgets survive schema upgrades |
| 1.3+ | Exchange layouts as versioned data files | Import previews validate version, size, supported elements and permissions. Reject executable content and remote references |

## Decisions before expanding

- **Services** · Review weather provider terms, attribution, quotas, caching and data use before adding networking. Keep offline widgets independent.
- **Privacy** · Ask only when a person enables a feature. Explain what it reads and how to revoke access. Publish updated privacy notes before each permission change.
- **Editor** · Start with copies of presets. Ship free placement only after compact and wide layouts can render the same saved document safely.
- **Long term** · Consider a community collection of 400+ designs, additional languages and lock screen layouts where supported. Validate demand, licensing and device support before scheduling these.
