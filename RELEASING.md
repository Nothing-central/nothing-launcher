# Releasing Nothing Launcher

Releases are **tag-driven**. Pushing a tag is the only thing that publishes a build:
nothing is released from `main`, and no release is created automatically on merge.

## One-time setup: signing secrets

The release workflow signs the APK with your own keystore. Create one if you have not
already:

```bash
keytool -genkeypair -v \
  -keystore nothing-launcher.jks \
  -alias nothing \
  -keyalg RSA -keysize 4096 -validity 10000
```

> Keep this file and its passwords safe. Losing them means future releases can no longer
> update installed copies — Android will refuse an APK signed with a different key.

Then add four repository secrets under **Settings → Secrets and variables → Actions**:

| Secret | Value |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | `base64 -w0 nothing-launcher.jks` |
| `RELEASE_KEYSTORE_PASSWORD` | keystore password |
| `RELEASE_KEY_ALIAS` | `nothing` |
| `RELEASE_KEY_PASSWORD` | key password |

Never commit the keystore itself. `*.jks` and `*.keystore` are already git-ignored.

## Cutting a release

1. Update `CHANGELOG.md` with the changes.
2. Make sure `main` is green.
3. Tag and push:

   ```bash
   git tag v1.2.3
   git push origin v1.2.3
   ```

   A prerelease uses a suffix: `v1.0.0-beta`, `v1.2.0-rc.1`.

4. The [release workflow](.github/workflows/release.yml) then:
   - checks the tag matches `v<major>.<minor>.<patch>` or `v<major>.<minor>.<patch>-<prerelease>`,
   - derives `versionName=1.2.3` and `versionCode=10203` (`major*10000 + minor*100 + patch`),
     so version codes always increase for well-formed tags,
   - for a prerelease subtracts one from that code (`1.0.0-beta` → `9999`), so the final
     `1.0.0` (`10000`) installs over the beta instead of being rejected as a downgrade,
   - marks the GitHub release as a prerelease when the tag has a suffix,
   - builds with `-Parm64Only=true`, which produces a single **arm64-v8a** APK and no
     x86/x86_64 artifacts — emulators are never supported,
   - verifies the APK signature with `apksigner`,
   - creates the GitHub Release with generated notes and the APK attached.

## What the APK is called

```text
NothingLauncher-<version>-arm64-v8a.apk
```

## Local release build

```bash
./gradlew :app:assembleRelease \
  -Parm64Only=true \
  -PappVersionName=1.2.3 \
  -PappVersionCode=10203
```

Without the signing environment variables the APK is signed with the local debug key —
fine for testing on your own device, not for distribution.

```bash
RELEASE_KEYSTORE_FILE=/path/to/nothing-launcher.jks \
RELEASE_KEYSTORE_PASSWORD=... \
RELEASE_KEY_ALIAS=nothing \
RELEASE_KEY_PASSWORD=... \
./gradlew :app:assembleRelease -Parm64Only=true
```

## Versioning

Nothing Launcher follows [Semantic Versioning](https://semver.org):

- **MAJOR** — a change that breaks settings or theme compatibility
- **MINOR** — a new theme, a new setting, a new community-theme capability
- **PATCH** — fixes and polish

A tag is `vX.Y.Z`, with an optional prerelease suffix (`v1.0.0-beta`, `v1.0.0-rc.1`).

Prereleases are published as GitHub prereleases, which means `releases/latest` skips them —
point `update.json` at the release tag URL while a beta is the newest build.
