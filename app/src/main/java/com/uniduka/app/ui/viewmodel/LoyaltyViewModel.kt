package com.uniduka.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uniduka.app.data.api.models.Customer
import com.uniduka.app.data.api.models.LoyaltyProgram
import com.uniduka.app.data.api.models.LoyaltyStats
import com.uniduka.app.data.repository.CrmRepository
import com.uniduka.app.data.repository.LoyaltyRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class LoyaltyUiState {
    object Loading : LoyaltyUiState()
    data class Success(
        val program: LoyaltyProgram,
        val stats: LoyaltyStats
    ) : LoyaltyUiState()
    data class Error(val message: String) : LoyaltyUiState()
}

class LoyaltyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LoyaltyRepository()
    private val crmRepository = CrmRepository()

    private val _uiState = MutableStateFlow<LoyaltyUiState>(LoyaltyUiState.Loading)
    val uiState: StateFlow<LoyaltyUiState> = _uiState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _actionLoading = MutableStateFlow(false)
    val actionLoading: StateFlow<Boolean> = _actionLoading.asStateFlow()

    // Customer search for award/redeem
    private val _customerSearchResults = MutableStateFlow<List<Customer>>(emptyList())
    val customerSearchResults: StateFlow<List<Customer>> = _customerSearchResults.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = LoyaltyUiState.Loading
            val programDeferred = async { repository.getProgram() }
            val statsDeferred = async { repository.getStats() }

            val programResult = programDeferred.await()
            val statsResult = statsDeferred.await()

            if (programResult.isSuccess && statsResult.isSuccess) {
                _uiState.value = LoyaltyUiState.Success(
                    program = programResult.getOrThrow(),
                    stats = statsResult.getOrThrow()
                )
            } else {
                val msg = programResult.exceptionOrNull()?.message
                    ?: statsResult.exceptionOrNull()?.message
                    ?: "Failed to load loyalty data"
                _uiState.value = LoyaltyUiState.Error(msg)
            }
        }
    }

    fun searchCustomers(query: String) {
        viewModelScope.launch {
            if (query.length < 2) {
                _customerSearchResults.value = emptyList()
                return@launch
            }
            val result = crmRepository.getCustomers(search = query, limit = 10)
            result.fold(
                onSuccess = { list -> _customerSearchResults.value = list },
                onFailure = { _customerSearchResults.value = emptyList() }
            )
        }
    }

    fun awardPoints(customerId: String, points: Int, note: String?) {
        viewModelScope.launch {
            _actionLoading.value = true
            val result = repository.awardPoints(customerId, points, note)
            result.fold(
                onSuccess = {
                    _actionMessage.value = "Points awarded successfully"
                    load()
                },
                onFailure = { t -> _actionMessage.value = t.message ?: "Failed to award points" }
            )
            _actionLoading.value = false
        }
    }

    fun redeemPoints(customerId: String, points: Int) {
        viewModelScope.launch {
            _actionLoading.value = true
            val result = repository.redeemPoints(customerId, points)
            result.fold(
                onSuccess = {
                    _actionMessage.value = "Points redeemed successfully"
                    load()
                },
                onFailure = { t -> _actionMessage.value = t.message ?: "Failed to redeem points" }
            )
            _actionLoading.value = false
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }
}
