package com.smartcaffe.smartcaffe.core.ui.utils

import java.text.NumberFormat
import java.util.Locale

fun Double.toRupiahFormat(): String {
    return try {
        val localeID = Locale("in", "ID")
        val formatter = NumberFormat.getCurrencyInstance(localeID)
        formatter.maximumFractionDigits = 0
        formatter.format(this)
    } catch (e: Exception) {
        "Rp ${this.toInt()}"
    }
}

fun Int.toRupiahFormat(): String {
    return this.toDouble().toRupiahFormat()
}