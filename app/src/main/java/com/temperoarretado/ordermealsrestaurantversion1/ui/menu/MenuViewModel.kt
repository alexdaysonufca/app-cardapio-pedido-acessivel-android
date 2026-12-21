package com.temperoarretado.ordermealsrestaurantversion1.ui.menu

import androidx.lifecycle.ViewModel
import com.temperoarretado.ordermealsrestaurantversion1.data.LocalMenuRepository
import com.temperoarretado.ordermealsrestaurantversion1.data.MenuRepository
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MenuUiState(
    val selectedCategory: ProductCategory? = null,
    val products: List<Product> = emptyList()
)

class MenuViewModel(
    private val repository: MenuRepository = LocalMenuRepository()
) : ViewModel() {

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
}
