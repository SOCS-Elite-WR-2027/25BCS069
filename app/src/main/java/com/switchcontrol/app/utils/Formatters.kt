package com.switchcontrol.app.utils

/** Human readable time helpers used across scanning screens. */
fun formatSeconds(ms: Long): String = when {
    ms % 1000L == 0L -> "${ms / 1000} s"
    else -> String.format(java.util.Locale.US, "%.1f s", ms / 1000.0)
}

/** Formats a phone number for display without changing the dialable value. */
fun formatPhoneNumber(number: String): String {
    val digits = number.filter { it.isDigit() || it == '+' }
    return if (digits.length < 7) number else number.trim()
}
