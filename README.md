<p align="center"><strong>English</strong> | <a href="README.ru.md">Русский</a></p>

<div align="center">
  <h1>AeroTube</h1>
  <p><img src=".github/assets/header.png" alt="AeroTube"></p>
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
- **Hardware Video Codec Priority (`MediaCodecList`):** Prioritizes hardware-accelerated `H.264 / AVC`, `VP9`, and `H.265 / HEVC` decoders (with `60fps` track support and `1080p60` hardware fallback for non-AV1 codecs) and blocks software `AV1` decoding (`libdav1d` / `c2.android.av1.decoder`) to avoid CPU overheating and rapid battery drain.
- **Adaptive Buffering (`DefaultLoadControl`):** Uses fast startup thresholds (`bufferForPlaybackMs = 500`, `bufferForPlaybackAfterRebufferMs = 1500`) with network-aware buffers via `ConnectivityManager`:
  - **Wi-Fi / unmetered:** `25s–60s` buffer for fewer radio wakeups and better power efficiency.
  - **Mobile / metered:** `8s–20s` streaming buffer for smooth playback without stalling on weaker connections.
- **Faster Startup & Lower Memory Footprint:** Streamlined session initialization and preloading, shared `OkHttpClient` connection pool across core requests, thumbnails, and gallery, `RGB_565` decoding for opaque JPEG thumbnails (`800 px` cap for compact slots and notification artwork), and removed `HomeActivity` retention from `HomeViewModel`.
- **Resilient `HTTP 403` Recovery:** When a client is rejected and the current stream has no backup formats from another client, performs one extra `reExtract` with the rejected client deferred in `AdaptiveClientOrder` instead of immediately showing Retry.
- **Isolated Compose UI & Throttled Polling:** Isolates progress bar reads strictly inside draw/semantics scopes, throttles active UI ticks to `500 ms`, stops UI progress publishing when controls are hidden, and cancels animations/timers on `ON_STOP` and `ACTION_SCREEN_OFF`.

### Playback & Everyday Features
- **Sleep Timer:** Automatically stop playback after a preset duration, custom minutes (`1–1440`), or at the end of the current video.
- **Network Quality Limits:** Configure separate maximum video quality caps for Wi-Fi and mobile data (`Auto` or explicit resolution limits).
- **Audio Offline Cache:** Keep up to `128 MB` of audio tracks cached locally for smoother replay and road listening.
- **Tuned Volume Gestures:** Adjustable volume swipe sensitivity with clamped per-step deltas and bottom-edge protection so vertical gestures do not hijack the related-videos swipe-up.
- **Baseline Profile (`profileinstaller`):** Pre-compiles hot startup paths, activities, navigation, home feed, thumbnails, and player components via ART AOT.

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
- Minified debug application ID: `dev.shelt33r.aerotube.minified`

Prebuilt APKs are automatically published to GitHub Releases on `v*` tags. The repository also includes Fastlane metadata for F-Droid / IzzyOnDroid.

## Attribution & License

AeroTube is licensed under **GPL-3.0** (see [LICENSE](LICENSE)).

This project is a fork of [HydeYYHH/Litube](https://github.com/HydeYYHH/Litube), built on a [fork of MediaServiceCore](https://github.com/HydeYYHH/MediaServiceCore) (the YouTube engine used by [SmartTube](https://github.com/yuliskov/SmartTube)), and inspired by [NewTube](https://github.com/aleixrodriala/newtube). Thanks to all maintainers and contributors of these projects.
