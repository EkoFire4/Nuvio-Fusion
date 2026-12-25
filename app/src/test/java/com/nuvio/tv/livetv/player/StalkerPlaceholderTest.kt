package com.nuvio.tv.livetv.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StalkerPlaceholderTest {

    @Test
    fun `the portal stand-in link is recognised`() {
        assertTrue(isStalkerPlaceholderUrl("http://localhost/ch/1311900_"))
        assertTrue(isStalkerPlaceholderUrl("http://localhost/ch/894977_"))
        assertTrue(isStalkerPlaceholderUrl("HTTP://LOCALHOST/ch/12"))
        assertTrue(isStalkerPlaceholderUrl("http://127.0.0.1/ch/5_"))
    }

    @Test
    fun `real streams and on-device servers are not mistaken for it`() {
        assertFalse(isStalkerPlaceholderUrl("http://line.mag7070.eu:80/play/live.php?mac=00:1A:79:00:00:01&stream=1"))
        assertFalse(isStalkerPlaceholderUrl("http://localhost:51234/ch/1311900_"))
        assertFalse(isStalkerPlaceholderUrl("http://localhost/stream/movie.mkv"))
        assertFalse(isStalkerPlaceholderUrl("http://localhost.example.com/ch/1"))
        assertFalse(isStalkerPlaceholderUrl(null))
        assertFalse(isStalkerPlaceholderUrl(""))
    }
}
