package com.temperoarretado.ordermealsrestaurantversion1.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.temperoarretado.ordermealsrestaurantversion1.data.local.dao.OrderDao
import com.temperoarretado.ordermealsrestaurantversion1.data.local.dao.ProductDao
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.OrderItemEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.ProductEntity

@Database(
    entities = [
        ProductEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao

    companion object {
        private const val DATABASE_NAME = "tempero_arretado.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
        }
    }
}
