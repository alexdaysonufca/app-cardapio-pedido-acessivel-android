package com.temperoarretado.ordermealsrestaurantversion1.ui.menu

import android.provider.Settings
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.ViewCompat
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
    val quantity: Int = 0,
    val isPlayingAudioDescription: Boolean = false
)

class ProductAdapter(
    private val onIncreaseClick: (Product) -> Unit = {},
    private val onDecreaseClick: (Product) -> Unit = {},
    private val onAudioDescriptionClick: (Product) -> Unit = {}
) : ListAdapter<ProductListItem, ProductAdapter.ProductViewHolder>(ProductDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ProductItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(
            binding = binding,
            onIncreaseClick = onIncreaseClick,
            onDecreaseClick = onDecreaseClick,
            onAudioDescriptionClick = onAudioDescriptionClick
        )
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ProductViewHolder(
        private val binding: ProductItemBinding,
        private val onIncreaseClick: (Product) -> Unit,
        private val onDecreaseClick: (Product) -> Unit,
        private val onAudioDescriptionClick: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ProductListItem) {
            val context = binding.root.context
            val product = item.product
            val animationsEnabled = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) != 0f

            binding.imgProduct.load(product.imageUrl?.takeIf { it.isNotBlank() } ?: product.imageRes) {
                crossfade(animationsEnabled)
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
            binding.tvQuantity.contentDescription =
                context.getString(R.string.cd_product_quantity, item.quantity)

            binding.btnDecrease.isEnabled = item.quantity > 0
            binding.btnDecrease.alpha = if (item.quantity > 0) 1f else 0.4f
            binding.btnDecrease.contentDescription = context.getString(
                R.string.cd_decrease_product_quantity,
                product.name,
                item.quantity
            )
            binding.btnIncrease.contentDescription = context.getString(
                R.string.cd_increase_product_quantity,
                product.name,
                item.quantity
            )

            binding.btnAudioDescription.setText(
                if (item.isPlayingAudioDescription) {
                    R.string.btn_stop_audio_description
                } else {
                    R.string.btn_audio_description
                }
            )
            binding.btnAudioDescription.setIconResource(
                if (item.isPlayingAudioDescription) {
                    R.drawable.ic_stop_audio
                } else {
                    R.drawable.ic_audio_description
                }
            )
            binding.btnAudioDescription.contentDescription = context.getString(
                if (item.isPlayingAudioDescription) {
                    R.string.cd_stop_audio_description_product
                } else {
                    R.string.cd_audio_description_product
                },
                product.name
            )
            ViewCompat.setStateDescription(
                binding.btnAudioDescription,
                context.getString(
                    if (item.isPlayingAudioDescription) {
                        R.string.state_playing_audio
                    } else {
                        R.string.state_stopped_audio
                    }
                )
            )

            binding.btnIncrease.setOnClickListener { onIncreaseClick(product) }
            binding.btnDecrease.setOnClickListener { onDecreaseClick(product) }
            binding.btnAudioDescription.setOnClickListener { onAudioDescriptionClick(product) }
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
