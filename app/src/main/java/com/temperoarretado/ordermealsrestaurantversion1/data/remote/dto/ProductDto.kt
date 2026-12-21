package com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String,
    @SerialName("preparation_time_minutes") val preparationTimeMinutes: Int,
    @SerialName("price_in_cents") val priceInCents: Int,
    @SerialName("category") val category: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("image_audio_description") val imageAudioDescription: String = ""
)
