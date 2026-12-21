package com.temperoarretado.ordermealsrestaurantversion1.ui.login

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidatorTest {

    @Test
    fun `validate returns errors when both fields are empty`() {
        val result = LoginValidator.validate(clientName = "", tableCode = "")

        assertFalse(result.isValid)
        assertEquals(ClientNameError.EMPTY, result.clientNameError)
        assertEquals(TableCodeError.EMPTY, result.tableCodeError)
    }

    @Test
    fun `validate returns TOO_SHORT when inputs are shorter than minimum`() {
        val result = LoginValidator.validate(clientName = "A", tableCode = "123")

        assertFalse(result.isValid)
        assertEquals(ClientNameError.TOO_SHORT, result.clientNameError)
        assertEquals(TableCodeError.TOO_SHORT, result.tableCodeError)
    }

    @Test
    fun `validate ignores surrounding whitespace`() {
        val result = LoginValidator.validate(clientName = "  Ana  ", tableCode = " 1234 ")

        assertTrue(result.isValid)
        assertNull(result.clientNameError)
        assertNull(result.tableCodeError)
    }

    @Test
    fun `validate fails when fields contain only spaces`() {
        val result = LoginValidator.validate(clientName = "   ", tableCode = "    ")

        assertFalse(result.isValid)
        assertEquals(ClientNameError.EMPTY, result.clientNameError)
        assertEquals(TableCodeError.EMPTY, result.tableCodeError)
    }
}
