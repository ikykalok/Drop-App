# Drop v1.0.3

### What's New
- **Major Performance & Smoothness Overhaul:** Eliminated UI-thread bitmap decoding freezes across Settings, About, and the App Icon switcher by downscaling icon previews (`144x144`) and loading all thumbnails/logos asynchronously via Coil.
- **Release Optimization:** Explicitly locked `isDebuggable = false` alongside R8 bytecode optimization for crisp 60/120fps scrolling and instant screen transitions.
- **Permanent Release Signing:** Configured a permanent release signing key across local builds and GitHub Actions so all future updates install cleanly over existing versions without uninstalling.

---

- **App Name:** `Drop`
- **Version:** `v1.0.3`
- **Package ID:** `com.ikykalok.Drop`
