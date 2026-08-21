package com.example.chocoline.domain

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

object Money {
    private val localePe = Locale.forLanguageTag("es-PE")

    fun format(cents: Long): String {
        val formatter = NumberFormat.getNumberInstance(localePe)
        formatter.minimumFractionDigits = 2
        formatter.maximumFractionDigits = 2
        return "S/ ${formatter.format(cents / 100.0)}"
    }

    fun parseSoles(text: String): Long? {
        val normalized = text.trim().replace("S/", "", ignoreCase = true).trim().replace(",", ".")
        if (normalized.isEmpty()) return null
        val value = normalized.toDoubleOrNull() ?: return null
        if (value < 0) return null
        return (value * 100.0).roundToLong()
    }

    fun centsToInput(cents: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        formatter.minimumFractionDigits = 2
        formatter.maximumFractionDigits = 2
        formatter.isGroupingUsed = false
        return formatter.format(cents / 100.0)
    }
}
