package com.temperoarretado.ordermealsrestaurantversion1.ui.login

enum class ClientNameError {
    EMPTY,
    TOO_SHORT
}

enum class TableCodeError {
    EMPTY,
    TOO_SHORT
}

data class LoginValidationResult(
    val clientNameError: ClientNameError? = null,
    val tableCodeError: TableCodeError? = null
) {
    val isValid: Boolean
        get() = clientNameError == null && tableCodeError == null
}

object LoginValidator {
    private const val MIN_NAME_LENGTH = 2
    private const val MIN_TABLE_CODE_LENGTH = 4

    fun validate(clientName: String, tableCode: String): LoginValidationResult {
        val trimmedName = clientName.trim()
        val trimmedCode = tableCode.trim()

        val nameError = when {
            trimmedName.isEmpty() -> ClientNameError.EMPTY
            trimmedName.length < MIN_NAME_LENGTH -> ClientNameError.TOO_SHORT
            else -> null
        }

        val codeError = when {
            trimmedCode.isEmpty() -> TableCodeError.EMPTY
            trimmedCode.length < MIN_TABLE_CODE_LENGTH -> TableCodeError.TOO_SHORT
            else -> null
        }

        return LoginValidationResult(
            clientNameError = nameError,
            tableCodeError = codeError
        )
    }
}
