package com.temperoarretado.ordermealsrestaurantversion1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderItemEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Transaction
    suspend fun saveOrderWithItems(order: OrderEntity, items: List<OrderItemEntity>) {
        insertOrder(order)
        insertOrderItems(items)
    }

    @Transaction
    @Query("SELECT * FROM orders WHERE tableCode = :tableCode ORDER BY createdAtMillis DESC")
    fun observeOrdersByTable(tableCode: String): Flow<List<OrderWithItems>>

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String)
}
