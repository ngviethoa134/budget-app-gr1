package com.example.myapplication.util

import java.text.NumberFormat
import java.util.*

object CurrencyUtils {
    fun formatAmount(amount: Double, currencyCode: String): String {
        return when (currencyCode) {
            "VND" -> {
                val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
                format.format(amount)
            }
            else -> { // Default to USD
                val format = NumberFormat.getCurrencyInstance(Locale.US)
                format.format(amount)
            }
        }
    }
}
