package com.temperoarretado.ordermealsrestaurantversion1.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.temperoarretado.ordermealsrestaurantversion1.databinding.BottomSheetOrderHistoryBinding
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.MenuViewModel
import kotlinx.coroutines.launch

class OrderHistoryBottomSheetDialogFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetOrderHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MenuViewModel by activityViewModels()
    private val adapter = OrderHistoryAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetOrderHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvOrderHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@OrderHistoryBottomSheetDialogFragment.adapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val isEmpty = state.tableOrders.isEmpty()
                    binding.tvOrderHistoryEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    binding.rvOrderHistory.visibility = if (isEmpty) View.GONE else View.VISIBLE
                    adapter.submitList(state.tableOrders)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "OrderHistoryBottomSheetDialogFragment"
    }
}
