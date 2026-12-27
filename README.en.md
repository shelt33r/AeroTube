[Русский](README.md) | **English**

<div align="center">
  <h1><img src=".github/assets/icon.png" alt="AeroTube icon" width="96" height="96"><br>AeroTube</h1>
  <p>An open-source, battery-efficient YouTube client for Android built with Kotlin, Jetpack Compose, Media3, and MediaServiceCore.</p>

  <p>
    <a href="https://github.com/shelt33r/AeroTube/releases"><img src=".github/assets/download-github.svg" alt="Get it on GitHub" width="206" height="80"></a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/package-dev.shelt33r.aerotube-0F766E?style=flat-square" alt="AeroTube package">
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square" alt="Android 7.0 or later">
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-596273?style=flat-square" alt="GPL v3 license"></a>
  </p>
</div>

**AeroTube** (`dev.shelt33r.aerotube`, [github.com/shelt33r/AeroTube](https://github.com/shelt33r/AeroTube)) is an independent fork of [HydeYYHH/Litube](https://github.com/HydeYYHH/Litube) focused on lower battery consumption, adaptive playback buffering, and smoother fullscreen navigation. Because it uses its own application ID (`dev.shelt33r.aerotube` / `dev.shelt33r.aerotube.debug`) and `FileProvider` authorities, AeroTube can be installed side by side with the original Litube.

## Key Optimizations & Features

### Battery-Drain Fixes
- **Background & Screen-Off Video Disable:** Immediately disables the video track in ExoPlayer (`setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)`) and detaches the video surface on `Intent.ACTION_SCREEN_OFF` or when moving to background audio playback, preventing idle video decoder drain. Video restores automatically when returning to the foreground.
- **Hardware Video Codec Priority (`MediaCodecList`):** Prioritizes hardware-accelerated `H.264 / AVC`, `VP9`, and `H.265 / HEVC` decoders and blocks software `AV1` decoding (`libdav1d` / `c2.android.av1.decoder`) to avoid CPU overheating and rapid battery drain.
- **Adaptive Buffering (`DefaultLoadControl`):** Uses fast startup thresholds (`bufferForPlaybackMs = 1500`, `bufferForPlaybackAfterRebufferMs = 3000`) with network-aware buffers via `ConnectivityManager`:
  - **Wi-Fi / unmetered:** `25s–60s` buffer for fewer radio wakeups and better power efficiency.
  - **Mobile / metered:** `8s–20s` streaming buffer for smooth playback without stalling on weaker connections.
- **Battery Saver Mode:** Toggle in Playback settings to cap video resolution at `1080p30` / `720p`.
- **Isolated Compose UI & Throttled Polling:** Isolates progress bar reads strictly inside draw/semantics scopes, throttles active UI ticks to `500 ms`, stops UI progress publishing when controls are hidden, and cancels animations/timers on `ON_STOP` and `ACTION_SCREEN_OFF`.

### Fullscreen Related Videos Carousel
- Open related videos directly in landscape fullscreen via the **Related videos** button in the bottom bar or by swiping up near the bottom edge.
- Smooth spring-animated translucent `LazyRow` showing `16:9` thumbnails with duration badges, up to 2-line titles, and channel names.
- Pauses controls auto-hide while open; dismisses on swipe down or tapping outside; completely removed from the composition tree when closed (`if (isRelatedVisible)`).
- Switching videos happens seamlessly without leaving fullscreen.

## Build from Source

Use **JDK 21**, **Android SDK Platform 36**, and **Build Tools 36.0.0**.

```sh
git clone https://github.com/shelt33r/AeroTube.git
cd AeroTube
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

- Release application ID: `dev.shelt33r.aerotube`
- Debug application ID: `dev.shelt33r.aerotube.debug`

## Attribution & License

AeroTube is licensed under **GPL-3.0** (see [LICENSE](LICENSE)).

This project is a fork of [HydeYYHH/Litube](https://github.com/HydeYYHH/Litube), built on a [fork of MediaServiceCore](https://github.com/HydeYYHH/MediaServiceCore) (the YouTube engine used by [SmartTube](https://github.com/yuliskov/SmartTube)), and inspired by [NewTube](https://github.com/aleixrodriala/newtube). Thanks to all maintainers and contributors of these projects.
