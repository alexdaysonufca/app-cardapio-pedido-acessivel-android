package br.com.casadotemperoarretado.app.data.remote

import br.com.casadotemperoarretado.app.R
import br.com.casadotemperoarretado.app.data.remote.dto.CreateOrderRequestDto
import br.com.casadotemperoarretado.app.data.remote.dto.OrderItemDto
import br.com.casadotemperoarretado.app.data.remote.dto.ProductDto
import br.com.casadotemperoarretado.app.model.Order
import br.com.casadotemperoarretado.app.model.Product
import br.com.casadotemperoarretado.app.model.ProductCategory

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
