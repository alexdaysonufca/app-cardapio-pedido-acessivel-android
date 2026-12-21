package com.temperoarretado.ordermealsrestaurantversion1.util

import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun `formatCents formats Brazilian currency with comma decimal separator`() {
        val formatted = CurrencyFormatter.formatCents(1450)

        assertTrue("Valor formatado inesperado: $formatted", formatted.contains("R$"))
        assertTrue("Valor formatado inesperado: $formatted", formatted.contains("14,50"))
    }

    @Test
    fun `formatCents formats zero correctly`() {
        val formatted = CurrencyFormatter.formatCents(0)

        assertTrue("Valor formatado inesperado: $formatted", formatted.contains("0,00"))
    }
}
