# Architecture

WiperZ separates **portable, memory-bounded analysis & safety logic** (in Rust) from **native Android UI, permissions, and privileged IPC** (in Kotlin + Jetpack Compose).

## System Overview

```mermaid
flowchart TB
    subgraph UI["Android App (Kotlin + Jetpack Compose M3 Expressive 1.5.0)"]
        Screens["Onboarding · Status · Clean · Analyze · Apps · Purge · Installers · Optimize · History · Settings"]
        Theme["WiperZTheme (OLED #000000 · MaterialExpressiveTheme · Google Sans Flex 3-axis)"]
        VM["MainViewModel + ScanForegroundService (dataSync) + BiometricGate"]
    end

    subgraph Bridge["Typed Boundary"]
        UniFFI["UniFFI 0.33.0 (proc-macro + JNA 5.19.1)"]
        Router["ShizukuManager (Unified Privileged Router)"]
    end

    subgraph Rust["Rust Core (wiperz-core, NDK 28.2, 16 KB aligned)"]
        Scanner["scanner.rs (streaming walkdir, top-N cap)"]
        Rules["rules.rs (temp, thumbnails, empty dirs, orphans)"]
        Dedup["dedup.rs (size -> 64 KiB head/tail -> full BLAKE3)"]
        PurgeInst["purge.rs & installers.rs"]
        Guard["whitelist.rs · planner.rs · executor.rs · shizuku_plan.rs"]
        History["history.rs (JSON-Lines ledger + restore metadata)"]
    end

    subgraph Priv["UID 2000 Privileged Backends (No Root Required)"]
        ADB["BuiltInAdbBackend (libadb-android 3.1.1, loopback 127.0.0.1 TLS/SPAKE2 + NsdManager)"]
        Shizuku["WiperZUserService (External Shizuku / Sui AIDL Binder)"]
    end

    Screens --> VM
    Theme --> Screens
    VM --> UniFFI --> Rust
    VM --> Router
    Router -->|Connected| ADB
    Router -->|Fallback when Shizuku running| Shizuku
    Guard -. "validated package/path specs" .-> Router
```

## Layers

### 1. Rust Core (`core/src/`)
- **`models.rs` / `lib.rs`:** Shared UniFFI records/enums, `CancelToken` (`Arc<AtomicBool>`), `format_bytes`, and `WiperZError` (uses `detail` field so UniFFI generates clean Kotlin `Exception` subclasses without colliding with `Throwable.message`).
- **`scanner.rs`:** Streaming `walkdir` directory analyzer with bounded RAM (aggregates directly into direct-child totals and `FileKind` buckets instead of keeping full file trees in memory). Also includes `find_large_files` (min-heap top-K) and `aggregate_virtual_entries` for paginated privileged `/Android/data` & `/Android/obb` listings.
- **`rules.rs`:** Conservative cleanup scanner matching temp/log/trash junk, regenerable `.thumbnails`, safe empty directories (skipping protected media roots and `.nomedia` dirs), and orphan `/Android/data` & `/Android/obb` directories compared against the installed package list supplied by Kotlin.
- **`dedup.rs`:** Two-stage BLAKE3 duplicate detector—groups by exact file size, compares 64 KiB head/tail partial hashes, and runs streaming 64 KiB full hashes only for surviving collisions.
- **`purge.rs` & `installers.rs`:** Scans configurable roots for stale files and rebuildable dev/build artifacts (`node_modules`, `target`, `.gradle`, `build`, `__pycache__`, `.dart_tool`, `.pytest_cache`, `DerivedData`, `.next`), plus `.apk`/`.apkm`/`.xapk`/`.apks` installer packages.
- **`whitelist.rs`, `planner.rs`, `executor.rs`:** JSON-persisted exact-path & `globset` whitelist, immutable dry-run plan generator (zero mutations when `dry_run == true`), canonical-path boundary verification, symlink escape refusal, and hard OS partition guardrails (`/system`, `/vendor`, `/product`, `/apex`, `/odm`, `/proc`, `/sys`, `/dev`, `/boot`).
- **`shizuku_plan.rs`:** Strict package-name regex validator, scoped-path validator, compile-mode allowlist, and `Safe` / `Caution` / `Critical` risk classifier (dynamically flags the active Launcher, WiperZ itself, Shizuku/Sui, and core Android packages).
- **`history.rs`:** Append-only JSON-Lines ledger (`wiperz_history.jsonl`) storing completed (non-dry-run) runs, `RestoreRecord` entries for uninstalled system apps, restoration state updates, and pretty-printed JSON export.

### 2. Unified Privileged Backend (`app/src/main/java/com/wiperz/app/shizuku/`)
Both backends enforce strict package-name regex validation and storage-prefix allowlists—neither exposes an arbitrary `execShell(String)` API to the UI:
1. **`BuiltInAdbBackend.kt` (Standalone):** Uses `libadb-android 3.1.1` + `conscrypt-android 2.5.3` + `bcpkix-jdk15to18 1.81`. Generates and persists a local 2048-bit RSA keypair and self-signed X.509 certificate (`CN=WiperZ`) under `filesDir/adb_key/`. Uses Android `NsdManager` to auto-discover `_adb-tls-pairing._tcp.` and `_adb-tls-connect._tcp.`, always targeting **`127.0.0.1`**.
2. **`WiperZUserService.kt` (External Shizuku / Sui):** Implements `IWiperZPrivilegedService.aidl` with paginated `listEntries`, `statPath`, `openRead` (`ParcelFileDescriptor` to respect Binder's 1 MB limit), `deleteScopedPath`, `clearAppCache`, `trimCaches`, `uninstallPackage`, `installExistingPackage`, `compilePackage`, `runBgDexopt`, and `forceStopPackage`.
3. **`ShizukuManager.kt`:** Routes every privileged call to `BuiltInAdbBackend` when connected, falling back automatically to external Shizuku/Sui when running and authorized.

### 3. Execution, Security & Android 17 Hardening
- **`ScanForegroundService.kt`:** Hosts long-running operations (BLAKE3 dedup, bulk Clean, `bg-dexopt-job`) under `foregroundServiceType="dataSync"` with a persistent progress + **Cancel** notification bound to the Rust `CancelToken`.
- **`BiometricGate.kt`:** Optional `BIOMETRIC_WEAK | DEVICE_CREDENTIAL` prompt gating destructive bulk actions.
- **Android 17 (API 37) compliance:** `compileSdk = 37` (`compileSdkMinor = 1`), `targetSdk = 37`, `useLegacyPackaging = false`, Rust linked with `-C link-arg=-Wl,-z,max-page-size=16384` (NDK `28.2`), and streaming bounded-memory algorithms to stay well within Android 17's tighter RAM limits.
