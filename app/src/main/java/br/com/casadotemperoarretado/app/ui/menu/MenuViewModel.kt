package br.com.casadotemperoarretado.app.ui.menu

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.casadotemperoarretado.app.data.MenuRepository
import br.com.casadotemperoarretado.app.data.OrderRepository
import br.com.casadotemperoarretado.app.data.RoomMenuRepository
import br.com.casadotemperoarretado.app.data.RoomOrderRepository
import br.com.casadotemperoarretado.app.data.local.AppDatabase
import br.com.casadotemperoarretado.app.data.remote.RetrofitRemoteDataSource
import br.com.casadotemperoarretado.app.model.CartItem
import br.com.casadotemperoarretado.app.model.Order
import br.com.casadotemperoarretado.app.model.OrderStatus
import br.com.casadotemperoarretado.app.model.Product
import br.com.casadotemperoarretado.app.model.ProductCategory
import br.com.casadotemperoarretado.app.model.TableSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class MenuUiState(
    val selectedCategory: ProductCategory? = null,
    val products: List<Product> = emptyList(),
    val cartQuantities: Map<String, Int> = emptyMap(),
    val cartItems: List<CartItem> = emptyList(),
    val tableOrders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val isOfflineMode: Boolean = false
) {
    val productItems: List<ProductListItem>
        get() = products.map { product ->
            ProductListItem(
                product = product,
                quantity = cartQuantities[product.id] ?: 0
            )
        }

    val totalItemCount: Int
        get() = cartItems.sumOf { it.quantity }

    val totalInCents: Int
        get() = cartItems.sumOf { it.subtotalInCents }

    val hasItemsInCart: Boolean
        get() = cartItems.isNotEmpty()
}

class MenuViewModel(
    private val menuRepository: MenuRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private var allProducts: List<Product> = emptyList()
    private var allProductsById: Map<String, Product> = emptyMap()
    private var ordersJob: Job? = null

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            menuRepository.ensureSeeded()
            syncMenu()
        }
        viewModelScope.launch {
            menuRepository.observeAllProducts().collect { products ->
                allProducts = products
                allProductsById = products.associateBy { it.id }
                _uiState.update { current ->
                    current.copy(
                        products = filterProducts(products, current.selectedCategory),
                        cartItems = buildCartItems(current.cartQuantities)
                    )
                }
            }
        }
    }

    fun syncMenu() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = menuRepository.syncMenu()
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    isOfflineMode = result.isFailure
                )
            }
        }
    }

    fun bindTableSession(tableCode: String) {
        if (tableCode.isBlank()) return
        ordersJob?.cancel()
        ordersJob = viewModelScope.launch {
            orderRepository.observeOrdersByTable(tableCode).collect { orders ->
                _uiState.update { current -> current.copy(tableOrders = orders) }
            }
        }
    }

    fun selectCategory(category: ProductCategory?) {
        _uiState.update { current ->
            current.copy(
                selectedCategory = category,
                products = filterProducts(allProducts, category)
            )
        }
    }

    fun increaseQuantity(product: Product) {
        updateQuantity(product.id) { currentQty -> currentQty + 1 }
    }

    fun decreaseQuantity(product: Product) {
        updateQuantity(product.id) { currentQty -> (currentQty - 1).coerceAtLeast(0) }
    }

    fun removeItem(productId: String) {
        updateQuantity(productId) { 0 }
    }

    fun clearCart() {
        _uiState.update { current ->
            current.copy(
                cartQuantities = emptyMap(),
                cartItems = emptyList()
            )
        }
    }

    fun confirmOrder(session: TableSession, notes: String): Order? {
        val currentItems = _uiState.value.cartItems
        if (currentItems.isEmpty()) return null

        val order = Order(
            id = UUID.randomUUID().toString().take(8).uppercase(),
            session = session,
            items = currentItems,
            notes = notes.trim(),
            status = OrderStatus.PENDING
        )
        clearCart()
        viewModelScope.launch {
            orderRepository.submitAndSyncOrder(order)
        }
        return order
    }

    private fun updateQuantity(productId: String, transform: (Int) -> Int) {
        _uiState.update { current ->
            val updatedMap = current.cartQuantities.toMutableMap()
            val newQty = transform(updatedMap[productId] ?: 0)
            if (newQty <= 0) {
                updatedMap.remove(productId)
            } else {
                updatedMap[productId] = newQty
            }

            current.copy(
                cartQuantities = updatedMap,
                cartItems = buildCartItems(updatedMap)
            )
        }
    }

    private fun buildCartItems(quantities: Map<String, Int>): List<CartItem> {
        return quantities.mapNotNull { (id, qty) ->
            allProductsById[id]?.let { product -> CartItem(product = product, quantity = qty) }
        }
    }

    private fun filterProducts(products: List<Product>, category: ProductCategory?): List<Product> {
        if (category == null) return products
        return products.filter { it.category == category }
    }
}

class MenuViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = AppDatabase.getInstance(context)
        val remoteDataSource = RetrofitRemoteDataSource()
        return MenuViewModel(
            menuRepository = RoomMenuRepository(db.productDao(), remoteDataSource),
            orderRepository = RoomOrderRepository(db.orderDao(), remoteDataSource)
        ) as T
    }
}
