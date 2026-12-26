# Design Decisions

This log records the major architectural and product choices made while building WiperZ, the alternatives considered, and why each decision won.

## 1. Kotlin + Compose M3 Expressive UI + Rust Core (UniFFI)
- **Considered:** Pure Rust UI (`egui`/`iced`/`slint`) vs. pure Kotlin/Compose vs. hybrid Kotlin/Compose + Rust core.
- **Decision:** **Hybrid Kotlin/Compose (Material 3 `1.5.0` Expressive) + Rust core (`wiperz-core`) via UniFFI `0.33.0`.**
- **Why:** Pure Rust UI toolkits do not provide official Material 3 Expressive components, `MotionScheme.expressive()`, or full Android variable-font axis rendering (`ROND`, `opsz`, `wght`). Pure Kotlin would sacrifice fast streaming Rust filesystem/BLAKE3 traversal and a portable core crate. UniFFI proc-macros keep bindings generated directly from Rust without drifting `.udl` files.

## 2. Normal vs. Full Mode (Prompted Explicitly)
- **Considered:** Standard-only permissions vs. elevated-only vs. prompted tiered access (**Normal** vs. **Full**).
- **Decision:** **Prompt users on first launch (and allow switching anytime in Settings) between Normal and Full Mode.**
- **Why:** Casual users can analyze storage, find duplicates, and clean shared-storage junk immediately with zero Developer Options setup, while power users opt into deep cache clearing, `/Android/data` access, system-app uninstall/restore, and ART optimization.

## 3. Built-in Wireless Debugging Backend Instead of Bundling `shizuku.apk`
- **Considered:** (a) Bundling `shizuku.apk` inside `assets/` and installing on demand, (b) requiring users to install Shizuku separately, (c) embedding a built-in Wireless Debugging ADB client directly in WiperZ.
- **Decision:** **(c) Built-in Wireless Debugging via `libadb-android 3.1.1` (while keeping external Shizuku/Sui compatible).**
- **Why:** Bundling third-party APKs inflates size, triggers Play Protect / "Install Unknown Apps" friction, and violates F-Droid reproducibility. Direct loopback TLS 1.3 / SPAKE2 pairing inside WiperZ gives a true single-APK experience with zero hidden-API `app_process` breakage on Android 17, and `libadb-android` is dual-licensed GPL-3.0-or-later / Apache-2.0.

## 4. UID 2000 (`shell`) Baseline — No Root Mode in v1
- **Decision:** Target plain UID 2000 `shell` privileges across both `BuiltInAdbBackend` and `WiperZUserService`.
- **Why:** Gives identical, predictable behavior across unrooted Wireless Debugging, Shizuku, and Sui without maintaining a separate root backend. OEM-restricted internal cache clears degrade honestly to `/Android/data/<pkg>/cache` + global `pm trim-caches`.

## 5. Full Control Over User & System Apps (With Informed Consent)
- **Considered:** Hiding system apps / restricting uninstall to user apps vs. full control with clear risk signaling.
- **Decision:** **Allow managing and uninstalling both User and System apps** (`pm uninstall --user 0`), while displaying `Safe` / `Caution` / `Critical` badges, requiring a second explicit acknowledgment checkbox for `Critical` OS packages (Launcher, SystemUI, Telephony, WebView, WiperZ, Shizuku/Sui), and logging `RestoreRecord` entries for one-tap `cmd package install-existing <pkg>` restore in **History**.
- **Why:** Matches the project's core goal—users retain real control over their own devices and understand exactly what they are doing.

## 6. Committed Offline Font + Pinned Unused Axes
- **Decision:** Commit `google_sans_flex.ttf` + `OFL-GoogleSansFlex.txt` directly in the repository (zero runtime font downloads, F-Droid reproducible) and pin unused `slnt=0` & `wdth=100` axes via `fonttools`.
- **Why:** Cut raw font size from `3.73 MB` to `0.73 MB` (`1.73 MB` → `0.34 MB` compressed) with all 686 glyphs and every active variable axis (`opsz`, `wght`, `ROND`) preserved identically.

## 7. Inlined 32 Vector Icons Instead of `material-icons-extended`
- **Decision:** Extract exact bytecode vector paths for the 32 used `Icons.Rounded.*` icons into `WiperZIcons.kt` (with `ArrowBack` set to `autoMirror = true`) and drop `androidx.compose.material:material-icons-extended`.
- **Why:** Eliminated `11,398` unused icon classes (`40.40 MB` debug DEX) and sped up builds without changing a single pixel.

## 8. Things Intentionally Kept
- **`conscrypt-android` (`2.01 MB` arm64 / `2.39 MB` x86_64):** Keeps TLS 1.3 `exportKeyingMaterial` working reliably in `libadb-android` without brittle hidden-API bypasses.
- **Rust stack unwinding (no `panic = "abort"`):** UniFFI relies on `catch_unwind` to surface unexpected Rust panics as catchable Kotlin exceptions rather than crashing the process.
- **`useLegacyPackaging = false`:** Required for Android 17 / 16 KB direct APK mmap; keeps on-device installed storage smaller by avoiding duplicate extraction.
- **License (`GPL-3.0-or-later`):** Matches upstream Mole and ensures forks remain open source.

## 9. Inline `RemoteInput` Notification Pairing (No Split Screen)
- **Problem:** Some devices don't support split screen (or users prefer not to use it), and closing Android's *"Pair device with pairing code"* popup cancels the code and rotates the pairing port.
- **Decision:** Add `WirelessPairingService` posting a persistent `IMPORTANCE_HIGH` notification with an inline `RemoteInput` reply field and auto-connect logic, matching Shizuku's proven UX while keeping manual entry as a fallback.

## 10. VPN-Resilient mDNS Discovery & `<port> <code>` Fallback
- **Problem:** Full-tunnel VPNs without LAN bypass can drop multicast mDNS packets (`224.0.0.251:5353`), stalling port auto-detection even though `127.0.0.1` loopback pairing/connect still bypasses the VPN tunnel.
- **Considered:** Blindly scanning all ~28k ephemeral loopback TCP ports vs. binding NSD to Wi-Fi + accepting `<port> <code>` inline.
- **Decision:** Bind `NsdManager` directly to the underlying non-VPN `TRANSPORT_WIFI` `Network` (API 34+), hold a `WifiManager.MulticastLock`, detect `TRANSPORT_VPN` to display transparent UI guidance, and accept `<port> <code>` / `<port>:<code>` right inside the pairing notification when strict lockdown VPNs still block mDNS. Rejected blind port scanning (slow, noisy, unreliable).

## 11. On-Demand `ACCESS_LOCAL_NETWORK` Discovery on Android 17 (API 37)
- **Problem:** Real Pixel 7 (Android 17) testing revealed that eagerly calling `NsdManager.discoverServices()` twice upon opening **Grant permissions** without `ACCESS_LOCAL_NETWORK` triggered **two stacked system `"Choose a device to connect"` dialogs** directly over `All Files Access`.
- **Decision:** Declare `android.permission.ACCESS_LOCAL_NETWORK` and defer mDNS discovery on API 37+ until the user explicitly taps **Auto-Detect Ports** or **Pair via Notification**.

## 12. Real-Device Safety & Layout Hardening
- **Standard empty-dir exclusion (`STANDARD_EMPTY_DIRS`):** Emulator testing showed `Download`, `Recordings`, and `Android/media` being listed as empty-dir candidates; added them and other standard Android top-level directories to the exclusion list in `rules.rs`.
- **Responsive layout at Pixel display/font scales:** Real Pixel 7 testing surfaced text/button squeezing in `PermissionCard`, `External Shizuku`, `WirelessDebuggingCard`, `AppsScreen` header, and `AnalyzeScreen`'s `ButtonGroup`; fixed with stacked action rows, `Modifier.weight(1f)` + circular `FilledTonalIconButton`, and 3 always-visible `FilterChip`s (`Folders`, `Large`, `Duplicates`).
