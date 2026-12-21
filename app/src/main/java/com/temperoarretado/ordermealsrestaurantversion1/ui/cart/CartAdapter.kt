package com.temperoarretado.ordermealsrestaurantversion1.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.temperoarretado.ordermealsrestaurantversion1.R
import com.temperoarretado.ordermealsrestaurantversion1.databinding.CartItemBinding
import com.temperoarretado.ordermealsrestaurantversion1.model.CartItem
import com.temperoarretado.ordermealsrestaurantversion1.model.Product
import com.temperoarretado.ordermealsrestaurantversion1.util.CurrencyFormatter

class CartAdapter(
    private val onIncreaseClick: (Product) -> Unit,
    private val onDecreaseClick: (Product) -> Unit
) : ListAdapter<CartItem, CartAdapter.CartViewHolder>(CartDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = CartItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CartViewHolder(binding, onIncreaseClick, onDecreaseClick)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CartViewHolder(
        private val binding: CartItemBinding,
        private val onIncreaseClick: (Product) -> Unit,
        private val onDecreaseClick: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) {
            val context = binding.root.context
            binding.tvCartItemName.text = item.product.name
            binding.tvCartItemSubtotal.text = CurrencyFormatter.formatCents(item.subtotalInCents)
            binding.tvCartItemQty.text = item.quantity.toString()
            binding.tvCartItemQty.contentDescription =
                context.getString(R.string.cd_product_quantity, item.quantity)

            binding.btnCartDecrease.contentDescription = context.getString(
                R.string.cd_decrease_product_quantity,
                item.product.name,
                item.quantity
            )
            binding.btnCartIncrease.contentDescription = context.getString(
                R.string.cd_increase_product_quantity,
                item.product.name,
                item.quantity
            )

            binding.btnCartIncrease.setOnClickListener { onIncreaseClick(item.product) }
            binding.btnCartDecrease.setOnClickListener { onDecreaseClick(item.product) }
        }
    }

    private object CartDiffCallback : DiffUtil.ItemCallback<CartItem>() {
        override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
            return oldItem.product.id == newItem.product.id
        }

        override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
            return oldItem == newItem
        }
    }
}
