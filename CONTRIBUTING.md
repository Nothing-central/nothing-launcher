# Contributing to Nothing Launcher

Thanks for wanting to help. This document covers how to set up the project, the coding
conventions we follow, and what makes a pull request easy to merge.

## Getting started

```bash
git clone https://github.com/Nothing-central/nothing-launcher.git
cd nothing-launcher
./gradlew :app:assembleDebug
```

Open the project in Android Studio and run the `app` configuration on a **physical arm64
device**. Release builds are arm64-v8a only, and nothing is shipped for emulators.

You need JDK 21 (the Gradle toolchain resolves one automatically if your IDE is configured for it).

## Before you open a pull request

1. Make sure the project still builds:

   ```bash
   ./gradlew :app:assembleDebug
   ```

2. Say what you changed and why. Screenshots or a short screen recording go a long way for
   anything visual.
3. Keep commits focused. One logical change per commit, with a message that explains the
   *why*.

CI runs `assembleDebug` on every pull request; a red build blocks merging.

## Code conventions

- **Kotlin + Jetpack Compose only.** No XML layouts, no Java.
- **One concern per file.** If a screen file starts holding settings, gestures and drawing
  logic, split it.
- **Respect the palette.** Only `Gold #FFD700`, `Black #0A0A0A` and `Paper #F3F1E8`, plus
  neutral alpha overlays. No new brand colors without discussion.
- **Settings go through `LauncherPreferences`**, namespaced by `ThemeId`. Never introduce a
  second settings store.
- **Reuse the data layer.** `AppInfo`, `AppLoader`, `LauncherPreferences`, `PackageObserver`,
  `ThemeId` and `WallpaperManager` already exist — extend them instead of duplicating them.
- **Themes are self-contained.** A theme lives under `ui/themes/<name>/`, exposes
  `XThemeSettings(prefs: LauncherPreferences)`, and uses `ui/themes/ThemeKit.kt` for shared
  primitives (backdrop, app icon, action sheet, status bar).
- **Icons are loaded through Coil** so community icon packs work everywhere.
- Match the formatting of the surrounding code: 4-space indentation, trailing commas in
  multi-line argument lists.

## Adding a theme

1. Create `ui/themes/<name>/` with at least `<Name>Home.kt` and `<Name>Settings.kt`.
2. Add a constant to `ThemeId`.
3. Add a placeholder wallpaper at `app/src/main/res/raw/wallpaper_<name>_1.jpg` and map it in
   `WallpaperManager.defaultFor`. Keep the raw prefix unique — wallpaper pickers only list
   files matching their own theme prefix.
4. Route the theme in `ui/LauncherUi.kt` (home screen and settings page).
5. Update the themes table in `README.md`.

## Community themes

Community themes are **data only**. Never add a feature that executes, interprets or
reflection-loads anything from a `.ntheme` archive. Keep the existing validation strict:
`base` must match a built-in theme, colors must be valid hex, icon packs are capped at
50 MB, and only `.ttf` fonts are accepted. Extraction must stay inside the theme directory.

## Reporting bugs

Use the [bug report template](.github/ISSUE_TEMPLATE/bug_report.yml). Include the launcher
version, your Android version and device, the theme you were using, and the steps to
reproduce. Logs are gold — `adb logcat` is fine, just remove anything personal first.

## Security

Do not open a public issue for a security problem. See [SECURITY.md](SECURITY.md).

## License

By contributing you agree that your work is licensed under the
[GNU General Public License v3.0](LICENSE), the same license as the project.
