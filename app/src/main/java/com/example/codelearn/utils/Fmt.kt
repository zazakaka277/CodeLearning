package com.example.codelearn.utils

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Currency
import java.util.Locale

object Fmt {
    val currencies = listOf("USD", "KHR", "EUR", "GBP", "JPY")

    /** Static approximate rates relative to USD, used only for display. Replace with a live FX API for production. */
    private val rates = mapOf("USD" to 1.0, "KHR" to 4100.0, "EUR" to 0.92, "GBP" to 0.79, "JPY" to 150.0)

    fun price(usd: Double, currency: String): String {
        val nf = NumberFormat.getCurrencyInstance(Locale.getDefault())
        nf.currency = Currency.getInstance(currency)
        if (currency == "KHR" || currency == "JPY") nf.maximumFractionDigits = 0
        return nf.format(usd * (rates[currency] ?: 1.0))
    }

    fun date(epoch: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault())
            .format(Instant.ofEpochMilli(epoch).atZone(zone))

    fun dateTime(epoch: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(Locale.getDefault())
            .format(Instant.ofEpochMilli(epoch).atZone(zone))

    fun hours(h: Double): String = if (h % 1.0 == 0.0) "${h.toInt()}h" else "${h}h"

    fun compact(n: Int): String = if (n >= 1000) String.format(Locale.getDefault(), "%.1fk", n / 1000.0) else n.toString()
}
