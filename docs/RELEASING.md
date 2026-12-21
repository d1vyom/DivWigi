# Publishing a DivWigi APK

This checklist describes the intended release process. There is no signing key or automated release configured in this repository.

## Before the first release

- [ ] Confirm ownership of the public repository and final application ID. Review [Android developer verification](https://developer.android.com/developer-verification) for the target regions and distribution method.
- [ ] Generate a dedicated release key outside the checkout. Keep an encrypted offline backup and test recovery. Record the public certificate SHA-256 fingerprint. Keep the private key and passwords out of Git, build logs and pull request workflows.
- [ ] Start with local signing. Only automate signing later in a protected release environment. Pull requests run unprivileged tests and debug builds.

## For every version

- [ ] Review the exact commit, permissions, dependency changes and bundled asset licenses. Bump versionCode monotonically and match versionName to the intended tag without the leading v.
- [ ] From a clean checkout run `./gradlew clean testDebugUnitTest lintDebug assembleDebug connectedDebugAndroidTest`. Use `.\gradlew.bat` on Windows. Record device, Android version, launcher and results.
- [ ] Exercise API 26, latest stable emulator and a physical phone. Check all 15 designs, both widths, large type, accessibility, wallpaper contrast, offline behavior, time changes, reboots, removal, canceled pinning and independent copies.
- [ ] Build `./gradlew assembleRelease` with private local signing configured. Copy the signed output to a separate staging directory as `DivWigi.apk`. Verify using Android SDK Build Tools `apksigner verify --verbose --print-certs DivWigi.apk`. Compare the signer to the saved fingerprint. Stop on mismatch.
- [ ] Install on a clean device and test `adb install -r DivWigi.apk` over the previous signed build when available. Verify settings and placed widgets survive. For the first public release, use a signed prerelease for this rehearsal.
- [ ] Compute SHA-256 on the final bytes with `Get-FileHash .\DivWigi.apk -Algorithm SHA256`. Publish the digest in the notes and as `DivWigi.apk.sha256` in standard two-space checksum format.
- [ ] Draft a [GitHub release](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository) for the tested commit with tag `vX.Y.Z`. Attach both files. Include supported Android versions, changes, known limitations, install steps and signer fingerprint. Mark alpha builds as prereleases.
- [ ] After approval, publish and download the public asset. Verify its hash and signature again and update the README status and download link.

If a release is broken, flag the affected version and publish a corrected build with a higher versionCode. Never replace an existing asset silently or advise uninstalling without explaining data loss.
