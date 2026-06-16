package com.example.fifa26schedular.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun formatMatchTime(utcDate: String): String = try {
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val date = parser.parse(utcDate) ?: return utcDate
    formatter.format(date)
} catch (e: Exception) {
    utcDate
}

fun formatMatchDate(utcDate: String): String = try {
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val formatter = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
    val date = parser.parse(utcDate) ?: return utcDate
    formatter.format(date)
} catch (e: Exception) {
    utcDate
}

fun formatWidgetTime(utcDate: String): String = try {
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val date = parser.parse(utcDate) ?: return ""
    formatter.format(date)
} catch (e: Exception) {
    ""
}

fun todayDateString(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
