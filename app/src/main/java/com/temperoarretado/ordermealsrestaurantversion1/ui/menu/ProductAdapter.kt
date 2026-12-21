package com.temperoarretado.ordermealsrestaurantversion1.ui.menu

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.temperoarretado.ordermealsrestaurantversion1.R
import com.temperoarretado.ordermealsrestaurantversion1.databinding.ProductItemBinding
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.util.CurrencyFormatter

data class ProductListItem(
    val product: Product,
    val quantity: Int = 0
)

class ProductAdapter(
    private val onIncreaseClick: (Product) -> Unit = {},
    private val onDecreaseClick: (Product) -> Unit = {}
) : ListAdapter<ProductListItem, ProductAdapter.ProductViewHolder>(ProductDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ProductItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding, onIncreaseClick, onDecreaseClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ProductViewHolder(
        private val binding: ProductItemBinding,
        private val onIncreaseClick: (Product) -> Unit,
        private val onDecreaseClick: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ProductListItem) {
            val context = binding.root.context
            val product = item.product

            binding.imgProduct.load(product.imageUrl?.takeIf { it.isNotBlank() } ?: product.imageRes) {
                crossfade(true)
                placeholder(product.imageRes)
                error(product.imageRes)
            }
            binding.imgProduct.contentDescription =
                product.imageAudioDescription.ifBlank {
                    context.getString(R.string.cd_product_image, product.name)
                }

            binding.tvProductName.text = product.name
            binding.tvProductDescription.text = product.description
            binding.tvPrepTime.text =
                context.getString(R.string.prep_time_format, product.preparationTimeMinutes)
            binding.tvProductPrice.text = CurrencyFormatter.formatCents(product.priceInCents)
            binding.tvQuantity.text = item.quantity.toString()

            binding.btnDecrease.isEnabled = item.quantity > 0
            binding.btnDecrease.alpha = if (item.quantity > 0) 1f else 0.4f

            binding.btnIncrease.setOnClickListener { onIncreaseClick(product) }
            binding.btnDecrease.setOnClickListener { onDecreaseClick(product) }
        }
    }

    private object ProductDiffCallback : DiffUtil.ItemCallback<ProductListItem>() {
        override fun areItemsTheSame(oldItem: ProductListItem, newItem: ProductListItem): Boolean {
            return oldItem.product.id == newItem.product.id
        }

        override fun areContentsTheSame(oldItem: ProductListItem, newItem: ProductListItem): Boolean {
            return oldItem == newItem
        }
    }
}
