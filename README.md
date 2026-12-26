<div align="center">
  <img src="docs/assets/wiperz-icon.svg" width="112" height="112" alt="WiperZ Icon" />
  <h1>WiperZ</h1>
  <p><strong>Open-source deep cleaner, disk analyzer, app manager & optimizer for Android — powered by Rust.</strong></p>
  <p>
    <a href="https://soroushmb.github.io/WiperZ/"><strong>Website &amp; Downloads</strong></a> ·
    Material 3 Expressive · Pure OLED Black (<code>#000000</code>) · Embedded Google Sans Flex · Android 17 Ready · Standalone Wireless Debugging · GPL-3.0-or-later
  </p>
</div>

---

## Why WiperZ?

Android cleaners are notoriously bloated with ads, trackers, fake "RAM boost" gimmicks, and dark patterns. Inspired by [**Mole**](https://mole.fit) on macOS, **WiperZ** was built to give Android users a transparent, fast, local-only tool that puts **full control** back in their hands—whether managing everyday junk files or inspecting and uninstalling system apps.

- **Zero ads, zero analytics, zero external network requests.**
- **Dry-run preview ON by default:** see exact paths, sizes, and guardrail skips before anything is removed.
- **Full transparency over User & System apps:** risky/critical OS packages carry explicit badges and require double confirmation; uninstalled system apps stay restorable from **History** (`cmd package install-existing <pkg>`).
- **Standalone privileged mode:** WiperZ includes its own built-in **Wireless Debugging (ADB over TLS/SPAKE2)** client with **inline notification pairing (`RemoteInput`, no split screen required)** and **VPN-resilient Wi-Fi mDNS bypass**—no separate Shizuku manager app required—while still automatically supporting an external **Shizuku / Sui** installation if present.
- **Minimalist icon-driven UI:** Common actions (`Connect`, `Disconnect`, `Pair via Notification`, `Developer Options`, `Rescan`, `Scan`, `Protect`, `Restore`, `Export`, per-app tools) use crisp icons with long-press tooltips, while expandable **ℹ** (*More info*) toggles reveal full guides, VPN details, and license text on demand.

## Screenshots & Visual Identity

- **Design system:** Stable **Material 3 Expressive** (`androidx.compose.material3:material3:1.5.0`, Compose BOM `2026.11.01`) using `MaterialExpressiveTheme`, `MotionScheme.expressive()`, `LinearWavyProgressIndicator`, `SplitButtonLayout`, `ButtonGroup`, and expressive floating docks.
- **OLED Black theme:** `#000000` background and base surfaces with stepped near-black `surfaceContainer*` layers and optional Material You dynamic accents (Android 12+) blended onto true black.
- **Typography:** Embedded **Google Sans Flex** variable font (SIL OFL 1.1) bundled directly inside the APK with unused `slnt`/`wdth` axes pinned (`751 KB` raw / `0.34 MB` compressed), keeping all **686 glyphs** and the `opsz`, `wght`, and `ROND` axes intact offline.

## Access Modes (You Choose)

On first launch (and anytime in **Settings → Access Mode**), WiperZ prompts you to pick how much control it gets:

| Capability | Normal Mode | Full Mode (Built-in Wireless Debugging or Shizuku) |
| --- | :---: | :---: |
| Disk usage analyzer & large files | ✅ `All Files Access` | ✅ + `/Android/data` & `/Android/obb` |
| Two-stage BLAKE3 duplicate finder | ✅ | ✅ |
| Clean temp junk, thumbnails, empty dirs, installers & purge paths | ✅ | ✅ |
| App storage, cache size, last-used & multi-ABI bloat inspector | ✅ `Usage Access` | ✅ |
| Clear other apps' private caches | Guided Settings shortcut | ✅ `/Android/data/*/cache` + best-effort `pm clear --cache-only` |
| Uninstall **User & System** apps | Guided system dialog (user apps) | ✅ Silent single & batch (`pm uninstall --user 0`) + History restore |
| Optimize (`pm trim-caches`, `bg-dexopt-job`, `compile`, `force-stop`) | Guided shortcuts | ✅ Direct validated UID 2000 `shell` execution |
| Whitelist, Dry-run preview, Biometric Lock & JSON history export | ✅ | ✅ |

> **Privacy note on permissions:** Android 11+ Wireless Debugging uses `INTERNET`, `ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE`, and (on Android 17 / API 37+) `ACCESS_LOCAL_NETWORK` solely for local mDNS port discovery (`_adb-tls-pairing._tcp` / `_adb-tls-connect._tcp`) and loopback (`127.0.0.1`) pairing. On Android 14+, discovery binds directly to the underlying non-VPN Wi-Fi interface with a `MulticastLock` so full-tunnel VPNs don't drop mDNS packets. WiperZ makes **no** external network calls.

## Built Features (Mole → Android)

| Screen | Purpose |
| --- | --- |
| **Onboarding** | Welcome, **Normal vs. Full Control** picker, dynamic permission checklist (with Android 13–17 Restricted Settings guide), and built-in **Pair via Notification** setup |
| **Status** | Storage gauge (`LinearWavyProgressIndicator`), RAM, battery/temp, thermal state, uptime, quick `SplitButtonLayout`, and tool shortcuts |
| **Clean** | Categorized junk/thumbnails/empty-dirs/orphan-data scanner (protects standard Android dirs), persistent whitelist action, **Dry-run toggle (ON by default)**, and floating execute dock |
| **Analyze** | `FilterChip` switcher for **Folders** drill-down (auto-loaded on open), **Large Files**, and **Duplicates** (two-stage streaming BLAKE3) |
| **Apps** | **User / System / All** tabs, search, multi-ABI bloat badge, per-app actions, batch uninstall, and double-confirmation dialog for `Critical` OS packages |
| **Purge** | Configurable age threshold slider and dev/build artifact presets (`node_modules`, `target`, `.gradle`, `build`, `__pycache__`, etc.) |
| **Installers** | Finds `.apk`, `.apkm`, `.xapk`, and `.apks` files and compares `versionCode` against installed apps |
| **Optimize** | Cache trim (`pm trim-caches`), ART `bg-dexopt-job`, per-app `speed-profile` compile, and force-stop (or guided Settings links in Normal mode) |
| **History** | Append-only JSON-Lines ledger excluding dry-runs, total bytes reclaimed, **one-tap system-app restore**, and SAF JSON export |
| **Settings** | Access Mode switcher, Wireless Debugging panel, dynamic color toggle, optional **Biometric Lock** (`BIOMETRIC_WEAK \| DEVICE_CREDENTIAL`), whitelist editor, and open-source licenses |

## APK Sizes

After applying R8 minification, resource shrinking, inlining the 40 used Rounded Material icons, excluding unused BouncyCastle PQC tables, per-ABI splits, and pinning unused font axes—**without removing a single feature**:

| Build | Size |
| --- | ---: |
| Release `arm64-v8a` (R8 + shrunk) | **9.8 MB** *(down from 86.7 MB debug)* |
| Release `x86_64` (R8 + shrunk) | **10.2 MB** |
| Release `universal` (`arm64-v8a` + `x86_64`) | **14.4 MB** |
| Debug `arm64-v8a` | **48.8 MB** |

Every native library across `arm64-v8a` and `x86_64` passes Android 17's **16 KB page-size alignment** check (`zipalign -c -P 16 -v 4`).

## Project Structure

```text
WiperZ/
├── core/                  # Rust crate: wiperz-core (UniFFI 0.33.0, walkdir, blake3, globset, serde)
├── app/                   # Android app: Kotlin + Jetpack Compose M3 Expressive 1.5.0
│   └── src/main/
│       ├── aidl/          # Narrow typed IWiperZPrivilegedService.aidl (no raw execShell)
│       ├── assets/        # Embedded OFL-GoogleSansFlex.txt license
│       ├── jniLibs/       # 16 KB aligned libwiperz_core.so (arm64-v8a, x86_64)
│       ├── res/font/      # Embedded 3-axis Google Sans Flex variable TTF
│       └── java/com/wiperz/app/
│           ├── core/      # DeviceStatsProvider, AppInventoryProvider, ScanForegroundService
│           ├── data/      # UserPrefs (DataStore)
│           ├── security/  # BiometricGate
│           ├── shizuku/   # BuiltInAdbBackend, WirelessPairingService, ShizukuManager, WiperZUserService
│           ├── theme/     # OledColorScheme, GoogleSansFlexTypography, WiperZTheme
│           └── ui/        # Onboarding, Status, Clean, Analyze, Apps, Purge, Installers, Optimize, History, Settings
├── scripts/
│   ├── build-rust.sh      # Cross-compiles Rust core (16 KB aligned) + UniFFI Kotlin bindings
│   └── fetch-font.sh      # Maintainer script to refresh Google Sans Flex + pin unused axes
├── docs/                  # Architecture, decisions, user guide & size optimization report
├── CONTRIBUTING.md
└── LICENSE                # GPL-3.0-or-later
```

## Build From Source

### Prerequisites
- **JDK 21**
- **Android SDK** with `platforms/android-37.1`, `build-tools/37.0.0`, and **NDK `28.2.13676358`**
- **Rust** with `aarch64-linux-android` and `x86_64-linux-android` targets + `cargo-ndk`

```bash
# 1. Run Rust core unit tests
cd core && cargo test && cd ..

# 2. Cross-compile Rust core (16 KB aligned) & regenerate UniFFI Kotlin bindings
./scripts/build-rust.sh

# 3. Run Android unit tests and build debug + release APKs
./gradlew testDebugUnitTest assembleDebug assembleRelease

# 4. Verify 16 KB page alignment on the release APK
$ANDROID_HOME/build-tools/37.0.0/zipalign -c -P 16 -v 4 \
  app/build/outputs/apk/release/app-arm64-v8a-release-unsigned.apk
```

All fonts and licenses are committed directly into the repository so builds are **offline-reproducible** (F-Droid and CI friendly).

## Documentation

- [Architecture](docs/architecture.md) — System diagram, Rust ↔ Kotlin UniFFI boundary, dual privileged backend, and Android 17 hardening
- [Design Decisions](docs/design-decisions.md) — Key engineering choices made along the way and alternatives rejected
- [User Guide](docs/user-guide.md) — Setting up Normal vs. Full Control, **Pair via Notification** (no split screen), **VPN usage**, **Restricted Settings** fix, and system app uninstall/restore
- [Size Optimization](docs/size-optimization.md) — Exact APK byte breakdown from `86.7 MB` down to `9.7 MB` and what was intentionally kept
- [Contributing](CONTRIBUTING.md) — How to report issues, propose features, add cleanup rules, and submit pull requests

## License

- **WiperZ source code:** GNU General Public License v3.0 or later ([LICENSE](LICENSE)).
- **Embedded font (`Google Sans Flex`):** SIL Open Font License 1.1 ([OFL-GoogleSansFlex.txt](app/src/main/assets/licenses/OFL-GoogleSansFlex.txt)).
- **Key libraries:** `libadb-android` (GPL-3.0-or-later / Apache-2.0 dual license), `Shizuku API` (Apache-2.0), `UniFFI` (MPL-2.0), `Conscrypt` (Apache-2.0), `BouncyCastle` (MIT-style).
