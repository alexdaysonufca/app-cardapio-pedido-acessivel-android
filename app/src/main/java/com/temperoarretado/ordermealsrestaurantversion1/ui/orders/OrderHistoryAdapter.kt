package com.temperoarretado.ordermealsrestaurantversion1.ui.orders

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.temperoarretado.ordermealsrestaurantversion1.R
import com.temperoarretado.ordermealsrestaurantversion1.databinding.OrderHistoryItemBinding
import com.temperoarretado.ordermealsrestaurantversion1.model.Order
import com.temperoarretado.ordermealsrestaurantversion1.model.OrderStatus
import com.temperoarretado.ordermealsrestaurantversion1.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderHistoryAdapter :
    ListAdapter<Order, OrderHistoryAdapter.OrderHistoryViewHolder>(OrderDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderHistoryViewHolder {
        val binding = OrderHistoryItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderHistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderHistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class OrderHistoryViewHolder(
        private val binding: OrderHistoryItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))

        fun bind(order: Order) {
            val context = binding.root.context
            binding.tvOrderNumber.text = context.getString(R.string.order_number_format, order.id)
            binding.tvOrderStatus.text = context.getString(
                when (order.status) {
                    OrderStatus.PENDING -> R.string.order_status_pending
                    OrderStatus.SENT -> R.string.order_status_sent
                    OrderStatus.CONFIRMED -> R.string.order_status_confirmed
                }
            )
            binding.tvOrderItemsSummary.text = order.items.joinToString(" • ") { item ->
                context.getString(R.string.order_item_line_format, item.quantity, item.product.name)
            }
            if (order.notes.isNotBlank()) {
                binding.tvOrderNotes.text = context.getString(R.string.order_notes_label, order.notes)
                binding.tvOrderNotes.visibility = View.VISIBLE
            } else {
                binding.tvOrderNotes.visibility = View.GONE
            }
            binding.tvOrderTime.text = dateFormat.format(Date(order.createdAtMillis))
            binding.tvOrderTotal.text = CurrencyFormatter.formatCents(order.totalInCents)
        }
    }

    private object OrderDiffCallback : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean = oldItem == newItem
    }
}
