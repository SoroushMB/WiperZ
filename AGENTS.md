# AGENTS.md

Operational guide for agents working in **WiperZ** (`com.wiperz.app`, GPL-3.0-or-later). Read this first; consult the linked docs only for the area you touch.

## Git & Repository Gotchas
- Remote `https://github.com/SoroushMB/WiperZ.git` (`main`) uses **`object-format=sha256`**.
- Push with `git -c credential.helper= -c 'credential.helper=!gh auth git-credential' push origin main`.
- In GitHub Actions, check out with `git init --object-format=sha256` (as in `.github/workflows/release.yml`); `actions/checkout@v4` fails with `couldn't find remote ref` on SHA-256 commits.

## Release Signing & Publishing
- **Never commit keystores, passwords, or `.env` files.**
- Local release keystore: `~/.config/wiperz/release.jks` (`0600`, RSA-4096 PKCS12); env vars: `~/.config/wiperz/release.env` (`0600`). Remind the user to keep both backed up outside this machine—losing the keystore breaks in-place Android upgrades.
- Signing certificate SHA-256: `081dd9f842c7bdc664f34c4a48903a6a73055fa729cd32ca464c433416e4ba0f`.
- GitHub Actions secret names: `WIPERZ_KEYSTORE_BASE64`, `WIPERZ_KEYSTORE_PASSWORD`, `WIPERZ_KEY_ALIAS`, `WIPERZ_KEY_PASSWORD`.
- `app/build.gradle.kts` enables release signing only when `WIPERZ_KEYSTORE_PATH` points to an existing file, so contributors and F-Droid builds without secrets still produce unsigned release APKs.
- Release flow: bump `versionCode` and `versionName` in `app/build.gradle.kts`, push to `main`, then create and push tag `v<version>`. `.github/workflows/release.yml` runs `cargo test`, `./scripts/build-rust.sh`, `./gradlew testDebugUnitTest assembleRelease`, `zipalign -c -P 16 -v 4`, `apksigner verify`, writes `SHA256SUMS.txt`, and publishes the GitHub Release.

## Build & Alignment Rules
- Toolchain: JDK 21, Android `platforms/android-37.1`, `build-tools/37.0.0`, NDK `28.2.13676358`, Rust with `aarch64-linux-android` & `x86_64-linux-android` targets + `cargo-ndk`.
- Cross-compile and regenerate UniFFI bindings via `./scripts/build-rust.sh` (generates bindings from the unstripped host library; applies `-z max-page-size=16384` via per-target `CARGO_TARGET_*_RUSTFLAGS`, never global `RUSTFLAGS`).
- Verify every release APK passes `$ANDROID_HOME/build-tools/37.0.0/zipalign -c -P 16 -v 4`.

## Design & Size Invariants
- Keep pure `#000000` OLED black (`OledColorScheme.kt`), Material 3 Expressive (`1.5.0`), and the committed 3-axis `app/src/main/res/font/google_sans_flex.ttf` offline for reproducible builds.
- Keep icons inlined in `app/src/main/java/com/wiperz/app/ui/components/WiperZIcons.kt` rather than adding `material-icons-extended`.
- Keep `conscrypt-android`, Rust stack unwinding (`catch_unwind`), `useLegacyPackaging = false`, and UniFFI defaults intact (intentionally excluded from size cuts).
- Maintain the minimalist icon-driven UI: use `IconAction` (with `TooltipBox`), `InfoToggleIcon` for expandable details, and `WiperZExpandable` (`500 ms` `EaseInOut` on both open and close). Match `500 ms` `EaseInOut` on step/nav transitions.
- Keep Shizuku download links pointed at `https://github.com/RikkaApps/Shizuku/releases/latest`.

## Website (GitHub Pages)
- Single self-contained file at `docs/index.html`, served from `main` `/docs` at `https://soroushmb.github.io/WiperZ/` (HTTPS enforced).
- Embeds base64 WOFF2 subsets of `Google Sans Flex` and `Google Sans Code` with zero external requests. Keep an explicit `code { font-family: var(--font-mono); }` rule so browser defaults never override `Google Sans Code`.
- Fetch APK download links and Markdown changelogs dynamically from `https://api.github.com/repos/SoroushMB/WiperZ/releases`; render changelog Markdown with pure DOM nodes (`textContent`, never `innerHTML` on release text).
- Keep the APK info drawer animated at `500 ms ease-in-out` on open and close with a `prefers-reduced-motion: reduce` fallback.

## Device Safety
- On the user's connected Pixel 7 (or any personal device), stick to installation, launch, UI inspection, and `logcat` checks—never run destructive Clean, Delete, or Uninstall actions.

## Reference Docs (load on demand)
- `docs/architecture.md` — Rust ↔ Kotlin UniFFI boundary, dual privileged backend, Android 17 hardening.
- `docs/design-decisions.md` — Engineering rationale and rejected alternatives (ADRs).
- `docs/size-optimization.md` — Byte-level APK size reductions and intentionally kept deps.
- `docs/user-guide.md` — Setup, Wireless Debugging notification pairing, VPN workaround, Restricted Settings.
