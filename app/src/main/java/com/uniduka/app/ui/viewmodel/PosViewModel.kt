package com.uniduka.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uniduka.app.data.api.models.CartItem
import com.uniduka.app.data.api.models.PosItem
import com.uniduka.app.data.api.models.PosPayment
import com.uniduka.app.data.api.models.PosTransactionRequest
import com.uniduka.app.data.api.models.Product
import com.uniduka.app.data.repository.InventoryRepository
import com.uniduka.app.data.repository.PosRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

sealed class CheckoutState {
    object Idle : CheckoutState()
    object Loading : CheckoutState()
    data class Success(val receiptNo: String, val total: Double, val change: Double) : CheckoutState()
    data class Error(val message: String) : CheckoutState()
}

@OptIn(FlowPreview::class)
class PosViewModel(application: Application) : AndroidViewModel(application) {

    private val inventoryRepository = InventoryRepository()
    private val posRepository = PosRepository()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState.asStateFlow()

    private val _isLoadingProducts = MutableStateFlow(false)
    val isLoadingProducts: StateFlow<Boolean> = _isLoadingProducts.asStateFlow()

    val subtotal: Double
        get() = _cart.value.sumOf { item ->
            val discounted = item.product.sellingPrice * (1.0 - item.discountPct / 100.0)
            discounted * item.qty
        }

    val total: Double
        get() = subtotal

    val cartCount: Int
        get() = _cart.value.sumOf { it.qty }

    init {
        loadProducts()
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    loadProducts(query)
                }
        }
    }

    private fun loadProducts(query: String = "") {
        viewModelScope.launch {
            _isLoadingProducts.value = true
            val result = inventoryRepository.getProducts(
                search = query.ifBlank { null },
                limit = 100,
                activeOnly = true
            )
            result.onSuccess { list ->
                _products.value = list
            }
            _isLoadingProducts.value = false
        }
    }

    fun search(q: String) {
        _searchQuery.value = q
    }

    fun addToCart(product: Product) {
        if (product.stock <= 0) return
        val current = _cart.value.toMutableList()
        val existing = current.indexOfFirst { it.product.id == product.id }
        if (existing >= 0) {
            val item = current[existing]
            if (item.qty < product.stock.toInt()) {
                current[existing] = item.copy(qty = item.qty + 1)
            }
        } else {
            current.add(CartItem(product = product, qty = 1))
        }
        _cart.value = current
    }

    fun removeFromCart(productId: String) {
        _cart.value = _cart.value.filter { it.product.id != productId }
    }

    fun updateQty(productId: String, delta: Int) {
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId }
        if (index < 0) return
        val item = current[index]
        val newQty = item.qty + delta
        if (newQty <= 0) {
            current.removeAt(index)
        } else if (newQty <= item.product.stock.toInt()) {
            current[index] = item.copy(qty = newQty)
        }
        _cart.value = current
    }

    fun checkout(
        paymentMethod: String,
        cashReceived: Double? = null,
        customerTin: String? = null
    ) {
        val cartItems = _cart.value
        if (cartItems.isEmpty()) {
            _checkoutState.value = CheckoutState.Error("Cart is empty")
            return
        }

        val currentTotal = total
        val payment = cashReceived ?: currentTotal
        val change = if (paymentMethod == "CASH") maxOf(0.0, payment - currentTotal) else 0.0

        viewModelScope.launch {
            _checkoutState.value = CheckoutState.Loading

            val posItems = cartItems.map { item ->
                PosItem(
                    productId = item.product.id,
                    quantity = item.qty.toDouble(),
                    unitPrice = item.product.sellingPrice,
                    discountPct = item.discountPct,
                    unitLabel = item.product.unit
                )
            }

            val payments = listOf(
                PosPayment(
                    method = paymentMethod,
                    amount = currentTotal
                )
            )

            val request = PosTransactionRequest(
                items = posItems,
                payments = payments,
                discountAmount = 0.0,
                cashReceived = if (paymentMethod == "CASH") cashReceived else null,
                customerTin = customerTin?.ifBlank { null }
            )

            val result = posRepository.createTransaction(request)
            result.fold(
                onSuccess = { transaction ->
                    _cart.value = emptyList()
                    _checkoutState.value = CheckoutState.Success(
                        receiptNo = transaction.receiptNo,
                        total = transaction.total,
                        change = change
                    )
                    loadProducts(_searchQuery.value)
                },
                onFailure = { throwable ->
                    _checkoutState.value = CheckoutState.Error(
                        throwable.message ?: "Checkout failed"
                    )
                }
            )
        }
    }

    fun resetCheckoutState() {
        _checkoutState.value = CheckoutState.Idle
    }
}
