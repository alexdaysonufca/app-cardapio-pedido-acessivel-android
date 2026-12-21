package com.temperoarretado.ordermealsrestaurantversion1.model

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    init {
        require(quantity > 0) { "A quantidade do item deve ser maior que zero." }
    }

    val subtotalInCents: Int
        get() = product.priceInCents * quantity
}
