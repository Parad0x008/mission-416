![Mission 416 — offline Android tracker with an illustrated widget](docs/mission.svg)

[![Android APK](https://github.com/Parad0x008/mission-416/actions/workflows/android.yml/badge.svg)](https://github.com/Parad0x008/mission-416/actions/workflows/android.yml) · **Android 8.0+** · [Download the latest release](https://github.com/Parad0x008/mission-416/releases/latest) · [Build history](https://github.com/Parad0x008/mission-416/actions)

Mission 416 turns a printed number challenge into a scrollable home screen widget. Tap any number to cross it out. The header shows how many numbers you’ve completed and how much they add up to. Tap again to undo.

The app and widget share one local record. The grid follows the original paper sequence, even when you resize it or rotate your phone. Finish all **416 numbers** and the sum reaches **86,736**.

## Get started

1. Download the release APK on your phone and open it. For upgrades, choose **Update** to retain your progress.
2. Open **Mission 416** once. Long-press an empty area on the home screen and choose **Widgets → Mission 416**.
3. Drag the widget into place. Resize it to fit a spare page or keep it compact. The columns adjust automatically.
4. Scroll and tap cells directly, or tap the header to open the app. Both views follow the system light or dark theme.

### Keep your progress

No account, analytics, or internet permission. Progress stays in the app’s local storage. Before switching phones or uninstalling, choose **Menu → Save backup** and keep the text file somewhere safe. Use **Restore backup** to replace your current selection after confirmation.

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
| [Progress.java](src/Progress.java) | Number order, local storage, totals and toggling |
| [Main.java](src/Main.java) | App grid, backup, restore and reset |
| [Widget.java](src/Widget.java) and [Cells.java](src/Cells.java) | Widget updates, cell rendering and compatibility with older Android versions |
| [Resources](res/) | Layouts, X marks and theme colors |
| [Regression tests](tests/ProgressTest.java) | Checks against the original sequence and known selections |

**v1.1** fixes the widget header refresh. On Android 12 and newer, the header and grid now arrive together in one update.
