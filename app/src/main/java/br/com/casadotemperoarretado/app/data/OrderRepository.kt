package br.com.casadotemperoarretado.app.data

import br.com.casadotemperoarretado.app.data.local.dao.OrderDao
import br.com.casadotemperoarretado.app.data.local.toDomain
import br.com.casadotemperoarretado.app.data.local.toEntity
import br.com.casadotemperoarretado.app.data.local.toOrderItemEntity
import br.com.casadotemperoarretado.app.data.remote.RemoteOrderDataSource
import br.com.casadotemperoarretado.app.model.Order
import br.com.casadotemperoarretado.app.model.OrderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface OrderRepository {
    suspend fun saveOrder(order: Order)
    suspend fun submitAndSyncOrder(order: Order): OrderStatus
    fun observeOrdersByTable(tableCode: String): Flow<List<Order>>
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus)
}

class RoomOrderRepository(
    private val orderDao: OrderDao,
    private val remoteDataSource: RemoteOrderDataSource? = null
) : OrderRepository {

    override suspend fun saveOrder(order: Order) {
        val orderEntity = order.toEntity()
        val itemEntities = order.items.map { it.toOrderItemEntity(order.id) }
        orderDao.saveOrderWithItems(orderEntity, itemEntities)
    }

    override suspend fun submitAndSyncOrder(order: Order): OrderStatus {
        val localOrder = order.copy(status = OrderStatus.PENDING)
        saveOrder(localOrder)

        val remote = remoteDataSource ?: return OrderStatus.PENDING
        val synced = runCatching { remote.submitOrder(localOrder) }.getOrDefault(false)
        return if (synced) {
            orderDao.updateOrderStatus(localOrder.id, OrderStatus.SENT.name)
            OrderStatus.SENT
        } else {
            OrderStatus.PENDING
        }
    }

    override fun observeOrdersByTable(tableCode: String): Flow<List<Order>> {
        return orderDao.observeOrdersByTable(tableCode).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        orderDao.updateOrderStatus(orderId, status.name)
    }
}
