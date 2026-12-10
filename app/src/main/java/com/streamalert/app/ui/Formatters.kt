package com.streamalert.app.ui

import java.text.DateFormat
import java.util.Date

fun tmdbPosterUrl(posterPath: String?, width: String = "w342"): String? =
    posterPath?.let { "https://image.tmdb.org/t/p/$width$it" }

fun formatCheckedDate(epochMs: Long): String {
    if (epochMs <= 0L) return "Not checked yet"
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMs))
}
