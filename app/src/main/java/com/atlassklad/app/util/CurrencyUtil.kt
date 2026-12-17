package com.atlassklad.app.util

import java.text.DecimalFormat

object CurrencyUtil {
    // Exchange rates relative to 1 KGS (Base currency: KGS)
    private val ratesToKgs = mutableMapOf(
        "KGS" to 1.0,
        "RUB" to 1.08,  // 1 KGS = ~1.08 RUB
        "USD" to 0.0115, // 1 KGS = ~0.0115 USD (1 USD ~ 87 KGS)
        "EUR" to 0.0105,
        "KZT" to 5.75,
        "UZS" to 148.0,
        "CNY" to 0.083,
        "AED" to 0.042
    )

    val currencies = listOf("KGS", "RUB", "USD", "EUR", "KZT", "UZS", "CNY", "AED")

    fun getSymbol(currency: String): String {
        return when (currency) {
            "KGS" -> "сом"
            "RUB" -> "₽"
            "USD" -> "$"
            "EUR" -> "€"
            "KZT" -> "₸"
            "UZS" -> "сум"
            "CNY" -> "¥"
            "AED" -> "AED"
            else -> currency
        }
    }

    /**
     * Converts an amount from KGS to the target currency.
     */
    fun convertFromKgs(amountKgs: Double, targetCurrency: String): Double {
        val rate = ratesToKgs[targetCurrency] ?: 1.0
        return amountKgs * rate
    }

    /**
     * Converts an amount from source currency to KGS.
     */
    fun convertToKgs(amount: Double, sourceCurrency: String): Double {
        val rate = ratesToKgs[sourceCurrency] ?: 1.0
        if (rate == 0.0) return amount
        return amount / rate
    }

    /**
     * Formats an amount in KGS to formatted text in targetCurrency.
     */
    fun format(amountKgs: Double, currency: String = "KGS"): String {
        val converted = convertFromKgs(amountKgs, currency)
        val df = DecimalFormat("#,##0.##")
        return "${df.format(converted)} ${getSymbol(currency)}"
    }

    fun updateRate(currency: String, rateToKgs: Double) {
        if (rateToKgs > 0) {
            ratesToKgs[currency] = rateToKgs
        }
    }

    fun getRate(currency: String): Double = ratesToKgs[currency] ?: 1.0
}
