package br.com.casadotemperoarretado.app.data.local

import br.com.casadotemperoarretado.app.data.local.entity.OrderEntity
import br.com.casadotemperoarretado.app.data.local.entity.OrderItemEntity
import br.com.casadotemperoarretado.app.data.local.entity.OrderWithItems
import br.com.casadotemperoarretado.app.data.local.entity.ProductEntity
import br.com.casadotemperoarretado.app.model.CartItem
import br.com.casadotemperoarretado.app.model.Order
import br.com.casadotemperoarretado.app.model.OrderStatus
import br.com.casadotemperoarretado.app.model.Product
import br.com.casadotemperoarretado.app.model.ProductCategory
import br.com.casadotemperoarretado.app.model.TableSession

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    name = name,
    description = description,
    preparationTimeMinutes = preparationTimeMinutes,
    priceInCents = priceInCents,
    category = runCatching { ProductCategory.valueOf(category) }.getOrDefault(ProductCategory.STARTER),
    imageRes = imageRes,
    imageUrl = imageUrl,
    imageAudioDescription = imageAudioDescription
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    description = description,
    preparationTimeMinutes = preparationTimeMinutes,
    priceInCents = priceInCents,
    category = category.name,
    imageRes = imageRes,
    imageUrl = imageUrl,
    imageAudioDescription = imageAudioDescription
)

fun Order.toEntity(): OrderEntity = OrderEntity(
    id = id,
    clientName = session.clientName,
    tableCode = session.tableCode,
    notes = notes,
    status = status.name,
    createdAtMillis = createdAtMillis
)

fun CartItem.toOrderItemEntity(orderId: String): OrderItemEntity = OrderItemEntity(
    orderId = orderId,
    productId = product.id,
    productName = product.name,
    productDescription = product.description,
    preparationTimeMinutes = product.preparationTimeMinutes,
    unitPriceInCents = product.priceInCents,
    category = product.category.name,
    imageRes = product.imageRes,
    imageUrl = product.imageUrl,
    imageAudioDescription = product.imageAudioDescription,
    quantity = quantity
)

fun OrderItemEntity.toCartItem(): CartItem = CartItem(
    product = Product(
        id = productId,
        name = productName,
        description = productDescription,
        preparationTimeMinutes = preparationTimeMinutes,
        priceInCents = unitPriceInCents,
        category = runCatching { ProductCategory.valueOf(category) }.getOrDefault(ProductCategory.STARTER),
        imageRes = imageRes,
        imageUrl = imageUrl,
        imageAudioDescription = imageAudioDescription
    ),
    quantity = quantity
)

fun OrderWithItems.toDomain(): Order = Order(
    id = order.id,
    session = TableSession(
        clientName = order.clientName,
        tableCode = order.tableCode
    ),
    items = items.map { it.toCartItem() },
    notes = order.notes,
    status = runCatching { OrderStatus.valueOf(order.status) }.getOrDefault(OrderStatus.PENDING),
    createdAtMillis = order.createdAtMillis
)
