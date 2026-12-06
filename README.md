# Emoo Download Manager

A fast, multi-platform download manager written in Kotlin, with apps for **Android, Windows, macOS and Linux** sharing one codebase (Kotlin Multiplatform + Compose).

> Emoo Download Manager is based on [AB Download Manager](https://github.com/amir1376/ab-download-manager) (Apache-2.0). See [Credits](#credits) and [NOTICE](NOTICE).

<!-- Add screenshots here, e.g.:
![Desktop](docs/screenshots/desktop.png)
![Android](docs/screenshots/android.png)
-->

## Features


**Downloading**
- Multi-part downloads with pause and resume
- Batch download of multiple links
- Refresh an expired download link
- HLS (m3u8) stream support
- Video downloads from web pages with quality selection, powered by yt-dlp and ffmpeg (desktop)
- Custom headers, cookies and proxy support
- File checksum verification

**Organization**
- Queues with a scheduler
- Categories with per-category save folders
- Global and per-download speed limit
- Clipboard monitoring for copied links

**Apps**
- Android: foreground service with notifications, battery-optimization exemption, Wi-Fi-only mode, open `http/https` links directly from other apps, QR code to copy a download's credentials
- Desktop: system tray, start with the system, optional action when downloads finish (e.g. shut down)
- Built-in update checker (GitHub Releases)
- Local integration server (default port `15151`) with native messaging for browser extensions
- 28 translation files, including Arabic (`ar_SA`)

## Install

Download the latest build for your platform from the [Releases](../../releases) page.

**Linux (script install):**

```bash
curl -fsSL https://raw.githubusercontent.com/ayman202/Emoo-Download-Manager/master/scripts/install.sh | bash
```

> The script reads the latest published release, so it only works after a release has been published.

## Build from source

Requirements: **JDK 25** (JetBrains Runtime recommended) and, for Android, the Android SDK.

```bash
# Android (debug APK)
./gradlew :android:app:assembleDebug

# Desktop: run from source
./gradlew :desktop:app:run

# Desktop: build installers/packages for the current OS
./gradlew createReleaseFolderForCi
# output: build/ci-release
```

### Project layout

| Module | Purpose |
| --- | --- |
| `downloader/` | Download engine (`core`) and progress monitoring (`monitor`) |
| `shared/` | Code shared by Android and desktop: UI, settings, updater, resources/translations |
| `android/app` | Android application |
| `desktop/` | Desktop application, CLI, native messaging host, macOS utilities |
| `integration/server` | Local HTTP server used by browser extensions (`REST-API.yml`) |
| `compositeBuilds/`, `buildSrc/` | Build logic |

### Releasing

Push a tag like `v1.0.0`. The `publish` workflow builds all platforms and creates a **draft** release for you to review and publish. Android signing needs these repository secrets: `EMOODM_KEYSTORE_FILE`, `EMOODM_KEYSTORE_FILE_PASSWORD`, `EMOODM_KEYSTORE_KEY_ALIAS`, `EMOODM_KEYSTORE_KEY_PASSWORD`.

## Third-party tools

yt-dlp and ffmpeg are **not** bundled in this repository. The desktop app downloads them at runtime from their official release pages, and they remain under their own licenses.

## Contributing

Bug reports and pull requests are welcome. Please open an issue first to discuss larger changes. See [CHANGELOG.md](CHANGELOG.md) for what changed between versions.

## Credits

Based on [AB Download Manager](https://github.com/amir1376/ab-download-manager) by amir1376 and contributors, licensed under the Apache License 2.0.

## License

Licensed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE) for attribution.

---

### بالعربي

**Emoo Download Manager** برنامج تحميل متعدد المنصات (أندرويد، ويندوز، ماك، لينكس) مكتوب بلغة Kotlin. بيدعم الإيقاف المؤقت والاستئناف، والتحميل المتعدد الأجزاء، وقوائم الانتظار مع الجدولة، وتحديد السرعة، والبروكسي، وتحميل الفيديو من الصفحات (على الديسكتوب)، وواجهة عربية. نزّل آخر نسخة من صفحة [Releases](../../releases).