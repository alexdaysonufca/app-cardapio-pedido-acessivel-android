package com.temperoarretado.ordermealsrestaurantversion1

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.temperoarretado.ordermealsrestaurantversion1.databinding.ActivityRestaurantMainMenuBinding
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.MenuViewModel
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.ProductAdapter
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.ProductListItem
import kotlinx.coroutines.launch

class RestaurantMainMenu : AppCompatActivity() {

    private lateinit var binding: ActivityRestaurantMainMenuBinding
    private val viewModel: MenuViewModel by viewModels()
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRestaurantMainMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupCategoryFilters()
        observeUiState()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter()
        binding.recyclerViewProducts.apply {
            layoutManager = LinearLayoutManager(this@RestaurantMainMenu)
            adapter = productAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupCategoryFilters() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val category = when (checkedId) {
                R.id.chip_starter -> ProductCategory.STARTER
                R.id.chip_main_course -> ProductCategory.MAIN_COURSE
                R.id.chip_drinks -> ProductCategory.DRINKS
                R.id.chip_desserts -> ProductCategory.DESSERTS
                else -> null
            }
            viewModel.selectCategory(category)
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.textListTitle.text = getString(categoryTitleRes(state.selectedCategory))
                    productAdapter.submitList(
                        state.products.map { product -> ProductListItem(product = product) }
                    )
                }
            }
        }
    }

    private fun categoryTitleRes(category: ProductCategory?): Int = when (category) {
        ProductCategory.STARTER -> R.string.category_starter
        ProductCategory.MAIN_COURSE -> R.string.category_main_course
        ProductCategory.DRINKS -> R.string.category_drinks
        ProductCategory.DESSERTS -> R.string.category_desserts
        null -> R.string.category_all
    }
}
