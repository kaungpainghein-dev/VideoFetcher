# VideoFetcher - Project Documentation
## Rules: 
- always respect the .gitignore rules and never track ignored files (e.g., `local.properties`, `build/`, `.gradle`, `videofetcher.jks`, `key.properties`).
- do not use the `material-icons-extended` library to avoid bloating the APK size. Instead, create custom lightweight XML vector drawables for any missing icons and apply theme colors dynamically in Compose.
- avoid using local databases (like Room or SQLite) to track downloaded files, as they will be wiped on app reinstall. Instead, append a custom signature (e.g., `_vdf`) to downloaded filenames to allow instant recognition via MediaStore queries.
- use Storage Access Framework (SAF) for custom folder selection and persistent file management, and never request `MANAGE_EXTERNAL_STORAGE` to ensure compliance with Google Play policies.
- maintain clean and breathable UI layouts with proper typography hierarchies, using appropriate line heights and compact icon layouts to conserve screen space.
- follow the good UIUX with black and white colors and good typography. You must strictly use the unified `AppTypography` and semantic colors defined in the global theme provider (`Theme.kt`). Never hardcode `fontSize = X.sp` or colors (like `Color.Red`) directly in composables. Instead, reference `MaterialTheme.typography` and `MaterialTheme.colorScheme` to ensure cross-OS consistency (e.g., bypassing MIUI Force-Dark inversion bugs).


## Overview

VideoFetcher is an Android application designed to download videos via URL. It operates via two main features:

1. **In-App Download:** A full Jetpack Compose UI for pasting URLs, tracking downloads, and viewing completed files.
2. **Quick Share:** A transparent activity (bottom sheet) triggered via the Android Share sheet (`Intent.ACTION_SEND`), allowing users to fetch metadata, choose qualities, and download videos directly from other apps without opening the full UI.

The app acts as a robust **Download Manager**, capable of downloading multiple videos in parallel using a queueing system managed by a unified `DownloadService`.

## Core Components

### UI & Activities

- **`MainActivity.kt`**: Main entry point. Hosts the Jetpack Compose UI (`VideoDownloaderUI` in `MainScreen.kt`). Extracts URLs from intents on launch and instantly renders native window backgrounds to prevent UI flashing.
- **`MainScreen.kt`**: Primary 3-tab Compose scaffold (`AppTab`: `HOME`, `FILES`, `SETTINGS`) plus navigation to `BrowserScreen`, `CookieManagementScreen`, `AboutScreen`, and `EngineUpdateDialog`.
  - **`feature/home/ui/HomeScreen.kt`**: URL input (with clipboard paste), Progressive Disclosure X-Ray media card, Video/Audio toggle, resolution/audio format pills, and active download queue.
  - **`feature/files/ui/FilesScreen.kt`**: Displays paused and completed files with pull-to-refresh.
  - **`feature/settings/ui/SettingsScreen.kt`**: Manages appearance, Lightning vs. X-Ray mode, speed/network toggles, custom SAF folder, cookies, engine updates, and `AboutScreen`.
- **`feature/quickshare/QuickDownloadActivity.kt`**: Lightweight, transparent Compose activity handling shared URLs (`Intent.ACTION_SEND`), hosting `QuickShareScreen.kt` and `QuickShareViewModel.kt`.
- **`feature/cookies/`**: `BrowserScreen.kt` (in-app login WebView) and `CookieManagementScreen.kt` (view/clear saved domain cookies).

### Service, DI & Business Logic

- **`AppContainer.kt` / `AppViewModelFactory.kt`**: Manual dependency injection container holding single instances of all managers and repositories (replacing static singletons).
- **`DownloadService.kt`**: Foreground service executing downloads via `YoutubeDL` and `FFmpeg`. Manages up to 3 parallel jobs (`maxParallelDownloads = 3`) plus a pending queue, stages files inside `.vdf_temp/`, supports MP4 video (`b/best` preferring `ext=mp4`/`m4a`), `Best Quality (M4A)`, and `Audio (MP3)` (`320K`/`192K`/`128K`), embeds JPG-converted thumbnails, pre-caches local thumbnails, appends the `_vdf` signature, and scans completed files via `MediaScannerConnection`.
- **`YoutubeDlRequestFactory.kt` / `YoutubeDlManager.kt`**: Builds configured `YoutubeDLRequest` instances (`--no-playlist`, `--no-warnings`, `--buffer-size 64K`, `--force-ipv4` for non-Instagram, optional `--no-check-certificates` / `--force-generic-extractor`, cookies, and User-Agent when authenticated).
- **`EngineUpdateManager.kt`**: Checks GitHub latest `yt-dlp` release tags (with `ghproxy.net` fallback) every 12 hours and updates the `yt-dlp` binary in-app.
- **`CookieManager.kt` / `UserAgentManager.kt`**: Manage Netscape cookies and per-domain User-Agents with internal + SAF backup sync (`.cookies/` and `.useragent/`).
- **`PauseManager.kt`**: Uses `SharedPreferences` to persist paused downloads (URL, title, quality, progress, thumbnail URL) for session recovery.
- **`PermissionManager.kt`**: Manages persistent SAF folder access (primary external storage) and global preferences (`resolution_selection_enabled`, `bypass_ssl_certificate`, `bypass_extractor_check`).
- **ViewModels**: `HomeViewModel`, `FilesViewModel` (with `FilesListState.kt`), `SettingsViewModel`, and `QuickShareViewModel`, backed by `DownloadRepository`, `FileRepository`, and `SettingsRepository`.

### State Management

- **`manager/DownloadManager.kt`**: `AppContainer`-managed class (not a static singleton) exposing `engineState` (`Initializing`, `Idle`, `Error`), `activeDownloads` (`Map<String, DownloadState>` with `Queued`, `Downloading`, `Success`, `Error`, `Cancelled`), `downloadThumbnails`, and `fileRefreshCounter` (with 3s debounce for external `ContentObserver` events).
- **`FilesListState.kt`**: Sealed class managing the downloaded files list lifecycle (`Fetching`, `Success`, `Error`, `Idle`) and `DownloadedFileDetails`.
- **`VideoInfoState`**: Sealed class inside `HomeViewModel` / `QuickShareViewModel` tracking X-Ray metadata fetching (`Idle`, `Fetching`, `Success`, `Error`).

### Build & CI/CD

- **`app/build.gradle.kts`**: JVM target 17 (Java 17), `minSdk 24`, `compileSdk 34` / `targetSdk 34`, Compose compiler `1.5.8`, and ABI splitting (`arm64-v8a`, `armeabi-v7a`).
- **Local Build Script (`manual.bat`)**: Uses `C:\Users\AnyaWalker\Desktop\AndriodStudioCLI` (`android-sdk`, `gradle-8.7\bin\gradle.bat`, `platform-tools\adb.exe`) and `C:/Program Files/Amazon Corretto/jdk21.0.13_1` for setup, debug/release builds (with `-x lintVitalRelease -x lintVitalAnalyzeRelease`), clean, uninstall, and split-APK install.
- **GitHub Actions (`main.yml` & `release.yml`)**: `main.yml` builds signed **release** split APKs (`gradle assembleRelease`) and uploads them as artifacts on every push to `main`. `release.yml` publishes those APKs to a GitHub Release on `v*` tags or manual `workflow_dispatch`.

## Key Libraries Used

- **YoutubeDL-Android**: `io.github.junkfood02.youtubedl-android:library:0.18.1` & `ffmpeg:0.18.1`
- **Jetpack Compose**: BOM `2024.02.01` (Material 3, `material-icons-core`, UI, Activity Compose, Lifecycle ViewModel Compose `2.7.0`)
- **Coil**: `io.coil-kt:coil-compose:2.6.0` for asynchronous thumbnail loading
- **DataStore**: `androidx.datastore:datastore-preferences:1.0.0`
- **Testing**: `junit:junit:4.13.2`

## Developer Guidelines

- **Ignored Files Check:** As per project rules, files such as `local.properties`, `build/`, `.gradle`, `videofetcher.jks`, and `key.properties` are explicitly ignored and should not be tracked or committed.
- **Adding Features:** New download entry points should follow the established pattern: resolve the target URL and quality, then start `DownloadService` with action `"START_DOWNLOAD"` and intent extras (`URL`, `QUALITY`, optional `THUMBNAIL_URL`).
- **UI State:** Access `DownloadManager` via `AppContainer` (injected through `AppViewModelFactory`) and observe `StateFlow`s exposed by ViewModels.

### Architecture & Style Rules

- **Iconography:** Do **NOT** use the `material-icons-extended` library, as it drastically bloats the APK size. If an icon is missing from `material-icons-core`, create a custom lightweight XML vector drawable in `res/drawable/` (e.g., `hi_paste.xml`, `hi_video.xml`, `hi_music.xml`) and apply theme colors dynamically using Compose's `tint` parameter.
- **Stateless File Management:** Avoid local databases (Room/SQLite) to track downloaded files, as they wipe on reinstall. Always append the custom `_vdf` signature (e.g., `video_name_(1080p)_vdf.mp4`) to filenames. This allows the app to recognize its own files instantly via MediaStore.
- **Storage Permissions:** Use Storage Access Framework (SAF) `ACTION_OPEN_DOCUMENT_TREE` for custom folder selection and persistent file management. Never request `MANAGE_EXTERNAL_STORAGE` to guarantee strict Google Play compliance.
- **UI/UX Typography & Layouts:** Maintain clean, breathable visual hierarchies. All typography must strictly use the unified `AppTypography` defined in `Theme.kt` (accessed via `MaterialTheme.typography`) to ensure consistent `lineHeight` ratios globally. For list items (like download cards), prefer compact horizontal icon layouts over bulky vertical text buttons to conserve screen real estate.
