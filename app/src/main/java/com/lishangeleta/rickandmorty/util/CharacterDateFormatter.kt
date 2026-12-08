package com.lishangeleta.rickandmorty.util

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** A stable UTC calendar date avoids device time zones shifting the API's date. */
fun formatCreatedDate(value: String, locale: Locale = Locale.getDefault()): String = try {
    DateTimeFormatter.ofPattern("MMMM d, yyyy", locale).withZone(ZoneOffset.UTC).format(Instant.parse(value))
} catch (_: Exception) {
    "Unknown date"
}
