package br.com.casadotemperoarretado.app.model

import java.io.Serializable

data class TableSession(
    val clientName: String,
    val tableCode: String
) : Serializable
