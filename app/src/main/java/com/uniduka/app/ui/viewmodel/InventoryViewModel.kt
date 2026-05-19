package com.uniduka.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uniduka.app.data.api.models.Product
import com.uniduka.app.data.repository.InventoryRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = InventoryRepository()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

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
            _isLoading.value = true
            _error.value = null
            val result = repository.getProducts(
                search = query.ifBlank { null },
                limit = 200,
                activeOnly = false
            )
            result.fold(
                onSuccess = { list ->
                    _products.value = list
                },
                onFailure = { throwable ->
                    _error.value = throwable.message ?: "Failed to load products"
                }
            )
            _isLoading.value = false
        }
    }

    fun search(q: String) {
        _searchQuery.value = q
    }

    fun refresh() {
        loadProducts(_searchQuery.value)
    }
}
