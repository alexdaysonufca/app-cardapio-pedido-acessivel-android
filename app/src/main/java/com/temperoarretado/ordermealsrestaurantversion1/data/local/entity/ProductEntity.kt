package com.temperoarretado.ordermealsrestaurantversion1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val preparationTimeMinutes: Int,
    val priceInCents: Int,
    val category: String,
    val imageRes: Int,
    val imageUrl: String?,
    val imageAudioDescription: String
)
