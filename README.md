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
<img src="docs/screenshot-settings.png" width="250" alt="Home settings" />
&nbsp;&nbsp;
<img src="docs/screenshot-hidden-apps.png" width="250" alt="Hidden apps" />
</div>

## Features

pecel launcher keeps things as simple as the stock Pixel home screen. There is no extra
settings app, no icon packs and no gesture editor: what you see is what you get.

### Home screen
- **At a Glance** at the top of the home screen. When the Google app is installed, its At a
  Glance widget is used (Android asks once for permission to show it). Otherwise the built-in
  row shows the date, local weather (Open-Meteo, no account or API key), charging status, low
  battery and now playing music.
- **Search bar** in the dock that opens on-device search.
- Pixel style grid, page dots, widgets with rounded corners and the Material You long-press
  menu with **Wallpaper & style**, **Widgets** and **Home settings**.
- Notification dots and app shortcuts.
- **App grid** choice (5×5, 4×5, 4×4, 3×3, 2×2) in the system *Wallpaper & style* app, where
  the phone has one.

### App drawer
- Swipe up for an alphabetical app list with a search bar on top and a suggested apps row.
- **Search your phone**: apps, app shortcuts, contacts, settings, recent searches and web
  suggestions.
- Work profile tab. pecel launcher does not list itself.

### Look and feel
- **Material You** dynamic colors taken from your wallpaper, on Android 12 and newer, with a
  built-in color engine for older versions.
- **Themed icons** on Android 13 and newer, round adaptive icons and the system font.
- Light and dark theme that follows the system.

### Home settings
The settings screen follows the Pixel launcher item for item, plus an About page at the end:

| Item | What it does |
| --- | --- |
| Notification dots | Show dots on app icons |
| At a Glance | Weather, battery and now playing on the home screen |
| Add app icons to home screen | Put new apps on the home screen |
| Suggestions | Suggested apps row in the app list |
| Search your phone | Keyboard behavior and what shows in search results |
| Hidden apps | Hide apps from your app list and search |
| Allow home screen rotation | Rotate the home screen with the phone |
| About | Version, package name, contributors, source code and open source licenses |

### Recents
- On a stock phone the system recents screen is used. If pecel launcher is installed as the
  system recents provider (root or a custom ROM), the Launcher3 QuickStep overview and gesture
  navigation animations become available.

## Install

1. Download the APK from the latest [release](https://github.com/mininxd/pecel-launcher/releases/latest),
   or the newest test build from the [nightly](https://github.com/mininxd/pecel-launcher/releases/tag/nightly)
   pre-release.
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
| `lawnchair/` | Search, At a Glance, weather, theming and the About screen (`io.github.mininxd.pecellauncher`) |
| `platform_frameworks_libs_systemui/` | Icon loader, animation and search UI libraries |
| `systemUI/`, `wmshell/`, `compatLib/`, `prebuilts/` | Framework stubs needed to build outside the Android platform |

## Privacy

pecel launcher has no analytics and no ads. The weather row sends your approximate location
(rounded to about 1 km) to [Open-Meteo](https://open-meteo.com) only when weather is turned on
and location permission is granted. Web suggestions are requested only while you type in the search
bar, and can be turned off in *Home settings → Search your phone*.

## Credits and license

- [AOSP Launcher3](https://android.googlesource.com/platform/packages/apps/Launcher3) by The
  Android Open Source Project, Apache License 2.0.
- [Lawnchair](https://github.com/PecelLauncher/lawnchair), whose Gradle build of Launcher3
  this project starts from, Apache License 2.0. Its settings app and extra features are not
  included.
- [Open-Meteo](https://open-meteo.com) weather data, CC BY 4.0.

pecel launcher is licensed under the Apache License 2.0 (`LICENSE.txt`). See `NOTICE` for
details.

pecel launcher is an independent project and is not affiliated with or endorsed by Google or
the Lawnchair team. Pixel and Android are trademarks of Google LLC.
