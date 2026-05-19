package com.uniduka.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uniduka.app.data.api.models.Customer
import com.uniduka.app.data.api.models.CustomerHistoryItem
import com.uniduka.app.data.repository.CrmRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class CustomersViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CrmRepository()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Detail state
    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    private val _customerHistory = MutableStateFlow<List<CustomerHistoryItem>>(emptyList())
    val customerHistory: StateFlow<List<CustomerHistoryItem>> = _customerHistory.asStateFlow()

    private val _historyLoading = MutableStateFlow(false)
    val historyLoading: StateFlow<Boolean> = _historyLoading.asStateFlow()

    // Create customer state
    private val _createSuccess = MutableStateFlow(false)
    val createSuccess: StateFlow<Boolean> = _createSuccess.asStateFlow()

    private val _createError = MutableStateFlow<String?>(null)
    val createError: StateFlow<String?> = _createError.asStateFlow()

    init {
        loadCustomers()
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    loadCustomers(query)
                }
        }
    }

    fun loadCustomers(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = repository.getCustomers(search = query.ifBlank { null })
            result.fold(
                onSuccess = { list -> _customers.value = list },
                onFailure = { t -> _error.value = t.message ?: "Failed to load customers" }
            )
            _isLoading.value = false
        }
    }

    fun search(q: String) {
        _searchQuery.value = q
    }

    fun refresh() {
        loadCustomers(_searchQuery.value)
    }

    fun selectCustomer(customer: Customer) {
        _selectedCustomer.value = customer
        loadHistory(customer.id)
    }

    fun clearSelection() {
        _selectedCustomer.value = null
        _customerHistory.value = emptyList()
    }

    private fun loadHistory(customerId: String) {
        viewModelScope.launch {
            _historyLoading.value = true
            val result = repository.getCustomerHistory(customerId)
            result.fold(
                onSuccess = { list -> _customerHistory.value = list },
                onFailure = { _customerHistory.value = emptyList() }
            )
            _historyLoading.value = false
        }
    }

    fun createCustomer(name: String, phone: String, email: String?) {
        viewModelScope.launch {
            _createError.value = null
            val result = repository.createCustomer(name, phone, email)
            result.fold(
                onSuccess = {
                    _createSuccess.value = true
                    refresh()
                },
                onFailure = { t -> _createError.value = t.message ?: "Failed to create customer" }
            )
        }
    }

    fun resetCreateState() {
        _createSuccess.value = false
        _createError.value = null
    }
}
