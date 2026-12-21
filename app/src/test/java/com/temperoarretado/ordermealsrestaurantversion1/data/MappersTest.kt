package com.temperoarretado.ordermealsrestaurantversion1.data

import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderWithItems
import com.temperoarretado.ordermealsrestaurantversion1.data.local.toDomain
import com.temperoarretado.ordermealsrestaurantversion1.data.local.toEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.local.toOrderItemEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.dto.ProductDto
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.toCreateRequestDto
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.toDomain
import com.temperoarretado.ordermealsrestaurantversion1.model.CartItem
import com.temperoarretado.ordermealsrestaurantversion1.model.Order
import com.temperoarretado.ordermealsrestaurantversion1.model.OrderStatus
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import com.temperoarretado.ordermealsrestaurantversion1.model.TableSession
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    @Test
    fun `Product round-trips cleanly between Domain and Room Entity`() {
        val product = Product(
            id = "main_01",
            name = "Baião de Dois",
            description = "Arroz com feijão verde e queijo coalho",
            preparationTimeMinutes = 35,
            priceInCents = 4200,
            category = ProductCategory.MAIN_COURSE,
            imageRes = 123,
            imageUrl = "https://example.com/baiao.jpg",
            imageAudioDescription = "Prato farto de baião de dois."
        )

        val restored = product.toEntity().toDomain()

        assertEquals(product, restored)
    }

    @Test
    fun `ProductDto maps to Domain with case-insensitive category and safe fallback`() {
        val dtoValid = ProductDto(
            id = "d1",
            name = "Cajuína",
            description = "Bebida de caju",
            preparationTimeMinutes = 5,
            priceInCents = 1000,
            category = "drinks",
            imageUrl = "https://example.com/cajuina.jpg",
            imageAudioDescription = "Copo de cajuína gelada."
        )
        val dtoInvalidCategory = dtoValid.copy(id = "d2", category = "UNKNOWN_CAT")

        val validDomain = dtoValid.toDomain()
        val fallbackDomain = dtoInvalidCategory.toDomain()

        assertEquals(ProductCategory.DRINKS, validDomain.category)
        assertEquals("https://example.com/cajuina.jpg", validDomain.imageUrl)
        assertEquals("Copo de cajuína gelada.", validDomain.imageAudioDescription)
        assertEquals(ProductCategory.STARTER, fallbackDomain.category)
    }

    @Test
    fun `Order round-trips cleanly between Domain, Room Entity and CreateOrderRequestDto`() {
        val product = Product(
            id = "starter_01",
            name = "Tapioca",
            description = "Tapioca cearense",
            preparationTimeMinutes = 20,
            priceInCents = 1000,
            category = ProductCategory.STARTER,
            imageRes = 456,
            imageUrl = "https://example.com/tapioca.jpg",
            imageAudioDescription = "Tapioca branca dobrada ao meio."
        )
        val order = Order(
            id = "ORD001",
            session = TableSession(clientName = "João", tableCode = "4567"),
            items = listOf(CartItem(product = product, quantity = 2)),
            notes = "Bem quentinha",
            status = OrderStatus.SENT,
            createdAtMillis = 1700000000000L
        )

        val entity = order.toEntity()
        val itemEntities = order.items.map { it.toOrderItemEntity(order.id) }
        val restored = OrderWithItems(order = entity, items = itemEntities).toDomain()

        assertEquals(order, restored)

        val requestDto = order.toCreateRequestDto()
        assertEquals("ORD001", requestDto.id)
        assertEquals("João", requestDto.clientName)
        assertEquals("4567", requestDto.tableCode)
        assertEquals(2000, requestDto.totalInCents)
        assertEquals(1, requestDto.items.size)
        assertEquals(2, requestDto.items.first().quantity)
    }
}
