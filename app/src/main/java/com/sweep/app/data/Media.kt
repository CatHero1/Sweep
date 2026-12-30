package com.sweep.app.data

import android.net.Uri

/** The three kinds of files Sweep can go through. */
enum class MediaType(val label: String) {
    PHOTO("Photos"),
    VIDEO("Videos"),
    AUDIO("Audio")
}

/** How the current stack is ordered. */
enum class SortOrder(val label: String) {
    NEWEST("Newest first"),
    OLDEST("Oldest first"),
    LARGEST("Largest first"),
    SMALLEST("Smallest first")
}

/** Only show files from a stretch of time. */
enum class DateFilter(val label: String) {
    ALL("Any time"),
    WEEK("Past week"),
    MONTH("Past month"),
    YEAR("Past year"),
    OLDER("Over a year old")
}

/** Only show files at least this big. */
enum class SizeFilter(val label: String, val minBytes: Long) {
    ANY("Any size", 0L),
    OVER_1MB("Over 1 MB", 1L * 1024 * 1024),
    OVER_10MB("Over 10 MB", 10L * 1024 * 1024),
    OVER_100MB("Over 100 MB", 100L * 1024 * 1024)
}

/**
 * One file on the device. Named MediaEntry (not MediaItem) on purpose, so it
 * doesn't collide with androidx.media3.common.MediaItem used by the player.
 */
data class MediaEntry(
    val id: Long,
    val uri: Uri,
    val name: String,
    val sizeBytes: Long,
    val dateAddedSec: Long,
    val type: MediaType
)
