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
3. In WiperZ (Onboarding or **Settings → Wireless Debugging**), tap the **Bell icon** (*Pair via Notification*; long-press any icon to see its tooltip, or tap **ℹ** for inline instructions). Grant **Notifications** and (on Android 17+) **Local Network** when prompted.
4. WiperZ posts a persistent **WiperZ Pairing** notification and opens **Developer options**.
5. Flip **Wireless debugging ON** (check *Always allow on this network* if asked), then **tap the words "Wireless debugging"**.
6. Tap **Pair device with pairing code**. **Leave the popup open.**
7. Swipe down the **notification shade**, tap **Enter code** on the **WiperZ Pairing** notification, type the **6-digit code**, and hit **Send**.
8. WiperZ pairs and **auto-connects** using the detected port!

### Method 2: Manual Entry (Fallback)
If mDNS auto-detection is blocked by your network:
1. Tap the **ℹ** icon on the **Wireless Debugging** card to reveal the manual **Pair port** and **Code** fields (they also appear automatically whenever a pairing port is detected).
2. Note the 5-digit **Connect port** under **IP address & Port** on the Wireless debugging screen.
3. Enter the **Pair port** + **6-digit code** in WiperZ, tap the **Unlock icon** (*Pair*), then enter the **Connect port** and tap the **Link icon** (*Connect*). Tap **Unlink** (*Disconnect*) anytime when connected.

> **After a reboot:** You do **not** need to pair again—just turn **Wireless debugging** back ON, verify the new **Connect port**, and tap the **Link icon** (*Connect*).

### Using WiperZ With a VPN
- **Normal mode features** (scanning, Clean, Analyze, Apps, History) never touch the network and are completely unaffected by VPNs.
- **Pairing & connecting** target loopback (`127.0.0.1`), which stays on Android's `lo` interface and bypasses normal VPN tunnels.
- **mDNS port auto-detection** is protected by two automatic layers in WiperZ:
  1. Holds a non-reference-counted `WifiManager.MulticastLock` so Wi-Fi chips don't drop multicast (`224.0.0.251:5353`) packets.
  2. On Android 14+ (API 34+), binds `NsdManager.discoverServices()` directly to the underlying non-VPN **Wi-Fi `Network`** (`NET_CAPABILITY_NOT_VPN`) so full-tunnel VPNs don't swallow `_adb-tls-*` packets.
- **If a strict lockdown VPN still drops mDNS** *(no pairing port auto-detected)*:
  - Reply with **`<port> <code>`** (for example, `41235 123456` or `41235:123456`) right inside the **WiperZ Pairing** notification—still zero split screen and no need to disable your VPN.
  - Or enable **Allow LAN / Local network bypass** (or exclude **WiperZ** via split tunneling) in your VPN app.
  - Or pause the VPN for ~10 seconds during the one-time pairing, then turn it right back on.
- **Known OS limitation:** If a VPN uses aggressive firewall rules that prevent Android itself from keeping **Wireless debugging** toggled ON, no unrooted app can override that system restriction—pause the VPN briefly while turning Wireless debugging on.

### Quick Troubleshooting
| Symptom | Fix |
| --- | --- |
| **Usage Access / App Usage Data** toggle is greyed out | Tap the greyed-out toggle once, open **App Info → ⋮ → Allow restricted settings**, confirm PIN/fingerprint, then enable Usage Access. *(Or install via `adb install`.)* |
| Android 17 **"Choose a device to connect"** dialog | Grant **Local Network** when tapping **Pair via Notification** or **Auto-Detect Ports** so WiperZ can discover ports cleanly in one step. |
| Pairing fails after switching apps | Use **Pair via Notification**—closing the pairing popup cancels the 6-digit code and rotates the pairing port. |
| Disconnected after rebooting the phone | No re-pairing needed: re-enable **Wireless debugging**, check the new **Connect port**, and tap **Connect**. |
| Active VPN hides the pairing/connect port | Look for the amber VPN tip in WiperZ and reply **`<port> <code>`** in the notification, or allow LAN bypass in your VPN app. |

> **Already using Shizuku or Sui?** You don't need to pair WiperZ separately—tap **Authorize** on the **External Shizuku / Sui (Optional)** card and WiperZ will route privileged actions through it automatically.

## Everyday Workflows

> **Minimal icon UI:** Action buttons use icons across WiperZ to keep screens clean on OLED black. **Long-press any icon** to reveal its tooltip, and tap the **ℹ** (*More info*) icon on cards whenever you want full explanations or setup steps.

- **Clean safely (Dry-run ON by default):** Tap the **Refresh** icon (*Scan*), review categorized candidates, tap the **Shield** icon (*Protect*) on anything you want whitelisted, and tap the **Broom** icon (*Run Preview*) on the floating dock to verify exact paths and skipped items without deleting anything. Toggle **Dry-run preview** OFF only when you're ready to delete.
- **Analyze storage:** Use the **Folders / Large / Duplicates** filter chips and tap **Refresh** (*Scan*). Drill into folders to inspect proportional bars, or run **Duplicates** to detect identical files using two-stage BLAKE3 hashing.
- **Manage User & System Apps:** Filter by **User**, **System**, or **All**. Use the compact icon row per app (**Clear Cache**, **Force Stop**, **Compile**, **Uninstall** in Full mode; **App Info**, **Uninstall** in Normal mode). Check risk badges:
  - **Safe:** user-installed app.
  - **Caution:** non-critical pre-installed system app (removable for the current user via `pm uninstall --user 0`).
  - **Critical:** core OS component, active Launcher, WiperZ itself, or Shizuku/Sui—requires acknowledging the extra warning checkbox before removal.
- **Restore an uninstalled system app:** Open **History** and tap the **Restore** icon on the app's entry (`cmd package install-existing <pkg>`). Note: user apps deleted from the device are removed permanently; only pre-installed system apps can be restored this way.
- **Purge old files & build artifacts:** Open **Status → Purge**, adjust the stale-age slider and dev-artifact toggle, tap **Refresh** (*Scan*), and remove unwanted leftovers.
- **Clean leftover installers:** Open **Status → Installers** and tap **Refresh** (*Scan*) to see `.apk`/`.apkm`/`.xapk`/`.apks` files compared against currently installed versions (`Already installed`, `Older than installed`, `Newer update`).
- **Optimize:** Tap **ℹ** for command details. In Full mode, use the **Broom** icon (*Trim Caches*, `pm trim-caches`) or **Speed** icon (*Run bg-dexopt-job*). In Normal mode, use the **Gear** icon to open system Storage settings.
- **Biometric Lock:** Enable **Settings → Biometric lock** to require fingerprint/face/PIN before destructive Clean or Uninstall actions.
- **Export History:** Open **History** and tap the **Download** icon (*Export JSON*) to save your cleanup ledger as formatted JSON via Android's document picker.
