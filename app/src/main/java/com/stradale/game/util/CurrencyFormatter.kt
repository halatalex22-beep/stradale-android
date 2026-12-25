package com.stradale.game.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    private val ptBr = Locale("pt", "BR")
    private val intFormat: NumberFormat
        get() = NumberFormat.getIntegerInstance(ptBr)

    fun formatCompactBrl(value: Long): String {
        val sign = if (value < 0) "-" else ""
        val absVal = abs(value)
        return when {
            absVal >= 1_000_000_000L -> {
                val bi = absVal / 1_000_000_000.0
                "${sign}R$ ${formatDecimal(bi)} bi"
            }
            absVal >= 1_000_000L -> {
                val mi = absVal / 1_000_000.0
                "${sign}R$ ${formatDecimal(mi)} mi"
            }
            absVal >= 1_000L -> {
                val mil = absVal / 1_000.0
                if (absVal % 1_000L == 0L || absVal >= 100_000L) {
                    "${sign}R$ ${intFormat.format(absVal / 1_000L)} mil"
                } else {
                    "${sign}R$ ${formatDecimal(mil)} mil"
                }
            }
            else -> "${sign}R$ ${intFormat.format(absVal)}"
        }
    }

    fun formatFullBrl(value: Long): String {
        val sign = if (value < 0) "-" else ""
        return "${sign}R$ ${intFormat.format(abs(value))}"
    }

    fun formatNumber(value: Int): String = intFormat.format(value)

    private fun formatDecimal(v: Double): String {
        val rounded = String.format(ptBr, "%.2f", v)
        return rounded.removeSuffix(",00").removeSuffix("0").removeSuffix(",")
    }
}
