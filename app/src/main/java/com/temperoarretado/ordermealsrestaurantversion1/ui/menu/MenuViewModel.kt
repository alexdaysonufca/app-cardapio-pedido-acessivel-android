package com.temperoarretado.ordermealsrestaurantversion1.ui.menu

import androidx.lifecycle.ViewModel
import com.temperoarretado.ordermealsrestaurantversion1.data.LocalMenuRepository
import com.temperoarretado.ordermealsrestaurantversion1.data.MenuRepository
import com.temperoarretado.ordermealsrestaurantversion1.model.CartItem
import com.temperoarretado.ordermealsrestaurantversion1.model.Order
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import com.temperoarretado.ordermealsrestaurantversion1.model.TableSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class MenuUiState(
    val selectedCategory: ProductCategory? = null,
    val products: List<Product> = emptyList(),
    val cartQuantities: Map<String, Int> = emptyMap(),
    val cartItems: List<CartItem> = emptyList()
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
    private val repository: MenuRepository = LocalMenuRepository()
) : ViewModel() {

    private val allProductsById: Map<String, Product> =
        repository.getAllProducts().associateBy { it.id }

    private val _uiState = MutableStateFlow(
        MenuUiState(
            selectedCategory = null,
            products = repository.getAllProducts()
        )
    )
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    fun selectCategory(category: ProductCategory?) {
        _uiState.update { current ->
            current.copy(
                selectedCategory = category,
                products = repository.getProductsByCategory(category)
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
            notes = notes.trim()
        )
        clearCart()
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

            val updatedItems = updatedMap.mapNotNull { (id, qty) ->
                allProductsById[id]?.let { product -> CartItem(product = product, quantity = qty) }
            }

            current.copy(
                cartQuantities = updatedMap,
                cartItems = updatedItems
            )
        }
    }
}
