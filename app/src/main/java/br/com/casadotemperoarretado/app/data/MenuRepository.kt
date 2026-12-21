package br.com.casadotemperoarretado.app.data

import br.com.casadotemperoarretado.app.data.local.dao.ProductDao
import br.com.casadotemperoarretado.app.data.local.toDomain
import br.com.casadotemperoarretado.app.data.local.toEntity
import br.com.casadotemperoarretado.app.data.remote.RemoteMenuDataSource
import br.com.casadotemperoarretado.app.model.Product
import br.com.casadotemperoarretado.app.model.ProductCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface MenuRepository {
    fun observeAllProducts(): Flow<List<Product>>
    fun observeProductsByCategory(category: ProductCategory?): Flow<List<Product>>
    suspend fun ensureSeeded()
    suspend fun saveProducts(products: List<Product>)
    suspend fun syncMenu(): Result<Unit>
}

class RoomMenuRepository(
    private val productDao: ProductDao,
    private val remoteDataSource: RemoteMenuDataSource? = null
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
        if (productDao.count() == 0 ||
            productDao.countWithoutImageUrl() > 0 ||
            productDao.countByName("Acarajé") > 0
        ) {
            productDao.upsertAll(InitialMenuCatalog.products.map { it.toEntity() })
        }
    }

    override suspend fun saveProducts(products: List<Product>) {
        productDao.upsertAll(products.map { it.toEntity() })
    }

    override suspend fun syncMenu(): Result<Unit> {
        val remote = remoteDataSource
            ?: return Result.failure(IllegalStateException("Fonte remota não configurada."))
        return runCatching {
            val remoteProducts = remote.fetchMenu()
            if (remoteProducts.isNotEmpty()) {
                productDao.upsertAll(remoteProducts.map { it.toEntity() })
            }
        }
    }
}
