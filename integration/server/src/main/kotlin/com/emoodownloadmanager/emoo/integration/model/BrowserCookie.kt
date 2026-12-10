package com.emoodownloadmanager.emoo.integration.model

import kotlinx.serialization.Serializable

/**
 * A cookie of the browser, sent by the browser extension together with a video request.
 * Pages that need a sign in (or an age check) can only be read by yt-dlp with the cookies of the signed in browser.
 */
@Serializable
data class BrowserCookie(
    val domain: String,
    val path: String = "/",
    val secure: Boolean = false,
    val httpOnly: Boolean = false,
    /** When the cookie expires, in seconds since 1970. Null for a session cookie. */
    val expirationDate: Double? = null,
    val name: String,
    val value: String,
)
