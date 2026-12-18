# Changelog

## Unreleased

### Added

- Download videos from web pages (powered by yt-dlp and ffmpeg), with a window to choose the quality.
- Download only on Wi-Fi (Android).
- Video downloads from players inside iframes: the browser extension finds the stream that the player really loads (HLS/DASH) and sends it with the referer and the browser name, so sites that answer "403 Forbidden" to a plain request also work.

### Changed

### Deprecated

### Removed

### Fixed

- Video download with the cookies of a signed in browser no longer stops when a site (for example YouTube) refuses the cookies: it tries again without them.
