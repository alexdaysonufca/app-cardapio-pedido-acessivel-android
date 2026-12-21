package com.temperoarretado.ordermealsrestaurantversion1.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val brLocale = Locale("pt", "BR")

    fun formatCents(amountInCents: Int): String {
        val formatter = NumberFormat.getCurrencyInstance(brLocale)
        return formatter.format(amountInCents / 100.0)
    }
}
