package com.emoodownloadmanager.emoo.desktop.ytdlp

import java.net.URI

/**
 * What a website may need to hand a stream to this computer: the page that plays it and the browser that plays it.
 * The browser extension sends them together with the address of the stream. Without them many sites answer
 * "403 Forbidden", because the request does not look like it comes from their player.
 */
data class VideoRequestHeaders(
    val referer: String? = null,
    val userAgent: String? = null,
) {
    /** The arguments for yt-dlp. They go before the "--" that ends the options. */
    fun toYtDlpArguments(): List<String> {
        val arguments = mutableListOf<String>()
        val page = referer?.trim()
        if (!page.isNullOrEmpty()) {
            arguments.add("--referer")
            arguments.add(page)
            val origin = originOf(page)
            if (origin != null) {
                arguments.add("--add-header")
                arguments.add("Origin:$origin")
            }
        }
        val browser = userAgent?.trim()
        if (!browser.isNullOrEmpty()) {
            arguments.add("--user-agent")
            arguments.add(browser)
        }
        return arguments
    }

    private fun originOf(url: String): String? {
        return try {
            val uri = URI(url)
            val scheme = uri.scheme
            val host = uri.host
            if (scheme == null || host == null) {
                null
            } else {
                val port = if (uri.port != -1) ":${uri.port}" else ""
                "$scheme://$host$port"
            }
        } catch (e: Exception) {
            null
        }
    }
}
