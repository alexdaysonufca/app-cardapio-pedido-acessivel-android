package com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateOrderRequestDto(
    @SerialName("id") val id: String,
    @SerialName("client_name") val clientName: String,
    @SerialName("table_code") val tableCode: String,
    @SerialName("notes") val notes: String,
    @SerialName("total_in_cents") val totalInCents: Int,
    @SerialName("created_at_millis") val createdAtMillis: Long,
    @SerialName("items") val items: List<OrderItemDto>
)

@Serializable
data class OrderItemDto(
    @SerialName("product_id") val productId: String,
    @SerialName("product_name") val productName: String,
    @SerialName("unit_price_in_cents") val unitPriceInCents: Int,
    @SerialName("quantity") val quantity: Int
)

@Serializable
data class OrderResponseDto(
    @SerialName("id") val id: String,
    @SerialName("status") val status: String = "SENT"
)
