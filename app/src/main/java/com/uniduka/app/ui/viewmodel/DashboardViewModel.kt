package com.uniduka.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.DashboardStats
import com.uniduka.app.data.api.models.SessionData
import com.uniduka.app.data.api.models.Shop
import com.uniduka.app.data.local.SessionManager
import com.uniduka.app.data.repository.DashboardRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DashboardUiState {
    object Loading : DashboardUiState()
    data class Success(
        val stats: DashboardStats,
        val shop: Shop?,
        val session: SessionData
    ) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager.getInstance(application)
    private val dashboardRepository = DashboardRepository()
    private val api = ApiClient.service

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading

            val session = sessionManager.loadSession()
            if (session == null) {
                _uiState.value = DashboardUiState.Error("Session expired. Please log in again.")
                return@launch
            }

            val statsDeferred = async { dashboardRepository.getStats() }
            val shopDeferred = async {
                try {
                    val shopId = session.shopId
                    if (shopId != null) {
                        val response = api.getShop(shopId)
                        if (response.success) response.data else null
                    } else {
                        val response = api.getShops()
                        if (response.success) response.data?.firstOrNull() else null
                    }
                } catch (e: Exception) {
                    null
                }
            }

            val statsResult = statsDeferred.await()
            val shop = shopDeferred.await()

            statsResult.fold(
                onSuccess = { stats ->
                    _uiState.value = DashboardUiState.Success(
                        stats = stats,
                        shop = shop,
                        session = session
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = DashboardUiState.Error(
                        throwable.message ?: "Failed to load dashboard"
                    )
                }
            )
        }
    }

    fun refresh() {
        loadDashboard()
    }
}
