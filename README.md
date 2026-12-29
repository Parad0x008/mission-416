![Mission 416 — offline Android tracker with an illustrated widget](docs/mission.svg)

[![Android APK](https://github.com/Parad0x008/mission-416/actions/workflows/android.yml/badge.svg)](https://github.com/Parad0x008/mission-416/actions/workflows/android.yml) · **Android 8.0+** · [Download the latest release](https://github.com/Parad0x008/mission-416/releases/latest) · [Build history](https://github.com/Parad0x008/mission-416/actions)

Mission 416 turns a printed number challenge into a scrollable home screen widget. Tap any number to cross it out. The header shows how many numbers you’ve completed and how much they add up to. Tap again to undo.

The app and widget share one local record. The grid follows the original paper sequence, even when you resize it or rotate your phone. Finish all **416 numbers** and the sum reaches **86,736**.

## Get started

1. Download the release APK on your phone and open it. For upgrades, choose **Update** to retain your progress.
2. Open **Mission 416** once. Long-press an empty area on the home screen and choose **Widgets → Mission 416**.
3. Drag the widget into place. Resize it to fit a spare page or keep it compact. The columns adjust automatically.
4. Scroll and tap cells directly, or tap the header to open the app. Both views follow the system light or dark theme.

### Tap the header for tools

| To do this | Choose |
| --- | --- |
| Jump to a number or label | **Find**, then **Prev** or **Next** for duplicates |
| Pick unmarked cells for an amount | **Smart Sum**, choose a strategy, then review and confirm |
| See a seven-day chart, streaks, estimates and dates | **Statistics** or tap the progress bar |
| Change colour, units, count vs amount, deadline, cell size, haptics or daily reminder | **Settings** |
| Undo the last change, filter, sort, pick a random cell, lock or mark several | **More** |
| Edit, reorder, archive, restore, duplicate, reset or delete | **Manage** |
| Save a PDF or CSV, share a PNG, back up or restore | **Export** |

Smart Sum considers each cell once. The app shows the amount left if an exact match is unavailable. Large searches use a bounded approximation, identified in the confirmation dialog. No marks change until you confirm.

The app and widget timestamp new marks locally. Unmarking removes the timestamp. Undo restores the last change, including dates. Older marks display as undated and do not count toward daily statistics. Pace uses the past seven days and includes today when calculating time left.

### Custom grids and printing

Tap the app header and choose **New grid**. Choose Numbers, Savings, Days, Calendar, Chapters, Text tasks, Countdown, Percentage, Repeated amount or Alphabet. For Numbers, enter a range such as `1-100` in ascending or shuffled order, or paste a list. Enter positive whole numbers up to 2,147,483,647. Ranges generate cells on demand. Pasted lists and saved marks use device memory. Repeated numbers are tracked independently.

Use **Manage → Edit grid** to rename a custom grid or change its numbers. Matching marks carry over, and you can cancel if an edit would remove marks. **Delete** requires confirmation and returns linked widgets to Mission 416. The original grid is protected.

Swipe left or right to switch grids, or use **Switch grid**. Add **Mission 416 - Choose grid** from the home screen to pin a specific grid. The standard widget stays on the original mission. Wide headers show the remaining sum and cell count.

Under **Export**, choose **Blank PDF** or **Progress PDF** in the app to save a printable portrait sheet offline. For more than 100 pages, select a part to export. [Download the original 16 × 26 grid](docs/Mission416-A4.pdf).

### Keep your progress

No account, analytics, or internet permission. Progress stays in the app’s local storage. Before switching phones or uninstalling, choose **Export → Backup all grids** and keep the JSON file somewhere safe. Restoring it replaces the original mission and adds custom grids as copies. The older single-grid text format stores numbers and selections only.

Daily reminders are off by default. The app uses notification permission for optional reminders and receives reboot events to reschedule them. Android may delay reminders to conserve battery. The app only shares a progress image when you select a destination in the Android share sheet.

## Builds

| Channel | Where to get it | Installation |
| --- | --- | --- |
| Stable | [Releases](https://github.com/Parad0x008/mission-416/releases) | Signed locally with the original key. Updates Mission 416 in place. |
| Preview | [Actions](https://github.com/Parad0x008/mission-416/actions/workflows/android.yml) → successful run → Artifacts | Extract the ZIP and install the APK alongside stable. Each hosted build uses a fresh preview key. Remove an older **Preview** before installing another. |

Every push runs the [Android workflow](.github/workflows/android.yml). It checks the exact sequence, uniqueness, count, sum and undo behavior, compiles the APK, verifies its signature and checks for unexpected permissions. Artifacts remain available for 30 days, subject to repository settings.

## Build locally

Use JDK 17, PowerShell 7.3+, Android SDK Platform 35 and Build Tools 35.0.0. Set `JAVA_HOME` and `ANDROID_HOME` to their installation directories.

```powershell
pwsh -File ./build.ps1 -Preview
```

The output is `Mission416-preview.apk`. The [build script](build.ps1) invokes the Android SDK directly. No Gradle project or third-party runtime library is required.

For a stable release, update the version in [AndroidManifest.xml](AndroidManifest.xml) and run `pwsh -File ./build.ps1` on the original signing machine. Keep the keystore and password outside version control.

## Project guide

| File | Responsibility |
| --- | --- |
| [Progress.java](src/Progress.java) | Original number order and storage access |
| [Board.java](src/Board.java) | Independent selections, totals and grid definitions |
| [Sheet.java](src/Sheet.java) | Printable A4 export |
| [Main.java](src/Main.java) | App grid, backup, restore and reset |
| [Widget.java](src/Widget.java) and [Cells.java](src/Cells.java) | Widget updates, cell rendering and compatibility with older Android versions |
| [Resources](res/) | Layouts, X marks and theme colors |
| [Regression tests](tests/ProgressTest.java) | Checks against the original sequence and known selections |

## Roadmap

Additional widget styles are planned for a future version, including a compact summary, a quick-action widget and a multi-grid dashboard.

## Release notes

**v1.4** adds progress bars, Smart Sum, search, filters, history, pace, grid types, colour settings and the tools above. The [manual emulator check](.github/workflows/device.yml) runs separately from the standard push build.

**v1.3** adds editing and deletion for custom grids, larger ranges, an icon menu and animated swipes.

**v1.2** adds custom grids, pinned widgets, remaining totals, printable PDFs and R8 minification.

**v1.1** fixes the widget header refresh. For grids up to 416 cells on Android 12 and newer, the header and grid now arrive together in one update.


