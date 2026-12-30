# Heckeroid OS — `packages/apps/Settings`

Fork of [`LineageOS/android_packages_apps_Settings`](https://github.com/LineageOS/android_packages_apps_Settings) (`lineage-24.0`) with **Heckeroid OS** Settings customizations for Android 17.

| Field | Value |
| :--- | :--- |
| **Upstream Base** | [`LineageOS/android_packages_apps_Settings`](https://github.com/LineageOS/android_packages_apps_Settings) (`lineage-24.0`) |
| **Branch** | `lineage-24.0` |
| **Checkout Path** | `packages/apps/Settings` |
| **Manifest** | [`its-hecker/heckeroid_android`](https://github.com/its-hecker/heckeroid_android) |

---

## Heckeroid OS Changes on Top of `lineage-24.0`

### Pixel 4 Face Enrollment UI
- Restored Pixel pose-grid face enrollment across both preview paths.
- Curved pose mesh refresh with rounded, legible outer enrollment cells near the poles.
- Centered full-frame preview with stronger captured-pose feedback.

### Spoofing & Play Integrity Hub
- Evolution X Android 17 Spoofing hub with native configuration and Lottie animation.
- Unified Play Integrity settings page that preserves existing configuration.
- PIF configuration controls and Google beta profile-to-device matching.
- Keybox import and fetch flows with detailed chain/revocation/parsing error reporting.
- Native GameProps and TrickyStore configuration controls.

---

## Related Repositories

- [`Heckeroid-OS`](https://github.com/its-hecker/Heckeroid-OS) — Hub README, Heckeroid Lab suite, and build guide
- [`heckeroidos_android_frameworks_base`](https://github.com/its-hecker/heckeroidos_android_frameworks_base) — Backend spoofing, attestation, and compatibility hooks
- [`heckeroid_android`](https://github.com/its-hecker/heckeroid_android) — Top-level manifest
- [`Heckeroid-OS-Coral-Local-Manifest`](https://github.com/its-hecker/Heckeroid-OS-Coral-Local-Manifest) — `coral` local manifest & build script

---

## Credits

Based on [`LineageOS/android_packages_apps_Settings`](https://github.com/LineageOS/android_packages_apps_Settings) with UI ports inspired by Evolution X and Axion. Maintained by [Hecker (`its-hecker`)](https://github.com/its-hecker).
