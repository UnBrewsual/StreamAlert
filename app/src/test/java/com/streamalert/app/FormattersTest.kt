package com.streamalert.app

import com.streamalert.app.ui.formatReleaseDate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FormattersTest {
    @Test
    fun formatsIsoReleaseDateAndFallsBackGracefully() {
        assertEquals("Jul 11, 2025", formatReleaseDate("2025-07-11", locale = Locale.US))
        assertEquals("2025", formatReleaseDate("2025", locale = Locale.US))
        assertEquals("2025", formatReleaseDate("", fallback = "2025", locale = Locale.US))
        assertEquals("—", formatReleaseDate(null, locale = Locale.US))
    }
}
