package com.temperoarretado.ordermealsrestaurantversion1.ui.cart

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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.temperoarretado.ordermealsrestaurantversion1.R
import com.temperoarretado.ordermealsrestaurantversion1.databinding.BottomSheetCartBinding
import com.temperoarretado.ordermealsrestaurantversion1.model.Order
import com.temperoarretado.ordermealsrestaurantversion1.model.TableSession
import com.temperoarretado.ordermealsrestaurantversion1.ui.menu.MenuViewModel
import com.temperoarretado.ordermealsrestaurantversion1.util.CurrencyFormatter
import kotlinx.coroutines.launch

class CartBottomSheetDialogFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MenuViewModel by activityViewModels()
    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupButtons()
        observeUiState()
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            onIncreaseClick = viewModel::increaseQuantity,
            onDecreaseClick = viewModel::decreaseQuantity
        )
        binding.rvCartItems.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = cartAdapter
        }
    }

    private fun setupButtons() {
        binding.btnClearCart.setOnClickListener {
            viewModel.clearCart()
            dismiss()
        }

        binding.btnConfirmOrder.setOnClickListener {
            val clientName = arguments?.getString(ARG_CLIENT_NAME)
                .takeUnless { it.isNullOrBlank() }
                ?: getString(R.string.default_client_name)
            val tableCode = arguments?.getString(ARG_TABLE_CODE)
                .takeUnless { it.isNullOrBlank() }
                ?: getString(R.string.default_table_code)

            val session = TableSession(clientName = clientName, tableCode = tableCode)
            val notes = binding.editOrderNotes.text?.toString().orEmpty()
            val order = viewModel.confirmOrder(session = session, notes = notes) ?: return@setOnClickListener

            showOrderConfirmedDialog(order)
            dismiss()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (!state.hasItemsInCart) {
                        dismissAllowingStateLoss()
                        return@collect
                    }
                    cartAdapter.submitList(state.cartItems)
                    binding.tvCartSummaryTotal.text =
                        CurrencyFormatter.formatCents(state.totalInCents)
                }
            }
        }
    }

    private fun showOrderConfirmedDialog(order: Order) {
        val baseMessage = getString(
            R.string.order_confirmed_message,
            order.id,
            order.session.clientName,
            order.session.tableCode,
            order.totalItemCount,
            CurrencyFormatter.formatCents(order.totalInCents)
        )
        val fullMessage = if (order.notes.isNotBlank()) {
            baseMessage + getString(R.string.order_confirmed_notes_suffix, order.notes)
        } else {
            baseMessage
        }

        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(R.string.order_confirmed_title)
            .setMessage(fullMessage)
            .setPositiveButton(R.string.btn_new_order, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "CartBottomSheetDialogFragment"
        private const val ARG_CLIENT_NAME = "arg_client_name"
        private const val ARG_TABLE_CODE = "arg_table_code"

        fun newInstance(session: TableSession?): CartBottomSheetDialogFragment {
            return CartBottomSheetDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CLIENT_NAME, session?.clientName)
                    putString(ARG_TABLE_CODE, session?.tableCode)
                }
            }
        }
    }
}
