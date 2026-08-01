package com.smartcaffe.smartcaffe.feature.transaction.presentation.pos

import com.smartcaffe.smartcaffe.feature.category.domain.model.Category
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CartItem
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CreateTransactionResponse

data class CompletedTransactionSummary(
    val invoiceNumber: String = "#INV-20260801-001",
    val date: String = "",
    val time: String = "",
    val cashierName: String = "Alex Rivers",
    val customerName: String = "Alex Johnson",
    val tableName: String = "Table 04",
    val orderType: String = "Dine In",
    val itemCount: Int = 0,
    val paymentMethod: String = "Cash",
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val tax: Double = 0.0,
    val serviceCharge: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paidAmount: Double = 0.0,
    val changeAmount: Double = 0.0,
    val items: List<CartItem> = emptyList()
)

data class PosUiState(
    val isLoadingProducts: Boolean = false,
    val isLoadingCategories: Boolean = false,
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList(),
    val cart: Map<String, CartItem> = emptyMap(),  // productId -> CartItem
    val favoriteProductIds: Set<String> = emptySet(),
    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val transactionResult: CreateTransactionResponse? = null,
    val searchQuery: String = "",
    val selectedCategoryName: String = "Semua",
    val selectedCategoryId: String? = null,
    val showOrderBottomSheet: Boolean = false,
    val isRefreshing: Boolean = false,

    // Order Metadata
    val cashierName: String = "Kasir POS",
    val customerName: String = "Pelanggan General",
    val customerType: String = "Reguler",
    val tableName: String = "Meja 01",
    val guestCount: Int = 1,
    val orderType: String = "Dine In",
    val showEditOrderDialog: Boolean = false,

    // Billing Breakdown
    val discountAmount: Double = 0.0,
    val taxRate: Double = 0.10,          // 10%
    val serviceChargeRate: Double = 0.05, // 5%
    val voucherCode: String? = null,

    // Checkout State
    val paymentMethod: String = "Cash",
    val paidAmountText: String = "",
    val completedTransaction: CompletedTransactionSummary? = null
) {
    val subtotal: Double get() = cart.values.sumOf { it.subtotal }
    val discount: Double get() = discountAmount
    val tax: Double get() = (subtotal - discount) * taxRate
    val serviceCharge: Double get() = (subtotal - discount) * serviceChargeRate
    val grandTotal: Double get() = (subtotal - discount + tax + serviceCharge).coerceAtLeast(0.0)
    val totalAmount: Double get() = grandTotal
    val totalItems: Int get() = cart.values.sumOf { it.quantity }
    val cartItemCount: Int get() = cart.size

    val numericPaidAmount: Double get() = if (paymentMethod == "Cash") {
        paidAmountText.toDoubleOrNull() ?: 0.0
    } else {
        kotlin.math.ceil(grandTotal)
    }

    val changeAmount: Double get() = (numericPaidAmount - grandTotal).coerceAtLeast(0.0)

    val isPaymentSufficient: Boolean get() = paymentMethod != "Cash" || numericPaidAmount >= (kotlin.math.ceil(grandTotal) - 0.5)
}