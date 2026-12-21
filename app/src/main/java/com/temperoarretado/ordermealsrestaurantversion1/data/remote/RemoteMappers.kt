package com.temperoarretado.ordermealsrestaurantversion1.data.remote

import com.temperoarretado.ordermealsrestaurantversion1.R
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.CreateOrderRequestDto
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.OrderItemDto
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.ProductDto
import com.temperoarretado.ordermealsrestaurantversion1.model.Order
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory

fun ProductDto.toDomain(): Product = Product(
    id = id,
    name = name,
    description = description,
    preparationTimeMinutes = preparationTimeMinutes,
    priceInCents = priceInCents,
    category = runCatching { ProductCategory.valueOf(category.uppercase()) }
        .getOrDefault(ProductCategory.STARTER),
    imageRes = R.drawable.meals1,
    imageUrl = imageUrl,
    imageAudioDescription = imageAudioDescription
)

fun Order.toCreateRequestDto(): CreateOrderRequestDto = CreateOrderRequestDto(
    id = id,
    clientName = session.clientName,
    tableCode = session.tableCode,
    notes = notes,
    totalInCents = totalInCents,
    createdAtMillis = createdAtMillis,
    items = items.map { item ->
        OrderItemDto(
            productId = item.product.id,
            productName = item.product.name,
            unitPriceInCents = item.product.priceInCents,
            quantity = item.quantity
        )
    }
)
