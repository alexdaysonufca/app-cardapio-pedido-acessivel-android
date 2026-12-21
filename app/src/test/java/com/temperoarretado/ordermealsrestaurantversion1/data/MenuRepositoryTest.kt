package com.temperoarretado.ordermealsrestaurantversion1.data

import com.temperoarretado.ordermealsrestaurantversion1.data.local.dao.ProductDao
import com.temperoarretado.ordermealsrestaurantversion1.data.local.entity.ProductEntity
import com.temperoarretado.ordermealsrestaurantversion1.data.remote.RemoteMenuDataSource
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MenuRepositoryTest {

    private class FakeProductDao : ProductDao {
        private val items = MutableStateFlow<List<ProductEntity>>(emptyList())

        override fun observeAll(): Flow<List<ProductEntity>> = items

        override fun observeByCategory(category: String): Flow<List<ProductEntity>> =
            items.map { list -> list.filter { it.category == category } }

        override suspend fun count(): Int = items.value.size

        override suspend fun countWithoutImageUrl(): Int =
            items.value.count { it.imageUrl.isNullOrBlank() }

        override suspend fun countByName(name: String): Int =
            items.value.count { it.name == name }

        override suspend fun upsertAll(products: List<ProductEntity>) {
            val map = items.value.associateBy { it.id }.toMutableMap()
            products.forEach { map[it.id] = it }
            items.value = map.values.toList()
        }
    }

    @Test
    fun `initial catalog has valid HTTPS image URLs and audio descriptions for all dishes`() {
        assertTrue(InitialMenuCatalog.products.isNotEmpty())
        InitialMenuCatalog.products.forEach { product ->
            assertTrue("Preço inválido em ${product.name}", product.priceInCents > 0)
            assertTrue(
                "URL de imagem ausente ou insegura em ${product.name}",
                product.imageUrl?.startsWith("https://") == true
            )
            assertTrue(
                "Audiodescrição ausente em ${product.name}",
                product.imageAudioDescription.isNotBlank()
            )
        }
    }

    @Test
    fun `ensureSeeded populates Room DAO when empty`() = runTest {
        val dao = FakeProductDao()
        val repository = RoomMenuRepository(productDao = dao, remoteDataSource = null)

        repository.ensureSeeded()

        val saved = repository.observeAllProducts().first()
        assertEquals(InitialMenuCatalog.products.size, saved.size)
    }

    @Test
    fun `syncMenu updates local cache when remote succeeds`() = runTest {
        val dao = FakeProductDao()
        val remoteProduct = Product(
            id = "remote_01",
            name = "Panelada Cearense",
            description = "Prato típico tradicional",
            preparationTimeMinutes = 45,
            priceInCents = 3900,
            category = ProductCategory.MAIN_COURSE,
            imageRes = 0,
            imageUrl = "https://example.com/panelada.jpg",
            imageAudioDescription = "Tigela fumegante de panelada cearense."
        )
        val remote = object : RemoteMenuDataSource {
            override suspend fun fetchMenu(): List<Product> = listOf(remoteProduct)
        }
        val repository = RoomMenuRepository(productDao = dao, remoteDataSource = remote)

        val result = repository.syncMenu()

        assertTrue(result.isSuccess)
        val saved = repository.observeAllProducts().first()
        assertEquals(1, saved.size)
        assertEquals("Panelada Cearense", saved.first().name)
    }

    @Test
    fun `syncMenu returns failure and preserves local cache when offline`() = runTest {
        val dao = FakeProductDao()
        val remote = object : RemoteMenuDataSource {
            override suspend fun fetchMenu(): List<Product> {
                throw IOException("Sem internet")
            }
        }
        val repository = RoomMenuRepository(productDao = dao, remoteDataSource = remote)
        repository.ensureSeeded()

        val result = repository.syncMenu()

        assertTrue(result.isFailure)
        val cached = repository.observeAllProducts().first()
        assertEquals(InitialMenuCatalog.products.size, cached.size)
    }
}
