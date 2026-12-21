# Contributing to DivWigi

Start with the [design](docs/superpowers/specs/2026-12-22-divwigi-design.md) and [roadmap](ROADMAP.md). The Android build is still planned. For now, accessibility feedback, original layout proposals and launcher test scenarios are especially useful.

## Changes

1. Describe the user problem, device or launcher, expected behavior and proposed scope. For a design, include compact and wide examples and the origin of any assets.
2. Work on a focused branch. Keep credentials, personal data and local SDK paths out of commits. Use only assets you can distribute and document any required attribution.
3. For behavior changes, write a failing test, confirm why it fails, implement the smallest fix and rerun the suite. Keep existing preset IDs stable.
4. Include the test commands, results and any untested devices in the pull request. For UI changes, include before and after screenshots on light and dark wallpapers. Check large text and TalkBack.
5. Update the relevant docs. Contributions are accepted under the project's [MIT license](LICENSE).

Please keep reports of signing key exposure or private data out of public issues. Use private vulnerability reporting on GitHub when enabled.
