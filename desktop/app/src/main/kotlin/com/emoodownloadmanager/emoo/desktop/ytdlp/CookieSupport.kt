package com.emoodownloadmanager.emoo.desktop.ytdlp

import com.emoodownloadmanager.emoo.integration.model.BrowserCookie
import java.io.File
import java.net.URI

/**
 * Turns the cookies of the browser into what the downloaders understand.
 * The cookies are secrets (they are the sign in of the user), so the files are temporary and are deleted when the work ends.
 */
object CookieSupport {

    /**
     * Writes the cookies in the "Netscape" format, the format of the `--cookies` option of yt-dlp.
     * Every line has 7 fields separated by a tab:
     * domain, include subdomains, path, secure, expiry (0 = session), name, value.
     */
    fun writeNetscapeFile(cookies: List<BrowserCookie>, file: File) {
        file.absoluteFile.parentFile.mkdirs()
        val text = buildString {
            append("# Netscape HTTP Cookie File\n")
            for (cookie in cookies) {
                // a tab or a line break inside a value would break the format
                if (listOf(cookie.domain, cookie.path, cookie.name, cookie.value).any { '\t' in it || '\n' in it || '\r' in it }) {
                    continue
                }
                val domain = (if (cookie.httpOnly) "#HttpOnly_" else "") + cookie.domain
                append(domain).append('\t')
                append(if (cookie.domain.startsWith(".")) "TRUE" else "FALSE").append('\t')
                append(cookie.path.ifEmpty { "/" }).append('\t')
                append(if (cookie.secure) "TRUE" else "FALSE").append('\t')
                append(cookie.expirationDate?.toLong() ?: 0L).append('\t')
                append(cookie.name).append('\t')
                append(cookie.value).append('\n')
            }
        }
        file.writeText(text)
    }

    /**
     * The value of the `Cookie` header that a browser would send to [url], or null when no cookie fits.
     * It is used for the files that our own download engine downloads.
     */
    fun cookieHeaderFor(url: String, cookies: List<BrowserCookie>): String? {
        val uri = try {
            URI(url)
        } catch (e: Exception) {
            return null
        }
        val host = uri.host?.lowercase() ?: return null
        val isHttps = uri.scheme.equals("https", ignoreCase = true)
        val path = uri.path?.ifEmpty { "/" } ?: "/"
        val now = System.currentTimeMillis() / 1000.0

        val matching = cookies.filter { cookie ->
            val domain = cookie.domain.removePrefix(".").lowercase()
            val domainMatches = host == domain || host.endsWith(".$domain")
            val pathMatches = path == cookie.path || path.startsWith(cookie.path.trimEnd('/') + "/") || cookie.path == "/"
            val notExpired = cookie.expirationDate?.let { it > now } ?: true
            domainMatches && pathMatches && notExpired && (!cookie.secure || isHttps)
        }
        if (matching.isEmpty()) return null
        // the longest paths first, as browsers do
        return matching.sortedByDescending { it.path.length }
            .joinToString("; ") { "${it.name}=${it.value}" }
    }
}
