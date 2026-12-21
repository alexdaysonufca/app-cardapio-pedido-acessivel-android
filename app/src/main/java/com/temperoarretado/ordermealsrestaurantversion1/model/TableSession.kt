package com.temperoarretado.ordermealsrestaurantversion1.model

import java.io.Serializable

data class TableSession(
    val clientName: String,
    val tableCode: String
) : Serializable
