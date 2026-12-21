package com.temperoarretado.ordermealsrestaurantversion1.data

import com.temperoarretado.ordermealsrestaurantversion1.data.local.dao.OrderDao
import com.temperoarretado.ordermealsrestaurantversion1.data.local.toDomain
import com.temperoarretado.ordermealsrestaurantversion1.data.local.toEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.local.toOrderItemEntity
import com.temperoarretado.ordermealsrestaurantversion1.model.Order
import com.temperoarretado.ordermealsrestaurantversion1.model.OrderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface OrderRepository {
    suspend fun saveOrder(order: Order)
    fun observeOrdersByTable(tableCode: String): Flow<List<Order>>
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus)
}

class RoomOrderRepository(
    private val orderDao: OrderDao
) : OrderRepository {

    override suspend fun saveOrder(order: Order) {
        val orderEntity = order.toEntity()
        val itemEntities = order.items.map { it.toOrderItemEntity(order.id) }
        orderDao.saveOrderWithItems(orderEntity, itemEntities)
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
