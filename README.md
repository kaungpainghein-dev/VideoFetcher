
  
<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="96" alt="VideoFetcher Logo" />
  <h1>VideoFetcher</h1>
  <p>A 100% local, private Android video &amp; audio downloader powered by an updatable <code>yt-dlp</code> engine and <code>FFmpeg</code>.</p>
  <p>
    <a href="https://github.com/yt-dlp/yt-dlp"><img src="https://img.shields.io/badge/Powered_by-yt--dlp-000000?style=flat&logo=youtube&logoColor=FF0000" alt="yt-dlp" /></a>
    <a href="https://opensource.org/licenses/MIT"><img src="https://img.shields.io/badge/License-MIT-333333?style=flat" alt="License: MIT" /></a>
    <img src="https://img.shields.io/badge/Platform-Android-000000?style=flat&logo=android&logoColor=3DDC84" alt="Android" />
  </p>
</div>

<p align="center">
  <img src="assets/home(light).png" width="190" alt="Home (Light)" />
  <img src="assets/home(dark).png" width="190" alt="Home (Dark)" />
  <img src="assets/QuickShareTab.png" width="190" alt="Quick Share" />
  <img src="assets/filesTab.png" width="190" alt="Files Tab" />
</p>

VideoFetcher was built for the community of privacy seekers. In a world full of tracking and subscriptions, tools like this should be free, safe, and truly yours.

---

## 🛡️ 100% Private & Local
**No tracking. No telemetry. No hidden web servers.** 
VideoFetcher acts entirely on your device. Every URL analysis, metadata fetch, and media download is processed 100% locally using the power of `yt-dlp` and `FFmpeg` bundled right into the app. What happens on your device, stays on your device.

## ✨ Features
* **Universal Media Extraction:** Download video, audio, and metadata from thousands of websites including YouTube, Twitter, Instagram, TikTok, and more, powered directly by `yt-dlp`.

* **Audio-Only Downloads:** Extract audio as **M4A** (best quality) or **MP3** (`320K` High Quality, `192K` Standard, `128K` Fast) with embedded cover thumbnails.

* **Background Queueing Service:** A robust foreground service that manages parallel downloads (up to 3 active jobs) and queues seamlessly in the background. Downloads survive and continue even if you close the application.

* **Direct Native Share Integration:** Trigger downloads directly from other apps via Android's native share menu (`Intent.ACTION_SEND`). Our headless Quick Share sheet fetches metadata and starts the download without ever opening the main app.

* **Embedded Metadata & Thumbnails:** Utilizes bundled `FFmpeg` binaries to automatically fetch thumbnails, convert WebP to JPG, and embed them into downloaded files for clean Gallery and music player support.

* **Smart Resolution Bucketing:** The app automatically analyzes raw server qualities and maps complex resolutions into familiar UI tiers (4K, 2K, 1080p, 720p) for easy selection.

* **In-App `yt-dlp` Updater:** Checks GitHub releases and updates the bundled `yt-dlp` binary directly inside the app (with CDN mirror fallback), keeping extractors working without reinstalling the APK.

* **Custom SAF Storage:** Select any folder on primary external storage securely via the Android Storage Access Framework (SAF). We strictly avoid requesting invasive `MANAGE_EXTERNAL_STORAGE` permissions.

* **In-App Cookie Browser & User-Agents:** Log in directly inside the app or inject `.txt` Netscape format cookies and domain-specific HTTP User-Agents to bypass geo-blocks, login walls, and age restrictions. Backups are synced locally to the `.cookies` and `.useragent` folders inside your chosen download directory.

## ⚠️ Caution About Cookies
Using account cookies is entirely at your own risk. When cookies are attached, `yt-dlp` mimics your personal digital identity during requests. Social platforms (especially Meta / Facebook) actively detect automated traffic. **Testing has shown Facebook issuing "Automation Detected" warnings within 3 to 4 days of usage, which can lead to permanent account bans.** Please use cookies with extreme caution and delete them when no longer needed.

## 🛠️ Tech Stack & Libraries
VideoFetcher is made possible thanks to incredible open-source projects:
* **[yt-dlp](https://github.com/yt-dlp/yt-dlp)**: The incredible open-source core powering all extractions (updatable directly inside the app).
* **[YoutubeDL-Android](https://github.com/junkfood02/youtubedl-android)**: (by junkfood02) Provides the Android bindings and FFmpeg binaries.

## 🏗️ Architecture
For details on the layered architecture, manual DI (`AppContainer`), User-Agent policy, and cookie syncing, see [project_architecture.md](project_architecture.md).
## 🤚 Limitations
* **No playlist support:** The current version does not support downloading playlists. Only individual media URLs are supported.

* **No custom yt-dlp options:** The app does not have a custom command option like other yt-dlp based projects. The app is designed to be simple and user-friendly, so there are not many advanced options.



## 🤝 Community Supported
This app is completely free and ad-free. If it has made your life easier, please consider supporting the development!

### 💬 Get in Touch
Whether you have feedback, found a bug, or want to discuss a project, chat directly on Telegram: **[@Tom_lit](https://teleg.one/Tom_lit)**


