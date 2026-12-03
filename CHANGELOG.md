# Nothing Launcher release notes

All notable changes are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

Releases are published when a `vX.Y.Z` tag is pushed — see [RELEASING.md](RELEASING.md).

## [Unreleased]

### Added

- Nothing to report yet.

## [1.0.0-beta] - 2026-12-03

### Added

- In-app setup guide ("How to use it"), reachable from the welcome screen and Settings.
- Real phone screenshots of all six themes on the welcome screen.
- Update tracker: reads `update.json` from GitHub and links to a newer release.

### Changed

- Each theme now opens with a curated wallpaper instead of the old blurred default.

### Fixed

- Release builds no longer crash at launch with `IllegalAccessError` on
  `kotlin.sequences.d`; the R8 package scope is limited to `androidx` and those
  classes are kept.

## [1.0.0]

### Added

- Six complete home-screen themes: Minimal, Search, Freescreen, List, Icons and Ghost.
- Per-theme settings namespaced by `ThemeId`, including clock, date, gestures, alignment,
  text size, hidden apps and renaming.
- Community `.ntheme` themes: data-only archives with colors, wallpapers, fonts and icon
  packs, validated on import and capped at 50 MB.
- Bundled wallpaper per theme plus gallery and opt-in daily wallpaper support.
- Coil-backed icon loading so community icon packs apply across every theme.
- Work-profile app support and live package change observation.
- Debug and arm64-only release builds with a tag-driven GitHub Actions release pipeline.

[Unreleased]: https://github.com/Nothing-central/nothing-launcher/compare/v1.0.0-beta...HEAD
[1.0.0-beta]: https://github.com/Nothing-central/nothing-launcher/releases/tag/v1.0.0-beta
[1.0.0]: https://github.com/Nothing-central/nothing-launcher/releases/tag/v1.0.0
