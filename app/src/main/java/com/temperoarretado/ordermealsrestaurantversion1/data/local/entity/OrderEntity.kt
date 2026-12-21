package com.temperoarretado.ordermealsrestaurantversion1.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val clientName: String,
    val tableCode: String,
    val notes: String,
    val status: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val orderId: String,
    val productId: String,
    val productName: String,
    val productDescription: String,
    val preparationTimeMinutes: Int,
    val unitPriceInCents: Int,
    val category: String,
    val imageRes: Int,
    val imageUrl: String?,
    val imageAudioDescription: String,
    val quantity: Int
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemEntity>
)
