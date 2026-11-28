<div align="center">

<img src="docs/logo.svg" width="112" alt="pecel launcher icon" />

# pecel launcher

**A clean, Pixel-style home screen for every Android phone.**

![Version](https://img.shields.io/badge/version-1.0-4A89F4)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Base](https://img.shields.io/badge/based%20on-AOSP%20Launcher3-5C6BC0)

</div>

pecel launcher brings the look and feel of the stock Pixel home screen to phones that
cannot run it. It is built on top of AOSP Launcher3, the same open source launcher the Pixel
experience is based on, and adds its own implementations of the pieces that are normally
closed source, such as the At a Glance date and weather row and the bottom search bar.

<div align="center">
<img src="docs/screenshot-home.png" width="250" alt="Home screen" />
&nbsp;&nbsp;
<img src="docs/screenshot-drawer.png" width="250" alt="App drawer with search" />
&nbsp;&nbsp;
<img src="docs/screenshot-settings.png" width="250" alt="Settings" />
</div>

## Features

### Home screen
- **At a Glance** row with the date, local weather (Open-Meteo, no account or API key),
  charging status, low battery and now playing music.
- **Bottom search pill** in the dock that opens on-device search, with optional voice and
  camera shortcuts and a choice of search apps or websites.
- Pixel grid presets (5×5, 4×5, 4×4, 3×3, 2×2) or a custom grid, page dots, and widget
  resizing with rounded corners.
- Notification dots with optional counts, app shortcuts and the Material You long-press menu.
- Lock the home screen layout, hide the status bar and pick the app closing animation.
- Optional left-hand feed page when a compatible feed provider is installed.

### App drawer
- Vertical, alphabetical app list with a search bar on top and a suggested apps row.
- **Search your phone**: apps, shortcuts, contacts, settings, files, recent items, a calculator
  and web suggestions, each of which can be turned on or off.
- Work profile tab, hidden apps and drawer folders.

### Look and feel
- **Material You** dynamic colors taken from your wallpaper, on Android 12 and newer, with a
  built-in color engine for older versions.
- **Themed icons** (monochrome icons tinted to your wallpaper colors), icon packs, icon shapes
  and adaptive icon backgrounds.
- Light and dark theme, and the Inter typeface or any system font.
- Home screen rotation, double-tap to sleep and configurable swipe gestures.

### Recents
- On a stock phone the system recents screen is used. If pecel launcher is installed as the
  system recents provider (root or a custom ROM), the Launcher3 QuickStep overview, gesture
  navigation animations and app suggestions in Overview become available.

## Install

1. Download the latest APK from the **Actions** tab (artifact `pecel-launcher-v1.0-release`)
   or from **Releases**.
2. Open the APK on your phone and allow installs from that source if Android asks.
3. Press the home button and choose **pecel launcher**, then tap **Always**. You can change it
   later in *Settings → Apps → Default apps → Home app*.

Requires Android 8.0 (API 26) or newer. Works on any phone; no root needed.

## Build

Requirements: JDK 21 and the Android SDK (platform 36.1 and build tools 36.1.0).

```bash
git clone https://github.com/mininxd/pecel-launcher.git
cd pecel-launcher
./gradlew assembleLawnWithQuickstepGithubRelease
```

The APK is written to `build/outputs/apk/lawnWithQuickstepGithub/release/`.
Every push to `main` is built by GitHub Actions (`.github/workflows/build.yml`), and pushing a
`v*` tag also publishes a GitHub release.

## Project layout

| Path | What it is |
| --- | --- |
| `src/`, `res/` | AOSP Launcher3 core |
| `quickstep/` | Launcher3 recents and gesture integration |
| `lawnchair/` | Settings, search, At a Glance, theming and other app features |
| `platform_frameworks_libs_systemui/` | Icon loader, animation and search UI libraries |
| `systemUI/`, `wmshell/`, `compatLib/`, `prebuilts/` | Framework stubs needed to build outside the Android platform |

## Privacy

pecel launcher has no analytics and no ads. The weather row sends your approximate location
(rounded to about 1 km) to [Open-Meteo](https://open-meteo.com) only when weather is turned on
and location permission is granted. Web suggestions are requested from the search provider you
choose only while you type in the search bar.

## Credits and license

- [AOSP Launcher3](https://android.googlesource.com/platform/packages/apps/Launcher3) by The
  Android Open Source Project, Apache License 2.0.
- [Lawnchair](https://github.com/LawnchairLauncher/lawnchair), whose Gradle build of Launcher3
  this project starts from, Apache License 2.0.
- [Inter](https://rsms.me/inter/) typeface, SIL Open Font License 1.1.

The source is available under the Apache License 2.0 (`LICENSE.txt`). A few files inherited
from Lawnchair are GPL-3.0 (`LICENSE-GPL-3.0.txt`), so APK builds are distributed under the
GPL-3.0. See `NOTICE` for details.

pecel launcher is an independent project and is not affiliated with or endorsed by Google or
the Lawnchair team. Pixel and Android are trademarks of Google LLC.
