package com.temperoarretado.ordermealsrestaurantversion1.model

data class Order(
    val id: String,
    val session: TableSession,
    val items: List<CartItem>,
    val notes: String = "",
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val totalInCents: Int
        get() = items.sumOf { it.subtotalInCents }

    val totalItemCount: Int
        get() = items.sumOf { it.quantity }
}
