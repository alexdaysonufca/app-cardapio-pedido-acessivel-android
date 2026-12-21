package com.temperoarretado.ordermealsrestaurantversion1.ui.menu

import com.temperoarretado.ordermealsrestaurantversion1.data.MenuRepository
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import com.temperoarretado.ordermealsrestaurantversion1.model.TableSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MenuViewModelTest {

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

    private lateinit var viewModel: MenuViewModel

    @Before
    fun setUp() {
        val fakeRepository = object : MenuRepository {
            private val items = listOf(starter, drink)
            override fun getAllProducts(): List<Product> = items
            override fun getProductsByCategory(category: ProductCategory?): List<Product> {
                return if (category == null) items else items.filter { it.category == category }
            }
        }
        viewModel = MenuViewModel(fakeRepository)
    }

    @Test
    fun `initial state shows all products and empty cart`() {
        val state = viewModel.uiState.value

        assertNull(state.selectedCategory)
        assertEquals(2, state.products.size)
        assertFalse(state.hasItemsInCart)
        assertEquals(0, state.totalItemCount)
        assertEquals(0, state.totalInCents)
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
    fun `confirmOrder creates order and clears cart`() {
        val session = TableSession(clientName = "Maria", tableCode = "1020")
        viewModel.increaseQuantity(starter)
        viewModel.increaseQuantity(drink)

        val order = viewModel.confirmOrder(session, "  Sem cebola  ")

        assertNotNull(order)
        assertEquals(session, order!!.session)
        assertEquals(2, order.totalItemCount)
        assertEquals(2300, order.totalInCents)
        assertEquals("Sem cebola", order.notes)
        assertFalse(viewModel.uiState.value.hasItemsInCart)
    }

    @Test
    fun `confirmOrder returns null when cart is empty`() {
        val session = TableSession(clientName = "Maria", tableCode = "1020")

        val order = viewModel.confirmOrder(session, "")

        assertNull(order)
    }
}
