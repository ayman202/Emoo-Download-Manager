package com.emoodownloadmanager.emoo.integration.model

import kotlinx.serialization.Serializable

/**
 * Asks the app to find the video on a web page and download it.
 *
 * @param url the address of the web page, or of a stream (.m3u8, .mpd) that the browser found on it.
 * @param quality an optional quality key such as `720p|H.264|mp4`. The best compatible quality is used when it is null.
 * @param folder an optional download folder. The default folder is used when it is null.
 * @param cookies the cookies of the browser for this page. Pages that need a sign in can only be read with them.
 */
@Serializable
data class VideoDownloadRequest(
    val url: String,
    val quality: String? = null,
    val folder: String? = null,
    val cookies: List<BrowserCookie>? = null,
    /** The page (or iframe) that plays the stream. A site can refuse the stream without it. */
    val referer: String? = null,
    /** The browser that plays the stream. Some streams are tied to it. */
    val userAgent: String? = null,
)
