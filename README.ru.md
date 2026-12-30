<p align="center"><a href="README.md">English</a> | <strong>Русский</strong></p>

<div align="center">
  <h1>AeroTube</h1>
  <p><img src=".github/assets/header.png" alt="AeroTube"></p>
  <p>Открытый и энергоэффективный YouTube-клиент для Android на Kotlin, Jetpack Compose, Media3 и MediaServiceCore.</p>

  <p>
    <a href="https://github.com/shelt33r/AeroTube/releases"><img src=".github/assets/download-github.svg" alt="Get it on GitHub" width="206" height="80"></a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/package-dev.shelt33r.aerotube-0F766E?style=flat-square" alt="AeroTube package">
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square" alt="Android 7.0 or later">
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-596273?style=flat-square" alt="GPL v3 license"></a>
  </p>
</div>

**AeroTube** (`dev.shelt33r.aerotube`, [github.com/shelt33r/AeroTube](https://github.com/shelt33r/AeroTube)) — независимый форк [HydeYYHH/Litube](https://github.com/HydeYYHH/Litube) с упором на снижение расхода батареи, адаптивную буферизацию и удобную навигацию в полноэкранном режиме. Благодаря собственному `applicationId` (`dev.shelt33r.aerotube` / `dev.shelt33r.aerotube.debug`) и `FileProvider`, AeroTube можно устанавливать параллельно с оригинальным Litube.

## Основные оптимизации и возможности

### Снижение расхода батареи
- **Отключение видео в фоне и при выключенном экране:** мгновенно отключает видеодорожку в ExoPlayer (`setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)`) и отсоединяет видеоповерхность по `Intent.ACTION_SCREEN_OFF` или при переходе в фоновое аудиовоспроизведение. При возврате на экран видео восстанавливается автоматически.
- **Приоритет аппаратных видеокодеков (`MediaCodecList`):** выбирает аппаратные декодеры `H.264 / AVC`, `VP9` и `H.265 / HEVC` (с поддержкой дорожек `60fps` и fallback до `1080p60` для не-AV1 кодеков) и блокирует программное декодирование `AV1` (`libdav1d` / `c2.android.av1.decoder`), исключая перегрев CPU и быстрый разряд.
- **Адаптивная буферизация (`DefaultLoadControl`):** быстрый старт (`bufferForPlaybackMs = 500`, `bufferForPlaybackAfterRebufferMs = 1500`) и учёт типа сети через `ConnectivityManager`:
  - **Wi-Fi / безлимитная сеть:** буфер `25–60 с` для более редких пробуждений радиомодуля.
  - **Мобильная / лимитная сеть:** буфер `8–20 с` для плавного воспроизведения без лишних подвисаний.
- **Ускоренный старт и экономия памяти:** оптимизирована инициализация сессии и предзагрузка, общий пул `OkHttpClient` переиспользуется между клиентом, превью и галереей, непрозрачные JPEG-превью декодируются в `RGB_565` (с лимитом `800 px` для компактных карточек и уведомлений), устранён захват `HomeActivity` в `HomeViewModel`.
- **Устойчивое восстановление при `HTTP 403`:** при отказе клиента и отсутствии резервных форматов внутри текущего потока выполняется дополнительный `reExtract` с уже отложенным в `AdaptiveClientOrder` клиентом вместо показа экрана «Retry».
- **Изоляция Compose UI и редкий опрос прогресса:** чтение прогресса вынесено в draw/semantics scopes, тики UI ограничены `500 мс`, при скрытых элементах управления публикация прогресса останавливается, а анимации и таймеры отменяются на `ON_STOP` и `ACTION_SCREEN_OFF`.

### Воспроизведение и удобство
- **Таймер сна:** автоматическая остановка воспроизведения по пресету, произвольному времени (`1–1440` мин) или в конце текущего видео.
- **Лимиты качества по сети:** отдельные ограничения максимального разрешения для Wi-Fi и мобильного интернета (`Авто` или фиксированный предел).
- **Офлайн-кэш аудио:** локальное кэширование до `128 МБ` аудиодорожек для плавного повторного воспроизведения и прослушивания в дороге.
- **Настраиваемые жесты громкости:** регулируемая чувствительность свайпа с ограничением шага и защитой нижней зоны экрана, чтобы жест громкости не перехватывал свайп похожих видео.
- **Baseline Profile (`profileinstaller`):** ART AOT прекомпиляция горячих путей запуска, активити, навигации, ленты, превью и плеера.

### Карусель похожих видео в полноэкранном режиме
- Открывается в ландшафтном fullscreen кнопкой **Related videos** в нижней панели или свайпом вверх от нижнего края.
- Полупрозрачный `LazyRow` с spring-анимацией: превью `16:9` с длительностью, до 2 строк названия и именем канала.
- При открытии ставит на паузу автоскрытие контролов; закрывается свайпом вниз или тапом вне панели и полностью удаляется из дерева композиции (`if (isRelatedVisible)`).
- Переключение между видео происходит бесшовно без выхода из fullscreen.

## Сборка из исходников

Требуются **JDK 21**, **Android SDK Platform 36** и **Build Tools 36.0.0**.

```sh
git clone https://github.com/shelt33r/AeroTube.git
cd AeroTube
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

В Windows PowerShell:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

- Release `applicationId`: `dev.shelt33r.aerotube`
- Debug `applicationId`: `dev.shelt33r.aerotube.debug`
- Minified debug `applicationId`: `dev.shelt33r.aerotube.minified`

Готовые APK публикуются автоматически через GitHub Releases по тегам `v*`. Репозиторий также содержит метаданные Fastlane для каталогов F-Droid / IzzyOnDroid.

## Благодарности и лицензия

AeroTube распространяется по лицензии **GPL-3.0** (см. [LICENSE](LICENSE)).

Проект является форком [HydeYYHH/Litube](https://github.com/HydeYYHH/Litube), использует [форк MediaServiceCore](https://github.com/HydeYYHH/MediaServiceCore) (движок YouTube из [SmartTube](https://github.com/yuliskov/SmartTube)) и вдохновлён [NewTube](https://github.com/aleixrodriala/newtube).
