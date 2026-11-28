## What changed

<!-- One or two sentences on the change and why it is needed. -->

## Related issue

<!-- "Closes #123" if applicable. -->

## Type of change

- [ ] Bug fix
- [ ] New feature or setting
- [ ] New or reworked theme
- [ ] Community theme format
- [ ] Build / CI / release tooling
- [ ] Documentation only

## How it was verified

<!-- What you ran, and what you tried on a device. -->

- [ ] `./gradlew :app:assembleDebug` passes
- [ ] Tested on a physical arm64 device
- [ ] Checked all remaining themes still work
- [ ] Screenshots attached for visual changes

## Checklist

- [ ] Colors stay within `#FFD700`, `#0A0A0A`, `#F3F1E8`
- [ ] Settings go through `LauncherPreferences`, namespaced by `ThemeId`
- [ ] No new monolithic files; one concern per file
- [ ] Community themes remain data only — nothing from `.ntheme` is executed
- [ ] `README.md` / `CHANGELOG.md` updated when behavior or releases change
