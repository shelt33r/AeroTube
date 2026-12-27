# AeroTube — Product & Technical Specification

**Application ID:** `dev.shelt33r.aerotube` (debug: `dev.shelt33r.aerotube.debug`, minifiedDebug: `dev.shelt33r.aerotube.minified`)  
**Namespace:** `com.hhst.youtubelite`  
**Version:** `4.0.0` (`versionCode = 400`)  
**Platform:** Android (`minSdk 24`, `targetSdk 36`, `compileSdk 36`, JDK 21)  
**Stack:** Kotlin, Jetpack Compose, Media3 (ExoPlayer), MediaServiceCore, OkHttp, Koin, UPnPCast, kotlinx.serialization

---

## 1. Goals & Architecture

AeroTube is an open-source, battery-efficient YouTube client for Android forked from `HydeYYHH/Litube`. It minimizes idle decoder drain, optimizes network buffering, enforces hardware video decoding, and provides a smooth fullscreen browsing experience.

- **Media Engine:** `PlaybackEngine` wraps Media3/ExoPlayer with lifecycle-aware track toggling, surface detachment on `ACTION_SCREEN_OFF`, and background audio handoff.
- **Codec Policy:** `CodecCapabilities` inspects `MediaCodecList` to prioritize hardware `H.264/AVC`, `VP9`, and `H.265/HEVC` decoders while blocking software `AV1` (`libdav1d` / `c2.android.av1.decoder`).
- **Adaptive Buffering:** `AdaptiveLoadControl` adjusts min/max buffer windows via `ConnectivityManager` (`25s–60s` unmetered Wi-Fi, `8s–20s` metered mobile; `bufferForPlaybackMs = 1500`, `bufferForPlaybackAfterRebufferMs = 3000`).
- **UI & Performance:** Jetpack Compose screens (`HomeScreen`, `YouScreen`, `WatchScreen`, `ShortsViewModel`) with isolated draw/semantics progress reads, `500 ms` active UI polling, and cancellation on `ON_STOP` / `ACTION_SCREEN_OFF`.
- **Fullscreen Related Carousel:** Spring-animated `LazyRow` overlay completely detached from composition when closed (`if (isRelatedVisible)`).
- **Shorts Preloading:** `ShortsPreloader` and `ShortsMediaPreloader` manage short-form feed prefetching.
- **Diagnostics:** SHA-256 build fingerprint (`DIAGNOSTIC_BUILD_ID`) and `PlaybackFailureReport` with archived mapping retention (`pruneDiagnosticArchives`).

---

## 2. Testing & CI/CD

- **Tests:** JVM unit tests only (`:app:testDebugUnitTest`). Instrumented UI tests (`androidTest` / `r8AndroidTest`) are removed to keep CI fast and emulator-free.
- **Lint:** `:app:lintDebug` with `abortOnError = true`.
- **Workflow:** `.github/workflows/android.yml`
  - **Triggers:** `workflow_dispatch` and `push: tags: ['v*']`.
  - **Build & Checks:** `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug`.
  - **Output File:** `AeroTube-<versionName>-<short_sha>.apk`
  - **Artifact Name:** `AeroTube-<versionName>-<short_sha>-apk`
  - **No Emulator:** Runs headless on `ubuntu-latest`.

---

## 3. License

GPL-3.0 (see `LICENSE`).
