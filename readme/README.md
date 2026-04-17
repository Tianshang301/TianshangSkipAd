# TianshangSkipAd

<p align="center">
  <a href="https://github.com/Tianshang301/TianshangSkipAd/releases">
    <img src="https://img.shields.io/github/v/release/Tianshang301/TianshangSkipAd?include_prereleases&label=Release" alt="Release">
  </a>
  <a href="https://github.com/Tianshang301/TianshangSkipAd/releases">
    <img src="https://img.shields.io/github/downloads/Tianshang301/TianshangSkipAd/total" alt="Downloads">
  </a>
  <a href="https://github.com/Tianshang301/TianshangSkipAd/blob/main/LICENSE">
    <img src="https://img.shields.io/github/license/Tianshang301/TianshangSkipAd" alt="License">
  </a>
  <a href="https://android-studio.google.cn/">
    <img src="https://img.shields.io/badge/platform-Android-brightgreen" alt="Platform">
  </a>
</p>

> An Android Accessibility Service that automatically skips ads during app startup

## Features

- 🎯 **Simple & Reliable** - Only detects skip keywords and clicks directly
- ⚡ **Startup Window Detection** - Only detects during app startup (2 seconds)
- 🛡️ **Low Misclick Rate** - Minimal keywords reduce false positives
- 🔒 **Privacy First** - All processing is done locally
- 📱 **Minimal Battery Usage** - Only runs during app startup

## How It Works

The service monitors app launches and detects skip buttons only during a **2-second startup window**:

```
1. Listen for TYPE_WINDOW_STATE_CHANGED (app switch detected)
2. Start 2-second detection window
3. After 300ms delay, search for skip buttons
4. If found → click → close window
5. If not found → retry up to 3 times (500ms interval)
6. After 2 seconds → stop detection completely
```

## Supported Keywords

| Keyword | Language |
|---------|----------|
| 跳过 | Chinese (Simplified) |
| 跳過 | Chinese (Traditional) |
| SKIP | English |
| skip | English |

## Why This Design

- **Minimal keywords** = fewer false positives
- **Startup window only** = won't click normal UI buttons
- **Simple logic** = fast and reliable
- **No scoring system** = direct click when matched

## Installation

1. Download the latest APK from [Releases](https://github.com/Tianshang301/TianshangSkipAd/releases)
2. Install on your Android device
3. Open app → Grant Accessibility permission
4. Enable the service in system settings

## Building from Source

```bash
# Clone the repository
git clone https://github.com/Tianshang301/TianshangSkipAd.git
cd TianshangSkipAd

# Build debug APK
./gradlew assembleDebug
```

## Usage Notes

- The service only activates when you switch to another app
- Detection runs for 2 seconds after each app launch
- If a skip button is found, it will be clicked automatically
- No configuration needed - works out of the box

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

<p align="center">
  Made with ❤️ by TianshangSkipAd
</p>