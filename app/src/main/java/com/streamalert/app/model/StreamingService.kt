package com.streamalert.app.model

enum class StreamingService(
    val key: String,
    val displayName: String,
    val tmdbProviderIds: Set<Int>
) {
    NETFLIX("netflix", "Netflix", setOf(8, 1796)),
    HULU("hulu", "Hulu", setOf(15)),
    MAX("max", "Max", setOf(1899, 384)),
    DISNEY_PLUS("disney_plus", "Disney+", setOf(337)),
    PRIME_VIDEO("prime_video", "Prime Video", setOf(9, 119, 2100)),
    PARAMOUNT_PLUS("paramount_plus", "Paramount+", setOf(531, 2303)),
    PEACOCK("peacock", "Peacock", setOf(386, 387)),
    APPLE_TV_PLUS("apple_tv_plus", "Apple TV+", setOf(350)),
    TUBI("tubi", "Tubi", setOf(73)),
    PLUTO_TV("pluto_tv", "Pluto TV", setOf(300)),
    KANOPY("kanopy", "Kanopy", setOf(191)),
    HOOPLA("hoopla", "Hoopla", setOf(212));

    companion object {
        fun fromKey(key: String): StreamingService? = entries.find { it.key == key }

        fun fromTmdbProviderId(providerId: Int): StreamingService? =
            entries.find { providerId in it.tmdbProviderIds }
    }
}

object SupportedRegions {
    val options = listOf(
        "US" to "United States",
        "CA" to "Canada",
        "GB" to "United Kingdom",
        "AU" to "Australia",
        "DE" to "Germany",
        "FR" to "France",
        "JP" to "Japan"
    )
}
