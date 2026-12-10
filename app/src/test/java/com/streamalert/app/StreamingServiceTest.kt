package com.streamalert.app

import com.streamalert.app.model.StreamingService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StreamingServiceTest {
    @Test
    fun mapsIncludedServicesAndIgnoresStoreIds() {
        assertEquals(StreamingService.NETFLIX, StreamingService.fromTmdbProviderId(8))
        assertEquals(StreamingService.TUBI, StreamingService.fromTmdbProviderId(73))
        assertEquals(StreamingService.KANOPY, StreamingService.fromTmdbProviderId(191))
        assertEquals(StreamingService.HOOPLA, StreamingService.fromTmdbProviderId(212))
        assertEquals(StreamingService.PRIME_VIDEO, StreamingService.fromTmdbProviderId(9))
        assertNull(StreamingService.fromTmdbProviderId(10))
        assertNull(StreamingService.fromTmdbProviderId(2))
    }
}
