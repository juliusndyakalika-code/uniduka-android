package com.uniduka.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.Shop
import com.uniduka.app.data.api.models.ShopUpdateRequest
import com.uniduka.app.data.local.SessionManager
import com.uniduka.app.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SettingsUiState {
    object Loading : SettingsUiState()
    data class Success(val shop: Shop) : SettingsUiState()
    data class Error(val message: String) : SettingsUiState()
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager.getInstance(application)
    private val api = ApiClient.service
    private val adminRepository = AdminRepository()

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _saveMessage = MutableStateFlow<String?>(null)
    val saveMessage: StateFlow<String?> = _saveMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    init {
        loadShop()
    }

    fun loadShop() {
        viewModelScope.launch {
            _uiState.value = SettingsUiState.Loading
            try {
                val session = sessionManager.loadSession()
                val shopId = session?.shopId
                val shop = if (shopId != null) {
                    val resp = api.getShop(shopId)
                    if (resp.success) resp.data else null
                } else {
                    val resp = api.getShops()
                    if (resp.success) resp.data?.firstOrNull() else null
                }
                if (shop != null) {
                    _uiState.value = SettingsUiState.Success(shop)
                } else {
                    _uiState.value = SettingsUiState.Error("Could not load shop settings")
                }
            } catch (e: Exception) {
                _uiState.value = SettingsUiState.Error(e.message ?: "Failed to load settings")
            }
        }
    }

    fun saveIdentity(tradingName: String, phone: String, address: String, city: String) {
        val current = (_uiState.value as? SettingsUiState.Success)?.shop ?: return
        viewModelScope.launch {
            _isSaving.value = true
            val result = adminRepository.updateShop(
                id = current.id,
                request = ShopUpdateRequest(
                    tradingName = tradingName.ifBlank { null },
                    phone = phone.ifBlank { null },
                    address = address.ifBlank { null },
                    city = city.ifBlank { null },
                    tin = current.tin,
                    vrn = current.vrn
                )
            )
            result.fold(
                onSuccess = { shop ->
                    _uiState.value = SettingsUiState.Success(shop)
                    _saveMessage.value = "Shop details saved"
                },
                onFailure = { t -> _saveMessage.value = t.message ?: "Failed to save" }
            )
            _isSaving.value = false
        }
    }

    fun saveCompliance(tin: String, vrn: String) {
        val current = (_uiState.value as? SettingsUiState.Success)?.shop ?: return
        viewModelScope.launch {
            _isSaving.value = true
            val result = adminRepository.updateShop(
                id = current.id,
                request = ShopUpdateRequest(
                    tradingName = current.tradingName,
                    phone = current.phone,
                    address = current.addressLine1,
                    city = current.city,
                    tin = tin.ifBlank { null },
                    vrn = vrn.ifBlank { null }
                )
            )
            result.fold(
                onSuccess = { shop ->
                    _uiState.value = SettingsUiState.Success(shop)
                    _saveMessage.value = "TRA details saved"
                },
                onFailure = { t -> _saveMessage.value = t.message ?: "Failed to save" }
            )
            _isSaving.value = false
        }
    }

    fun clearMessage() {
        _saveMessage.value = null
    }
}
