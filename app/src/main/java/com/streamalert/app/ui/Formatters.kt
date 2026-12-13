package com.streamalert.app.ui

import java.text.DateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Date
import java.util.Locale

fun tmdbPosterUrl(posterPath: String?, width: String = "w342"): String? =
    posterPath?.let { "https://image.tmdb.org/t/p/$width$it" }

fun formatCheckedDate(epochMs: Long): String {
    if (epochMs <= 0L) return "Not checked yet"
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMs))
}

fun formatReleaseDate(
    releaseDate: String?,
    fallback: String = "—",
    locale: Locale = Locale.getDefault()
): String {
    val trimmed = releaseDate?.trim().orEmpty()
    if (trimmed.isEmpty()) return fallback
    return runCatching {
        LocalDate.parse(trimmed)
            .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
    }.getOrDefault(trimmed)
}
