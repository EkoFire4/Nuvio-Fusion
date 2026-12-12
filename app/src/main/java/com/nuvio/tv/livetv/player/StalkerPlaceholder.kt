package com.nuvio.tv.livetv.player

/**
 * Stalker portals describe a channel as `http://localhost/ch/<id>_`: a stand-in the portal expects a
 * set-top box to swap for a real, tokenised stream link. A playlist generator that fails to do the swap
 * writes the stand-in into the M3U as if it were a stream, and every channel then fails with
 * "connection refused" on the device itself. Only this exact shape (loopback host, no port, `/ch/<id>`)
 * counts, so a real on-device stream server on `localhost:<port>` is not mistaken for it.
 */
private val STALKER_PLACEHOLDER = Regex("""^https?://(localhost|127\.0\.0\.1)/ch/[^/?#\s]+$""", RegexOption.IGNORE_CASE)

internal fun isStalkerPlaceholderUrl(url: String?): Boolean =
    url != null && STALKER_PLACEHOLDER.matches(url.trim())
