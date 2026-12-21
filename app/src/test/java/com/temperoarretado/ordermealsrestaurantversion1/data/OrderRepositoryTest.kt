package com.temperoarretado.ordermealsrestaurantversion1.data

import com.temperoarretado.ordermealsrestaurantversion1.data.local.dao.OrderDao
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderItemEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderWithItems
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.RemoteOrderDataSource
import com.temperoarretado.ordermealsrestaurantversion1.model.CartItem
import com.temperoarretado.ordermealsrestaurantversion1.model.Order
import com.temperoarretado.ordermealsrestaurantversion1.model.OrderStatus
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import com.temperoarretado.ordermealsrestaurantversion1.model.TableSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class OrderRepositoryTest {

    private class FakeOrderDao : OrderDao {
        private val orders = MutableStateFlow<List<OrderEntity>>(emptyList())
        private val items = MutableStateFlow<List<OrderItemEntity>>(emptyList())

        override suspend fun insertOrder(order: OrderEntity) {
            orders.value = orders.value.filterNot { it.id == order.id } + order
        }

        override suspend fun insertOrderItems(items: List<OrderItemEntity>) {
            this.items.value = this.items.value + items
        }

        override fun observeOrdersByTable(tableCode: String): Flow<List<OrderWithItems>> {
            return orders.map { list ->
                list.filter { it.tableCode == tableCode }
                    .sortedByDescending { it.createdAtMillis }
                    .map { order ->
                        OrderWithItems(
                            order = order,
                            items = items.value.filter { it.orderId == order.id }
                        )
                    }
            }
        }

        override suspend fun updateOrderStatus(orderId: String, status: String) {
            orders.value = orders.value.map { order ->
                if (order.id == orderId) order.copy(status = status) else order
            }
        }
    }

    private fun sampleOrder(id: String, tableCode: String = "1234"): Order {
        val product = Product(
            id = "p1",
            name = "Acarajé",
            description = "Entrada",
            preparationTimeMinutes = 25,
            priceInCents = 1400,
            category = ProductCategory.STARTER,
            imageRes = 0
        )
        return Order(
            id = id,
            session = TableSession(clientName = "Ana", tableCode = tableCode),
            items = listOf(CartItem(product = product, quantity = 2)),
            notes = "Sem pimenta"
        )
    }

    @Test
    fun `submitAndSyncOrder saves locally and marks SENT when remote succeeds`() = runTest {
        val dao = FakeOrderDao()
        val remote = object : RemoteOrderDataSource {
            override suspend fun submitOrder(order: Order): Boolean = true
        }
        val repository = RoomOrderRepository(orderDao = dao, remoteDataSource = remote)

        val status = repository.submitAndSyncOrder(sampleOrder("ORD1"))

        assertEquals(OrderStatus.SENT, status)
        val stored = repository.observeOrdersByTable("1234").first()
        assertEquals(1, stored.size)
        assertEquals(OrderStatus.SENT, stored.first().status)
    }

    @Test
    fun `submitAndSyncOrder preserves order as PENDING when offline`() = runTest {
        val dao = FakeOrderDao()
        val remote = object : RemoteOrderDataSource {
            override suspend fun submitOrder(order: Order): Boolean {
                throw IOException("Offline")
            }
        }
        val repository = RoomOrderRepository(orderDao = dao, remoteDataSource = remote)

        val status = repository.submitAndSyncOrder(sampleOrder("ORD2"))

        assertEquals(OrderStatus.PENDING, status)
        val stored = repository.observeOrdersByTable("1234").first()
        assertEquals(1, stored.size)
        assertEquals(OrderStatus.PENDING, stored.first().status)
    }

    @Test
    fun `observeOrdersByTable isolates orders per table code`() = runTest {
        val dao = FakeOrderDao()
        val repository = RoomOrderRepository(orderDao = dao, remoteDataSource = null)

        repository.saveOrder(sampleOrder("ORD_A", tableCode = "1001"))
        repository.saveOrder(sampleOrder("ORD_B", tableCode = "2002"))

        val table1001 = repository.observeOrdersByTable("1001").first()
        assertEquals(1, table1001.size)
        assertEquals("ORD_A", table1001.first().id)
    }
}
