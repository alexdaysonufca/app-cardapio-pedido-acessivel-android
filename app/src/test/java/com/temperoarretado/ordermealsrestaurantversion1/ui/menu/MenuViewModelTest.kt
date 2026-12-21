package com.temperoarretado.ordermealsrestaurantversion1.ui.menu

import com.temperoarretado.ordermealsrestaurantversion1.data.MenuRepository
import com.temperoarretado.ordermealsrestaurantversion1.data.OrderRepository
import com.temperoarretado.ordermealsrestaurantversion1.model.Order
import com.temperoarretado.ordermealsrestaurantversion1.model.OrderStatus
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import com.temperoarretado.ordermealsrestaurantversion1.model.TableSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private val starter = Product(
        id = "p1",
        name = "Acarajé",
        description = "Entrada baiana",
        preparationTimeMinutes = 25,
        priceInCents = 1400,
        category = ProductCategory.STARTER,
        imageRes = 0
    )

    private val drink = Product(
        id = "p2",
        name = "Suco de Cajá",
        description = "Bebida gelada",
        preparationTimeMinutes = 5,
        priceInCents = 900,
        category = ProductCategory.DRINKS,
        imageRes = 0
    )

    private lateinit var savedOrdersFlow: MutableStateFlow<List<Order>>
    private var shouldFailSync: Boolean = false
    private lateinit var viewModel: MenuViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        shouldFailSync = false
        val productsFlow = MutableStateFlow(listOf(starter, drink))
        savedOrdersFlow = MutableStateFlow(emptyList())

        val fakeMenuRepository = object : MenuRepository {
            override fun observeAllProducts(): Flow<List<Product>> = productsFlow
            override fun observeProductsByCategory(category: ProductCategory?): Flow<List<Product>> {
                return productsFlow.map { list ->
                    if (category == null) list else list.filter { it.category == category }
                }
            }
            override suspend fun ensureSeeded() = Unit
            override suspend fun saveProducts(products: List<Product>) {
                productsFlow.value = products
            }
            override suspend fun syncMenu(): Result<Unit> {
                return if (shouldFailSync) {
                    Result.failure(IOException("Sem conexão"))
                } else {
                    Result.success(Unit)
                }
            }
        }

        val fakeOrderRepository = object : OrderRepository {
            override suspend fun saveOrder(order: Order) {
                savedOrdersFlow.value = listOf(order) + savedOrdersFlow.value
            }

            override suspend fun submitAndSyncOrder(order: Order): OrderStatus {
                val finalStatus = if (shouldFailSync) OrderStatus.PENDING else OrderStatus.SENT
                saveOrder(order.copy(status = finalStatus))
                return finalStatus
            }

            override fun observeOrdersByTable(tableCode: String): Flow<List<Order>> {
                return savedOrdersFlow.map { list ->
                    list.filter { it.session.tableCode == tableCode }
                }
            }

            override suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
                savedOrdersFlow.value = savedOrdersFlow.value.map { order ->
                    if (order.id == orderId) order.copy(status = status) else order
                }
            }
        }

        viewModel = MenuViewModel(fakeMenuRepository, fakeOrderRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state shows all products, empty cart and online sync success`() {
        val state = viewModel.uiState.value

        assertNull(state.selectedCategory)
        assertEquals(2, state.products.size)
        assertFalse(state.hasItemsInCart)
        assertFalse(state.isLoading)
        assertFalse(state.isOfflineMode)
    }

    @Test
    fun `syncMenu enables offline mode on failure while keeping cached products`() {
        shouldFailSync = true
        viewModel.syncMenu()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isOfflineMode)
        assertEquals(2, state.products.size)
    }

    @Test
    fun `selectCategory filters products properly`() {
        viewModel.selectCategory(ProductCategory.DRINKS)
        val filtered = viewModel.uiState.value

        assertEquals(ProductCategory.DRINKS, filtered.selectedCategory)
        assertEquals(listOf(drink), filtered.products)

        viewModel.selectCategory(null)
        assertEquals(2, viewModel.uiState.value.products.size)
    }

    @Test
    fun `increase and decrease quantities update cart totals accurately`() {
        viewModel.increaseQuantity(starter)
        viewModel.increaseQuantity(starter)
        viewModel.increaseQuantity(drink)

        var state = viewModel.uiState.value
        assertTrue(state.hasItemsInCart)
        assertEquals(3, state.totalItemCount)
        assertEquals(3700, state.totalInCents)

        viewModel.decreaseQuantity(starter)
        state = viewModel.uiState.value
        assertEquals(2, state.totalItemCount)
        assertEquals(2300, state.totalInCents)

        viewModel.decreaseQuantity(drink)
        state = viewModel.uiState.value
        assertEquals(1, state.totalItemCount)
        assertEquals(1400, state.totalInCents)
    }

    @Test
    fun `decreaseQuantity never goes below zero`() {
        viewModel.decreaseQuantity(starter)

        val state = viewModel.uiState.value
        assertFalse(state.hasItemsInCart)
        assertEquals(0, state.totalItemCount)
    }

    @Test
    fun `confirmOrder creates order, syncs and persists in repository and clears cart`() {
        val session = TableSession(clientName = "Maria", tableCode = "1020")
        viewModel.bindTableSession(session.tableCode)
        viewModel.increaseQuantity(starter)
        viewModel.increaseQuantity(drink)

        val order = viewModel.confirmOrder(session, "  Sem cebola  ")

        assertNotNull(order)
        assertEquals(session, order!!.session)
        assertEquals(2, order.totalItemCount)
        assertEquals(2300, order.totalInCents)
        assertEquals("Sem cebola", order.notes)
        assertFalse(viewModel.uiState.value.hasItemsInCart)
        assertEquals(1, viewModel.uiState.value.tableOrders.size)
        assertEquals(OrderStatus.SENT, viewModel.uiState.value.tableOrders.first().status)
    }

    @Test
    fun `confirmOrder keeps PENDING status locally when offline`() {
        shouldFailSync = true
        val session = TableSession(clientName = "Maria", tableCode = "1020")
        viewModel.bindTableSession(session.tableCode)
        viewModel.increaseQuantity(starter)

        viewModel.confirmOrder(session, "")

        assertEquals(1, viewModel.uiState.value.tableOrders.size)
        assertEquals(OrderStatus.PENDING, viewModel.uiState.value.tableOrders.first().status)
    }

    @Test
    fun `confirmOrder returns null when cart is empty`() {
        val session = TableSession(clientName = "Maria", tableCode = "1020")

        val order = viewModel.confirmOrder(session, "")

        assertNull(order)
    }
}
