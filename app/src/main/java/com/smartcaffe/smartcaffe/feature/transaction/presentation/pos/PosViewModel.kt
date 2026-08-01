package com.smartcaffe.smartcaffe.feature.transaction.presentation.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcaffe.smartcaffe.core.network.ApiResult
import com.smartcaffe.smartcaffe.feature.category.domain.usecase.GetCategoriesUseCase
import com.smartcaffe.smartcaffe.feature.product.domain.model.Product
import com.smartcaffe.smartcaffe.feature.product.domain.usecase.GetProductsUseCase
import com.smartcaffe.smartcaffe.feature.transaction.domain.model.CartItem
import com.smartcaffe.smartcaffe.feature.transaction.domain.usecase.CreateTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PosViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
        loadProducts()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCategories = true) }
            val result = getCategoriesUseCase()
            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isLoadingCategories = false,
                        categories = result.data
                    )
                    else -> state.copy(isLoadingCategories = false)
                }
            }
        }
    }

    fun loadProducts(refresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                if (refresh) it.copy(isRefreshing = true, errorMessage = null)
                else it.copy(isLoadingProducts = true, errorMessage = null)
            }

            val result = getProductsUseCase(
                search = _uiState.value.searchQuery,
                categoryId = _uiState.value.selectedCategoryId
            )

            _uiState.update { state ->
                when (result) {
                    is ApiResult.Success -> state.copy(
                        isLoadingProducts = false,
                        isRefreshing = false,
                        products = result.data.products
                    )
                    is ApiResult.Error -> state.copy(
                        isLoadingProducts = false,
                        isRefreshing = false,
                        errorMessage = result.message
                    )
                    is ApiResult.Loading -> state
                }
            }
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadProducts()
    }

    fun selectCategory(categoryId: String?, categoryName: String) {
        _uiState.update {
            it.copy(
                selectedCategoryId = categoryId,
                selectedCategoryName = categoryName
            )
        }
        loadProducts()
    }

    fun toggleFavorite(productId: String) {
        _uiState.update { state ->
            val updatedFavs = state.favoriteProductIds.toMutableSet()
            if (updatedFavs.contains(productId)) {
                updatedFavs.remove(productId)
            } else {
                updatedFavs.add(productId)
            }
            state.copy(favoriteProductIds = updatedFavs)
        }
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        _uiState.update { state ->
            val currentCart = state.cart.toMutableMap()
            val existingItem = currentCart[product.id]

            val requestedQty = (existingItem?.quantity ?: 0) + quantity
            if (requestedQty > product.stock) {
                state.copy(errorMessage = "Stok ${product.name} tidak mencukupi")
            } else {
                if (existingItem != null) {
                    currentCart[product.id] = existingItem.copy(
                        quantity = existingItem.quantity + quantity
                    )
                } else {
                    currentCart[product.id] = CartItem(
                        productId = product.id,
                        productName = product.name,
                        quantity = quantity,
                        price = product.price
                    )
                }
                state.copy(
                    cart = currentCart,
                    errorMessage = null
                )
            }
        }
    }

    fun removeFromCart(productId: String) {
        _uiState.update { state ->
            val updatedCart = state.cart.toMutableMap()
            updatedCart.remove(productId)
            state.copy(cart = updatedCart)
        }
    }

    fun updateCartItemQuantity(productId: String, quantity: Int) {
        _uiState.update { state ->
            val currentCart = state.cart.toMutableMap()
            val item = currentCart[productId]

            if (item != null) {
                if (quantity <= 0) {
                    currentCart.remove(productId)
                } else {
                    currentCart[productId] = item.copy(quantity = quantity)
                }
            }

            state.copy(cart = currentCart)
        }
    }

    fun openOrderBottomSheet() {
        _uiState.update { it.copy(showOrderBottomSheet = true) }
    }

    fun closeOrderBottomSheet() {
        _uiState.update { it.copy(showOrderBottomSheet = false) }
    }

    fun openEditOrderDialog() {
        _uiState.update { it.copy(showEditOrderDialog = true) }
    }

    fun closeEditOrderDialog() {
        _uiState.update { it.copy(showEditOrderDialog = false) }
    }

    fun updateOrderDetails(
        customerName: String,
        customerType: String,
        tableName: String,
        orderType: String
    ) {
        _uiState.update {
            it.copy(
                customerName = customerName.ifBlank { "Pelanggan General" },
                customerType = customerType.ifBlank { "Reguler" },
                tableName = tableName.ifBlank { "Meja 01" },
                orderType = orderType,
                showEditOrderDialog = false
            )
        }
    }

    fun setPaymentMethod(method: String) {
        _uiState.update { state ->
            val roundedGrandTotal = kotlin.math.ceil(state.grandTotal).toLong()
            val newPaidText = if (method != "Cash") {
                roundedGrandTotal.toString()
            } else {
                state.paidAmountText
            }
            state.copy(paymentMethod = method, paidAmountText = newPaidText)
        }
    }

    fun onPaidAmountChanged(input: String) {
        val digitsOnly = input.filter { it.isDigit() }
        _uiState.update { it.copy(paidAmountText = digitsOnly) }
    }

    fun setQuickAmount(amount: Double?) {
        _uiState.update { state ->
            if (amount == null) {
                state.copy(paidAmountText = "")
            } else {
                val roundedAmount = kotlin.math.ceil(amount).toLong()
                state.copy(paidAmountText = roundedAmount.toString())
            }
        }
    }

    fun completePayment(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val currentState = _uiState.value
            val cartItems = currentState.cart.values.toList()

            if (cartItems.isEmpty()) {
                _uiState.update { it.copy(errorMessage = "Keranjang belanja kosong") }
                return@launch
            }

            if (!currentState.isPaymentSufficient) {
                _uiState.update { it.copy(errorMessage = "Jumlah pembayaran belum mencukupi") }
                return@launch
            }

            _uiState.update { it.copy(isProcessing = true, errorMessage = null) }

            val result = createTransactionUseCase(
                items = cartItems,
                paymentMethod = currentState.paymentMethod,
                notes = "Table: ${currentState.tableName}, Customer: ${currentState.customerName}"
            )

            val timestamp = System.currentTimeMillis()
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            val invoiceNo = "#INV-${SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())}-${(100..999).random()}"

            val summary = CompletedTransactionSummary(
                invoiceNumber = invoiceNo,
                date = dateFormat.format(Date(timestamp)),
                time = timeFormat.format(Date(timestamp)),
                cashierName = currentState.cashierName,
                customerName = currentState.customerName,
                tableName = currentState.tableName,
                orderType = currentState.orderType,
                itemCount = currentState.totalItems,
                paymentMethod = currentState.paymentMethod,
                subtotal = currentState.subtotal,
                discount = currentState.discount,
                tax = currentState.tax,
                serviceCharge = currentState.serviceCharge,
                grandTotal = currentState.grandTotal,
                paidAmount = currentState.numericPaidAmount,
                changeAmount = currentState.changeAmount,
                items = cartItems
            )

            // Deduct stock in memory optimistically
            val updatedProducts = currentState.products.map { product ->
                val itemInCart = currentState.cart[product.id]
                if (itemInCart != null) {
                    product.copy(stock = (product.stock - itemInCart.quantity).coerceAtLeast(0))
                } else {
                    product
                }
            }

            _uiState.update {
                it.copy(
                    isProcessing = false,
                    completedTransaction = summary,
                    products = updatedProducts
                )
            }

            onSuccess()
        }
    }

    fun startNewTransaction() {
        _uiState.update {
            it.copy(
                cart = emptyMap(),
                showOrderBottomSheet = false,
                paidAmountText = "",
                paymentMethod = "Cash",
                completedTransaction = null,
                discountAmount = 0.0,
                voucherCode = null
            )
        }
        loadProducts()
    }

    fun refreshProducts() {
        loadCategories()
        loadProducts(refresh = true)
    }
}