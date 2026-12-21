package com.temperoarretado.ordermealsrestaurantversion1.model

import androidx.annotation.DrawableRes

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val preparationTimeMinutes: Int,
    val priceInCents: Int,
    val category: ProductCategory,
    @DrawableRes val imageRes: Int,
    val imageUrl: String? = null,
    val imageAudioDescription: String = ""
)
