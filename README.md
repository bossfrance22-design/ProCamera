# ProCamera

![Kotlin](https://img.shields.io/badge/Kotlin-1.9%2B-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![CameraX & Camera2](https://img.shields.io/badge/CameraX%20%2B%20Camera2-Android-3DDC84?logo=android&logoColor=white)
![Release](https://img.shields.io/badge/Release-v1.0-brightgreen)

**ProCamera** (`com.frances.procamera`) is an Android camera application built with **Kotlin**, **Jetpack Compose**, **CameraX**, and **Camera2 interop** for hands-on still photography and video recording. It pairs a live viewfinder with manual exposure and focus tools, lens-aware zoom controls, RAW capture support, real-time shooting aids, and custom presets.

> [!IMPORTANT]
> Before hitting that fork button, consider making a pull request instead :)

---

## Table of Contents

- [Features](#-features)
- [Getting Started](#-getting-started)
- [Usage](#-usage)
- [Hardware & Capability Notes](#-hardware--capability-notes)

---

## ✨ Features

- **Photo & Video Capture**
  - Switch between **Photo** (`4:3` and `16:9` aspect ratios) and **Video** (`720p` and `1080p` quality options).
  - Video recording includes **pause/resume**, an elapsed recording timer, and front-camera mirroring.
  - Includes shutter sound feedback, shutter flash animation, front-camera screen flash, swipe-right-to-burst photo capture, self-timer (`3 s` / `10 s`), and a last-capture thumbnail shortcut.
- **Multi-Lens Zoom Bar**
  - Discovers available front and rear lenses and maps zoom stops above the **Photo** and **Video** mode selector.
  - Highlights the active zoom stop with a **30%-opacity circle** while supporting tap selection, scrubbing, and pinch-to-zoom gestures.
- **AE/AF Lock & Pro Controls**
  - Toggle **AE / AF Lock** and tap-to-focus/metering on the preview.
  - Adjust manual exposure (ISO and shutter speed), exposure compensation (`EV`), manual focus distance, **focus peaking** edge highlighting, **zebra stripes** for highlight clipping warnings, white balance modes, and a live luminance histogram.
  - Save and load **custom presets** across sessions (tap to apply, long-press to save).
- **RAW Capture & Overlays**
  - Supports `RAW` (`.dng`) and `RAW+JPEG` capture into `Pictures/ProCamera` on supported lenses.
  - Includes `3x3`, `4x4`, `Golden`, and `Center` composition grids, orientation-aware toolbar icons, and a hardware **Info** view.

---

## 🚀 Getting Started

1. Clone or open the project in **Android Studio** and let Gradle sync (`CameraX`, `Jetpack Compose`, `Material 3`, and `AndroidX Activity`).
2. Connect a physical Android device with camera hardware.
3. Build and run `MainActivity`, then grant **Camera** permission (and **Microphone** permission when recording video with audio).

---

## 🎮 Usage

- **Top Toolbar:** Tap icons to change aspect ratio or video resolution, flash/torch mode, self-timer, `RAW` / `RAW+JPEG` mode, composition grids and live histogram visibility, **Pro** settings, or hardware **Info**.
- **Viewfinder & Bottom Controls:** Tap to focus and meter, pinch to zoom, use the zoom bar above **Photo** and **Video**, tap the shutter to capture, or slide right and hold for burst mode.
- **Pro Panel:** Toggle **AE / AF Lock**, **Focus peaking**, and **Zebra stripes**, tune exposure/focus/white balance, and tap or long-press preset chips to load or save configurations.

---

## 📱 Hardware & Capability Notes

- Availability of manual sensor controls (ISO/shutter), manual focus distance, multi-lens switching, and `RAW` (`.dng`) output depends on your device's Camera2 hardware level and individual sensor capabilities.
- Use the **Info** screen in the top toolbar to inspect the camera characteristics and lenses detected on your device.
