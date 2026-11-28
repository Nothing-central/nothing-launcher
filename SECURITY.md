# Security Policy

## Supported versions

Nothing Launcher is a home-screen app, so it holds no accounts and stores no credentials.
Only the latest release receives security fixes.

| Version | Supported |
| --- | --- |
| Latest release | ✅ |
| Older releases | ❌ |

## Reporting a vulnerability

Please **do not** open a public issue for a security problem.

Report it privately through GitHub:
[Security → Report a vulnerability](https://github.com/Nothing-central/nothing-launcher/security/advisories/new).

Include:

- the launcher version and how you installed it,
- your Android version and device,
- a description of the issue and its impact,
- reproduction steps or a proof of concept.

You can expect an acknowledgement within 7 days and an assessment within 14 days. Once a
fix is released we will credit you in the release notes unless you prefer to stay anonymous.

## What is in scope

- `.ntheme` import: archive extraction, path traversal, ZIP bombs, validation bypasses
- Intent handling in `MainActivity` (including `.ntheme` `VIEW` intents from other apps)
- Anything that could read or write files outside the app's sandbox
- Any path that executes code or code-like content from a theme archive

## What is out of scope

- The fact that a launcher can see the list of installed apps (that is its job)
- Issues that require a rooted device, a compromised OS, or a malicious accessibility service
- Missing features or visual bugs — use a normal issue for those

## Design guarantees

Community themes are **data only**. A `.ntheme` archive may contain colors, fonts, images
and an icon pack; it is never interpreted as code. Extraction is whitelisted to
`theme.json`, `icons/`, `wallpapers/` and `assets/*.ttf`, strips a single top-level folder,
and rejects entries that escape the theme directory. Icon packs are capped at 50 MB and
only `.ttf` fonts are accepted.
