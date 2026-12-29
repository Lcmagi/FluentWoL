# FluentWoL

A modern, lightweight **Wake-on-LAN (WoL)** Android app built with **Kotlin**, **Jetpack Compose**, and **Jetpack Glance**, combining **Microsoft Fluent 2** visual craft with **Miuix-inspired** adaptive ergonomics for standard phones, foldables, and tablets.

---

## Features

- **Universal Adaptive Layouts**
  - **Phones & Folded Cover Screens**: Clean single-column swipeable workspace with a centered, scroll-morphing floating capsule bottom bar and edge-to-edge progressive top status-bar blur.
  - **Unfolded Foldables & Tablets**: Collapsible top floating pill bar ↔ expandable floating left sidebar with equal-height multi-column control & telemetry cards.
  - **Half-Opened Tabletop Mode**: Split top wake control & bottom device list / inline scanner.
- **Reliable Wake-on-LAN & Smart NIC Routing**
  - Smart Wi-Fi binding (`ConnectivityManager.bindSocket` + directed subnet broadcast) to prevent dual-5G cellular misfires.
  - Explicit physical/virtual NIC selection and System Default route for remote DDNS / VPN wake.
  - Optional **SecureOn** (4/6-byte hex) password support.
- **Automatic IP Discovery & Online Status Probe**
  - Auto-resolves device IPv4 addresses from MAC & hostname via **NetBIOS (UDP:137 Name Query & NBSTAT)**, mDNS/DNS, and neighbor cache—no static IP required.
  - Hybrid ICMP Ping + TCP port probe (RDP `3389`, SMB `445`, SSH `22`, etc.) with post-wake polling.
- **Inline LAN Device Scanner**
  - Fast concurrent `/24` subnet scan directly inside the Scan tab (no modal popups) with hostname, IP, open port, and NetBIOS hardware MAC extraction.
- **Responsive Home Screen Widgets (Jetpack Glance)**
  - **Single-Device Widget**: Adapts smoothly from `1×1` mini tile, `2×1`/`4×1` bar to `2×2+` card.
  - **Multi-Device Panel Widget**: Responsive grid with one-tap wake and live status refresh.
- **Theming & 6-Language Localization**
  - **Light**, **Sculpted Obsidian Dark**, and **Follow System** modes paired with **6 curated color palettes** (*Azure, Emerald, Violet, Amber, Rose, Slate*).
  - Instant in-app switching across **6 languages**: 中文, English, Español, Русский, Français, 日本語 (+ Follow System).

---

## Build from Source

### Requirements
- JDK 17
- Android SDK (API 35)

### Commands
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release APK (uses debug key if keystore.properties is not provided)
./gradlew assembleRelease
```

To sign release builds with your own keystore, create a `keystore.properties` file in the project root (ignored by git):
```properties
storeFile=your-release.jks
storePassword=your-store-password
keyAlias=your-alias
keyPassword=your-key-password
```

---

## License

[MIT](./LICENSE)
