<p align="center">
  <img src="docs/banner.png" alt="Nothing Launcher" width="760">
</p>

<h1 align="center">Nothing Launcher</h1>

<p align="center">
  A minimal, themeable Android home screen built with Jetpack Compose.<br>
  Six hand-built themes, a data-only community theme format, and a strict
  <code>#FFD700</code> / <code>#0A0A0A</code> / <code>#F3F1E8</code> palette.
</p>

<p align="center">
  <a href="https://github.com/Nothing-central/nothing-launcher/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/Nothing-central/nothing-launcher/actions/workflows/ci.yml/badge.svg"></a>
  <a href="https://github.com/Nothing-central/nothing-launcher/actions/workflows/release.yml"><img alt="Release" src="https://github.com/Nothing-central/nothing-launcher/actions/workflows/release.yml/badge.svg"></a>
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-FFD700"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-0A0A0A">
  <img alt="arm64" src="https://img.shields.io/badge/release-arm64--v8a-FFD700">
</p>

---

## Features

- **Six complete home-screen themes**, each with its own layout, gestures, wallpaper picker and settings page.
- **Community themes** in a `.ntheme` archive: colors, fonts and icon packs are *data only* — no code is ever executed.
- **App drawer with search**, hidden apps, favorites and per-app renaming.
- **Wallpaper support** — bundled per-theme wallpapers, gallery picks, and an opt-in daily wallpaper refresh.
- **Wallpaper-aware contrast** so labels stay readable on any background.
- **Configurable** clock, date format, gestures, alignment and text size, namespaced per theme.
- **Work-profile aware** app loading, live updates from the package observer.
- **Edge-to-edge Material 3** UI with the Nothing gold-on-black identity.

## Themes

| Theme | Shape of the home screen |
| --- | --- |
| **Minimal** | Olauncher-style clock and date, long-press gestures, single-list drawer with an alphabet scrubber. |
| **Search** | Search-first home — type to filter, single-result suggestions launch on Enter. |
| **Freescreen** | Free-form icon placement on a grid, drag to arrange, edit mode with guide lines. |
| **List** | Dense, text-forward list of every app with instant filtering. |
| **Icons** | Compact grid of large icons with page-swipe navigation. |
| **Ghost** | Near-invisible, typography-led home with a calm search surface. |

Every theme lives in its own package under `ui/themes/` and reads its settings through
`LauncherPreferences` under a `ThemeId` namespace, so switching themes never mixes state.

## Using it

First launch shows a welcome screen with real screenshots of all six themes. The 60-second
version:

1. **Make it the home screen.** Settings → Set as default home, or the button inside
   “How to use”. Android asks once; pick Nothing Launcher, then *Always*.
2. **Open settings.** There is no settings button while you are on a home screen — that is
   the point of the themes. Long press instead:

   | Theme | Long press |
   | --- | --- |
   | Minimal | the clock or a date line |
   | Search | any empty part of the screen |
   | Freescreen | the wallpaper, then **Settings** in the bar at the bottom |
   | List | the clock at the top |
   | Icons | any empty part of the screen |
   | Ghost | the wallpaper (tap once first if the search field is open) |

3. **Switch theme.** Settings → Switch theme lists all six with their preview image.
4. **Change the wallpaper.** Settings → Theme settings → Wallpaper. Four bundled
   wallpapers per theme, or pick one from your gallery.

The same manual is built into the app: **Settings → How to use**, and the button on the
welcome screen.

## Update tracker

The launcher pings [`update.json`](update.json) on `main` when Settings opens. It is plain
JSON, nothing is downloaded or installed automatically — a newer `versionCode` only shows a
link to the release page.

```json
{
  "versionName": "1.1.0",
  "versionCode": 2,
  "url": "https://github.com/Nothing-central/nothing-launcher/releases/latest",
  "notes": "What changed in this build."
}
```

When you tag a release, bump `versionName`/`versionCode` here in the same commit (they must
match the tag) and every installed copy will notice the update the next time its settings
are opened.

## Community themes

Drop a `.ntheme` file onto the device (or open it from a file manager) and Nothing Launcher
offers to import it. You can also import from **Settings → Community themes**.

A `.ntheme` file is a ZIP archive:

```text
theme.json
icons/<package>.png        # optional, ≤ 50 MB total
wallpapers/<name>.jpg      # optional
assets/<font>.ttf          # optional, .ttf only
```

```json
{
  "name": "Night Shift",
  "author": "you",
  "base": "minimal",
  "accent": "#FFD700",
  "background": "#0A0A0A",
  "font": "assets/night-shift.ttf",
  "wallpaper": "wallpapers/night.jpg"
}
```

Imports are validated: the `base` must match a shipped theme, colors must be valid hex,
icon packs are capped at 50 MB, and only `.ttf` fonts are accepted. The archive is extracted
with a path-traversal guard, and unknown entries are ignored.

## Requirements

- Android 8.0 (API 26) or newer
- JDK 21 for building
- Android Studio with the bundled Gradle toolchain

## Build

```bash
git clone https://github.com/Nothing-central/nothing-launcher.git
cd nothing-launcher
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

To reproduce the shipped arm64-only release APK:

```bash
./gradlew :app:assembleRelease -Parm64Only=true
```

## Install

1. Download the APK from [Releases](https://github.com/Nothing-central/nothing-launcher/releases).
2. Allow installation from your browser or file manager when prompted.
3. Open Nothing Launcher and press Home, then choose it as your default home app.

> Releases target **arm64-v8a phones only**. There is no x86 or x86_64 build, so the
> launcher will not run on emulators.

## Project structure

```text
app/src/main/java/com/nothing/launcher/
├── MainActivity.kt              # Home intent, .ntheme intents
├── data/
│   ├── AppInfo.kt               # App model
│   ├── AppLoader.kt             # Package enumeration + work profile
│   ├── CommunityTheme.kt        # .ntheme model and validation
│   ├── CommunityThemeManager.kt # install / list / activate / delete
│   ├── LauncherPreferences.kt   # namespaced settings per theme
│   ├── PackageObserver.kt       # install / remove / change broadcasts
│   ├── ThemeId.kt               # the six built-in themes
│   └── WallpaperManager.kt      # raw + gallery + daily wallpapers
└── ui/
    ├── LauncherUi.kt            # shell, routing, settings
    ├── CommunityThemeLoader.kt  # current accent / background / font / icons
    ├── CommunityThemesSection.kt
    ├── theme/                   # Material 3 wrappers
    └── themes/
        ├── ThemeKit.kt          # shared palette, backdrop, icon, sheets
        ├── icons/
        ├── freescreen/
        ├── ghost/
        ├── list/
        ├── minimal/
        └── search/
app/src/main/res/raw/            # four bundled wallpapers per theme
app/src/main/res/drawable-nodpi/  # phone screenshots used by the welcome screen
```

## Releasing

Releases are triggered **only** by pushing a semantic-version tag. See
[RELEASING.md](RELEASING.md) for the signing secrets and the exact steps.

```bash
git tag v1.2.3
git push origin v1.2.3
```

That builds a signed `arm64-v8a` APK and publishes it as a GitHub Release with
generated notes.

## Contributing

Bug reports, theme ideas and pull requests are all welcome — start with
[CONTRIBUTING.md](CONTRIBUTING.md), and please follow the
[Code of Conduct](CODE_OF_CONDUCT.md).

- [Report a bug](https://github.com/Nothing-central/nothing-launcher/issues/new?template=bug_report.yml)
- [Request a feature](https://github.com/Nothing-central/nothing-launcher/issues/new?template=feature_request.yml)
- [Report a security issue](SECURITY.md) (privately, never in a public issue)

## License

Nothing Launcher is free software released under the
[GNU General Public License v3.0](LICENSE).

## Contributors

- **Ernest Tech House** — project author and maintainer
- **Codebuff** — AI collaborator (architecture, themes, tooling)

Built in Kenya. Gold, black, and a little bit of paper.
