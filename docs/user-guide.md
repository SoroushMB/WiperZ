# User Guide

## First-Launch Setup

1. Launch **WiperZ** and tap **Choose Access Level**.
2. Pick either:
   - **Normal** — works immediately with standard permissions (`All Files Access`, optional `Usage Access`).
   - **Full (Shizuku)** — unlocks deep cache cleaning, `/Android/data` & `/Android/obb` browsing, silent batch uninstall (User & System apps), system-app restore, and ART optimization.

You can switch between modes anytime under **Settings → Access Mode**.

## Setting Up Built-in Wireless Debugging (No Extra App Needed)

1. Choose **Full (Shizuku)** in Onboarding or Settings.
2. Tap **Developer Options** and enable **Wireless debugging** (requires Wi-Fi on Android 11+).
3. Tap **Pair device with pairing code** inside Android's Wireless debugging screen.
4. Return to WiperZ (or use split screen): the **Pair port** and **Connect port** auto-fill via mDNS (tap **Rescan Ports** if needed, or enter them manually).
5. Enter the **6-digit code** and tap **Pair This Device**.
6. Once paired, tap **Connect**. You only need to pair once per device; after a reboot, simply turn Wireless debugging back on and tap **Connect**.

> **Already using Shizuku or Sui?** You don't need to pair WiperZ separately—tap **Authorize** on the **External Shizuku / Sui (Optional)** card and WiperZ will route privileged actions through it automatically.

## Everyday Workflows

- **Clean safely (Dry-run ON by default):** Tap **Scan**, review categorized candidates, tap **Protect** on anything you want whitelisted, and tap **Run Preview** to verify exact paths and skipped items without deleting anything. Toggle **Dry-run preview** OFF only when you're ready to delete.
- **Analyze storage:** Use the **Folders / Large / Duplicates** button group. Drill into folders to inspect proportional bars, or run **Duplicates** to detect identical files using two-stage BLAKE3 hashing.
- **Manage User & System Apps:** Filter by **User**, **System**, or **All**. Check risk badges:
  - **Safe:** user-installed app.
  - **Caution:** non-critical pre-installed system app (removable for the current user via `pm uninstall --user 0`).
  - **Critical:** core OS component, active Launcher, WiperZ itself, or Shizuku/Sui—requires acknowledging the extra warning checkbox before removal.
- **Restore an uninstalled system app:** Open **History** and tap **Restore** on the app's entry (`cmd package install-existing <pkg>`). Note: user apps deleted from the device are removed permanently; only pre-installed system apps can be restored this way.
- **Purge old files & build artifacts:** Open **Status → Purge**, adjust the stale-age slider and dev-artifact toggle, scan, and remove unwanted leftovers.
- **Clean leftover installers:** Open **Status → Installers** to see `.apk`/`.apkm`/`.xapk`/`.apks` files compared against currently installed versions (`Already installed`, `Older than installed`, `Newer update`).
- **Optimize:** In Full mode, run **Trim Caches** (`pm trim-caches`) or **Run bg-dexopt-job** (`cmd package bg-dexopt-job`). In Normal mode, use the guided Storage settings shortcut.
- **Biometric Lock:** Enable **Settings → Biometric lock** to require fingerprint/face/PIN before destructive Clean or Uninstall actions.
- **Export History:** Open **History → Export** to save your entire cleanup ledger as formatted JSON via Android's document picker.
