package com.temperoarretado.ordermealsrestaurantversion1.data

import com.temperoarretado.ordermealsrestaurantversion1.data.local.dao.ProductDao
import com.temperoarretado.ordermealsrestaurantversion1.data.local.toDomain
import com.temperoarretado.ordermealsrestaurantversion1.data.local.toEntity
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface MenuRepository {
    fun observeAllProducts(): Flow<List<Product>>
    fun observeProductsByCategory(category: ProductCategory?): Flow<List<Product>>
    suspend fun ensureSeeded()
    suspend fun saveProducts(products: List<Product>)
}

class RoomMenuRepository(
    private val productDao: ProductDao
) : MenuRepository {

    override fun observeAllProducts(): Flow<List<Product>> {
        return productDao.observeAll().map { entities -> entities.map { it.toDomain() } }
    }

    override fun observeProductsByCategory(category: ProductCategory?): Flow<List<Product>> {
        val source = if (category == null) {
            productDao.observeAll()
        } else {
            productDao.observeByCategory(category.name)
        }
        return source.map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun ensureSeeded() {
        if (productDao.count() == 0) {
            productDao.upsertAll(InitialMenuCatalog.products.map { it.toEntity() })
        }
    }

    override suspend fun saveProducts(products: List<Product>) {
        productDao.upsertAll(products.map { it.toEntity() })
    }
}
