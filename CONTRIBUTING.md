# Contributing to WiperZ

Thank you for helping give Android users transparent, full control over their devices!

## Principles

1. **Zero ads, zero trackers, zero external network calls.** Localhost (`127.0.0.1`) Wireless Debugging and mDNS discovery are the only permitted network operations.
2. **Preview before delete.** Any new cleanup category must default to dry-run preview and clearly explain what it removes and why.
3. **Never hide capabilities silently—label risks honestly.** If a feature touches system apps or user data, classify its `RiskTier` (`Safe`, `Caution`, `Critical`) and verify rollback/confirmation paths.
4. **Offline-reproducible builds.** Do not introduce runtime downloads of fonts, rule files, or binaries.

## Setting Up Your Environment

- **JDK 21**
- **Android SDK:** `platforms/android-37.1`, `build-tools/37.0.0`, **NDK `28.2.13676358`**
- **Rust:** `aarch64-linux-android` & `x86_64-linux-android` targets + `cargo-ndk`
- **Optional (`scripts/fetch-font.sh`):** `uv` (to run `fonttools` when updating Google Sans Flex)

## Common Workflows

### Working on the Rust Core (`core/`)
```bash
cd core
cargo test
cd ..
./scripts/build-rust.sh   # Rebuilds 16 KB aligned .so libs & regenerates uniffi/wiperz_core.kt
```
- Put scanning, hashing, rule matching, planning, whitelist, and history logic inside `core/src/` with unit tests using `tempfile`.
- Never expose arbitrary shell-string builders in `shizuku_plan.rs` or `IWiperZPrivilegedService.aidl`—always validate package names and path prefixes in **both** Rust and Kotlin.
- Keep `WiperZError` variant field names clear of Kotlin `Throwable` properties (use `detail`, not `message`).

### Working on the Android App (`app/`)
```bash
./gradlew testDebugUnitTest assembleDebug assembleRelease
```
- Keep UI aligned with **Material 3 Expressive (`1.5.0`)** on pure OLED black (`#000000`).
- If you need a new icon, add its exact vector path to `app/src/main/java/com/wiperz/app/ui/components/WiperZIcons.kt` rather than re-adding `material-icons-extended`.
- Verify any new native dependency passes Android 17's 16 KB alignment check:
  ```bash
  $ANDROID_HOME/build-tools/37.0.0/zipalign -c -P 16 -v 4 \
    app/build/outputs/apk/release/app-arm64-v8a-release-unsigned.apk
  ```
- **Android 17 (`ACCESS_LOCAL_NETWORK`) & VPN notes:**
  - Never trigger `NsdManager.discoverServices()` eagerly on screen entry without checking `ACCESS_LOCAL_NETWORK` on API 37+.
  - Keep `NsdManager` discovery bound to the non-VPN `TRANSPORT_WIFI` `Network` (API 34+) and always release `WifiManager.MulticastLock` in `stopDiscovery()`.
  - Keep `RemoteInput` `PendingIntent`s using `FLAG_MUTABLE` (required on Android 12–17), and preserve both `123456` and `<port> <code>` reply formats.
  - Test UI changes with larger display/font scales (e.g., Pixel 7 default/enlarged font) so action buttons never clip or crush titles.
  - Do not add blind loopback port scanners—use `NsdManager` + explicit `<port> <code>` fallback.

## Pull Request Checklist

- [ ] `cargo test` passes with tests covering any new Rust behavior.
- [ ] `./gradlew testDebugUnitTest assembleDebug assembleRelease` succeeds.
- [ ] `zipalign -c -P 16 -v 4` passes on the release APK (if native deps/libs changed).
- [ ] No new external network calls, analytics, or runtime downloads.
- [ ] Docs updated if user-facing workflows, permissions, or build steps changed.

## License

By contributing to WiperZ, you agree that your contributions will be licensed under the **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)** as detailed in [LICENSE](LICENSE).
