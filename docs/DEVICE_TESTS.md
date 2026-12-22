# DivWigi device checks

Record the candidate commit, APK digest, API level, phone or emulator, launcher version, display scale and locale for each run. Record **pass**, **fail** or **blocked** with evidence for each row. A skipped check stays open.

Use an API 26 emulator, a current stable Android emulator and a physical Android phone. Use a test profile with no private photos or notifications in screenshots. Keep the alpha installed on one test profile for the update rehearsal.

| Check | Exercise | Expected result |
| --- | --- | --- |
| First run | Start offline with no permissions granted | Gallery opens, no account prompt, no empty previews |
| Placement | Select a design, choose Mint and 40%, then add it | Confirmation is handled by the launcher. The placed widget matches the selection |
| Cancellation | Dismiss the launcher prompt. Return to the app | Draft remains editable, no false success message |
| Manual placement | Long press home, select Widgets, choose a DivWigi family, cancel, then repeat and save | Cancel leaves no configured widget. Save binds the chosen design |
| Isolation | Place a second copy of the same family. Edit it and remove the first | Remaining copy keeps its own style |
| Resizing | Resize from compact to wide and back. Try the smallest available footprint | Main value remains legible, no clipping or lost settings |
| Accessibility | Enable TalkBack and 200% text. Navigate all controls, including Back | Controls announce names and current selection. Primary action stays reachable |
| Contrast | Repeat with light, dark and patterned wallpaper and both opacity limits | Text remains legible. Selected controls have a visible cue beyond color |
| Time | Change between 12-hour and 24-hour time. Cross midnight by switching timezone on a test emulator | Current local time and day are correct after refresh |
| Calendar | Compare a six-row month, a leap day, UK and US locales, and an RTL locale | Today and weekday columns agree with the system calendar |
| Battery | Connect and disconnect power. Tap refresh and then tap edit | Refresh updates level and charging state. Edit opens only the selected widget |
| Recovery | Reboot, unlock and reopen the gallery offline | All placed widgets recover their settings |
| Upgrade | Install the next build over the matching signed alpha without clearing storage | Existing widget IDs still point to the same family, layout and style |

For the clock alpha, omit calendar and battery rows. Before v0.1, repeat placement and resize for each of the 15 designs. Record any launcher-specific size or placement restrictions in release notes. Restore test device settings after the run.
