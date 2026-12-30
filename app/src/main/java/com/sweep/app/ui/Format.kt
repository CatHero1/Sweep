package com.sweep.app.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Human-readable file size, e.g. "1.2 GB". */
fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var i = 0
    while (value >= 1024 && i < units.lastIndex) {
        value /= 1024
        i++
    }
    return if (i == 0) "$bytes B" else String.format(Locale.US, "%.1f %s", value, units[i])
}

/** Short date from a MediaStore DATE_ADDED value (seconds since epoch). */
fun formatDate(epochSeconds: Long): String {
    if (epochSeconds <= 0) return ""
    val fmt = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return fmt.format(Date(epochSeconds * 1000))
}
