package com.temperoarretado.ordermealsrestaurantversion1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.temperoarretado.ordermealsrestaurantversion1.databinding.ActivityRestaurantMainMenuBinding
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.model.ProductCategory
import com.temperoarretado.ordermealsrestaurantversion1.model.TableSession
import com.temperoarretado.ordermealsrestaurantversion1.ui.cart.CartBottomSheetDialogFragment
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.MenuUiState
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.MenuViewModel
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.MenuViewModelFactory
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.ProductAdapter
import com.temperoarretado.ordermealsrestaurantversion1.ui.orders.OrderHistoryBottomSheetDialogFragment
import com.temperoarretado.ordermealsrestaurantversion1.util.AudioDescriptionPlayer
import com.temperoarretado.ordermealsrestaurantversion1.util.CurrencyFormatter
import kotlinx.coroutines.launch

class RestaurantMainMenu : AppCompatActivity() {

    private lateinit var binding: ActivityRestaurantMainMenuBinding
    private val viewModel: MenuViewModel by viewModels { MenuViewModelFactory(applicationContext) }
    private lateinit var productAdapter: ProductAdapter
    private lateinit var audioDescriptionPlayer: AudioDescriptionPlayer
    private var tableSession: TableSession? = null
    private var activeAudioProductId: String? = null
    private var latestUiState: MenuUiState = MenuUiState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRestaurantMainMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyEdgeToEdgeInsets()
        setupAudioDescription()
        setupSessionHeader()
        setupRecyclerView()
        setupCategoryFilters()
        setupCartBar()
        setupOrderHistoryButton()
        setupOfflineBanner()
        observeUiState()
    }

    override fun onPause() {
        super.onPause()
        audioDescriptionPlayer.stop()
    }

    override fun onDestroy() {
        audioDescriptionPlayer.release()
        super.onDestroy()
    }

    private fun applyEdgeToEdgeInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupAudioDescription() {
        audioDescriptionPlayer = AudioDescriptionPlayer(
            context = this,
            onStateChanged = { activeId ->
                activeAudioProductId = activeId
                submitProductsToAdapter(latestUiState)
            },
            onUnavailable = {
                Toast.makeText(this, R.string.error_tts_unavailable, Toast.LENGTH_SHORT).show()
            }
        )
    }

    private fun setupSessionHeader() {
        val clientName = intent.getStringExtra(EXTRA_CLIENT_NAME).orEmpty()
        val tableCode = intent.getStringExtra(EXTRA_TABLE_CODE).orEmpty()
        if (clientName.isNotBlank() && tableCode.isNotBlank()) {
            tableSession = TableSession(clientName = clientName, tableCode = tableCode)
            binding.tvSessionInfo.text =
                getString(R.string.session_header_format, clientName, tableCode)
            binding.tvSessionInfo.visibility = View.VISIBLE
            viewModel.bindTableSession(tableCode)
        } else {
            viewModel.bindTableSession(getString(R.string.default_table_code))
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            onIncreaseClick = viewModel::increaseQuantity,
            onDecreaseClick = viewModel::decreaseQuantity,
            onAudioDescriptionClick = ::toggleProductAudioDescription
        )
        binding.recyclerViewProducts.apply {
            layoutManager = LinearLayoutManager(this@RestaurantMainMenu)
            adapter = productAdapter
            setHasFixedSize(true)
        }
    }

    private fun toggleProductAudioDescription(product: Product) {
        val text = product.imageAudioDescription.ifBlank {
            getString(R.string.cd_product_image, product.name)
        }
        audioDescriptionPlayer.toggle(itemId = product.id, descriptionText = text)
    }

    private fun setupCategoryFilters() {
        updateChipAccessibilityStates(binding.chipGroupCategories.checkedChipId)
        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            updateChipAccessibilityStates(checkedId)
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

    private fun updateChipAccessibilityStates(checkedId: Int) {
        for (index in 0 until binding.chipGroupCategories.childCount) {
            val chip = binding.chipGroupCategories.getChildAt(index) as? Chip ?: continue
            ViewCompat.setStateDescription(
                chip,
                getString(
                    if (chip.id == checkedId) R.string.state_selected else R.string.state_not_selected
                )
            )
        }
    }

    private fun setupCartBar() {
        val openCart: (View) -> Unit = {
            if (supportFragmentManager.findFragmentByTag(CartBottomSheetDialogFragment.TAG) == null) {
                CartBottomSheetDialogFragment
                    .newInstance(tableSession)
                    .show(supportFragmentManager, CartBottomSheetDialogFragment.TAG)
            }
        }
        binding.cardCartBar.setOnClickListener(openCart)
        binding.btnViewCart.setOnClickListener(openCart)
    }

    private fun setupOrderHistoryButton() {
        binding.btnOrderHistory.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag(OrderHistoryBottomSheetDialogFragment.TAG) == null) {
                OrderHistoryBottomSheetDialogFragment()
                    .show(supportFragmentManager, OrderHistoryBottomSheetDialogFragment.TAG)
            }
        }
    }

    private fun setupOfflineBanner() {
        binding.btnRetrySync.setOnClickListener {
            viewModel.syncMenu()
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    latestUiState = state
                    binding.progressSync.visibility =
                        if (state.isLoading) View.VISIBLE else View.GONE
                    binding.cardOfflineBanner.visibility =
                        if (state.isOfflineMode && !state.isLoading) View.VISIBLE else View.GONE
                    binding.textListTitle.text = getString(categoryTitleRes(state.selectedCategory))
                    submitProductsToAdapter(state)

                    binding.cardCartBar.visibility =
                        if (state.hasItemsInCart) View.VISIBLE else View.GONE
                    if (state.hasItemsInCart) {
                        binding.tvCartCount.text = resources.getQuantityString(
                            R.plurals.cart_items_count,
                            state.totalItemCount,
                            state.totalItemCount
                        )
                        binding.tvCartTotal.text =
                            CurrencyFormatter.formatCents(state.totalInCents)
                    }
                }
            }
        }
    }

    private fun submitProductsToAdapter(state: MenuUiState) {
        productAdapter.submitList(
            state.productItems.map { item ->
                item.copy(isPlayingAudioDescription = item.product.id == activeAudioProductId)
            }
        )
    }

    private fun categoryTitleRes(category: ProductCategory?): Int = when (category) {
        ProductCategory.STARTER -> R.string.category_starter
        ProductCategory.MAIN_COURSE -> R.string.category_main_course
        ProductCategory.DRINKS -> R.string.category_drinks
        ProductCategory.DESSERTS -> R.string.category_desserts
        null -> R.string.category_all
    }

    companion object {
        private const val EXTRA_CLIENT_NAME = "extra_client_name"
        private const val EXTRA_TABLE_CODE = "extra_table_code"

        fun createIntent(context: Context, session: TableSession): Intent {
            return Intent(context, RestaurantMainMenu::class.java).apply {
                putExtra(EXTRA_CLIENT_NAME, session.clientName)
                putExtra(EXTRA_TABLE_CODE, session.tableCode)
            }
        }
    }
}
