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

## Setting Up Built-in Wireless Debugging (No Extra App Needed)

WiperZ includes its own loopback Wireless Debugging client—you do **not** need to install Shizuku separately.

1. **Connect to Wi-Fi** (Android will not enable Wireless debugging over mobile data alone).
2. **Enable Developer options** *(if you don't see it yet)*: open **Settings → About phone** and tap **Build number** 7 times, then confirm your PIN.
3. In **WiperZ** (Onboarding or **Settings → Built-in Wireless Debugging**), tap **Developer Options**.
4. Scroll to **Wireless debugging** and flip the switch **ON**. If prompted *"Allow wireless debugging on this network?"*, check **Always allow on this network** and tap **Allow**.
5. **Tap the text "Wireless debugging"** (not just the switch) to open its sub-screen.
6. **Keep both apps visible with Split Screen** *(recommended)*: swipe up slightly, tap the app icon above Settings → **Split top**, and pick **WiperZ** on the bottom. Closing the pairing popup cancels the code and rotates the port.
7. Under **IP address & Port** on the Wireless debugging screen, note the 5-digit number after the colon (`:`)—that is your **Connect port** (e.g., `192.168.1.42:37421` → `37421`).
8. Tap **Pair device with pairing code** to show the 6-digit code and its **different** 5-digit **Pair port**.
9. In WiperZ, check the auto-filled **Pair port** (or tap **Rescan Ports** / type it manually), enter the **6-digit code**, and tap **Pair This Device**.
10. Once WiperZ says *Paired! Now tap Connect*, confirm the **Connect port** from step 7 and tap **Connect**.

> **After a reboot:** You do **not** need to pair again—just turn **Wireless debugging** back ON, verify the new **Connect port**, and tap **Connect**.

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
