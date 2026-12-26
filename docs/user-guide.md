# User Guide

## First-Launch Setup

1. Launch **WiperZ** and tap **Choose Access Level**.
2. Pick either:
   - **Normal** — works immediately with standard permissions (`All Files Access`, optional `Usage Access`).
   - **Full (Shizuku)** — unlocks deep cache cleaning, `/Android/data` & `/Android/obb` browsing, silent batch uninstall (User & System apps), system-app restore, and ART optimization.

You can switch between modes anytime under **Settings → Access Mode**.

### Fixing Greyed-Out "Usage Access / App Usage Data" (Pixel & Android 13–17)

When you sideload an APK directly (via browser, Files, or Downloads), Android's **Restricted Settings** lock greys out **Usage Access** (`Allow usage tracking`). This is a standard Android security rule—not a WiperZ bug:

1. Open **Grant** on **Usage Access** and tap the greyed-out toggle once (on Android 14–17, this reveals the hidden menu option).
2. Open **Settings → Apps → WiperZ** (or tap **Open App Info** inside WiperZ onboarding).
3. Tap **⋮** (three-dot menu, top-right) → **Allow restricted settings**, then confirm with your fingerprint or PIN.
4. Go back to **Usage Access** → **WiperZ** and turn the toggle **ON**.

> **Tip:** Installing WiperZ via `adb install` bypasses Restricted Settings automatically.

## Setting Up Built-in Wireless Debugging (No Extra App or Split Screen Needed)

WiperZ includes its own loopback Wireless Debugging client—you do **not** need Shizuku or split screen.

### Method 1: Pair via Notification (Recommended — No Split Screen)
1. **Connect to Wi-Fi** (Wireless debugging requires Wi-Fi).
2. **Enable Developer options** *(if hidden)*: **Settings → About phone → tap Build number 7 times**.
3. In WiperZ (Onboarding or **Settings → Built-in Wireless Debugging**), tap **Pair via Notification (Recommended)**. Grant **Notifications** and (on Android 17+) **Local Network** when prompted.
4. WiperZ posts a persistent **WiperZ Pairing** notification and opens **Developer options**.
5. Flip **Wireless debugging ON** (check *Always allow on this network* if asked), then **tap the words "Wireless debugging"**.
6. Tap **Pair device with pairing code**. **Leave the popup open.**
7. Swipe down the **notification shade**, tap **Enter code** on the **WiperZ Pairing** notification, type the **6-digit code**, and hit **Send**.
8. WiperZ pairs and **auto-connects** using the detected port!

### Method 2: Manual Entry (Fallback)
If mDNS auto-detection is blocked by your network:
1. Note the 5-digit **Connect port** under **IP address & Port** on the Wireless debugging screen.
2. Enter the **Pair port** + **6-digit code** in WiperZ, tap **Pair This Device**, then enter the **Connect port** and tap **Connect**.

> **After a reboot:** You do **not** need to pair again—just turn **Wireless debugging** back ON, verify the new **Connect port**, and tap **Connect**.

### Using WiperZ With a VPN
- Normal scanning, cleaning, Analyze, and Apps never use the network and are unaffected by VPNs.
- Pairing and connecting target loopback (`127.0.0.1`), bypassing normal VPN tunnels.
- For mDNS port auto-detection, WiperZ automatically binds `NsdManager` directly to the underlying non-VPN **Wi-Fi `Network`** (Android 14+) and holds a `MulticastLock` while discovering.
- If a strict lockdown VPN still drops mDNS, simply reply with **`<port> <code>`** (for example, `41235 123456` or `41235:123456`) right inside the **WiperZ Pairing** notification—no split screen and no need to disable your VPN.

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
