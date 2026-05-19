package com.uniduka.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uniduka.app.data.api.models.InventoryReport
import com.uniduka.app.data.api.models.SalesReportFull
import com.uniduka.app.data.api.models.StaffReport
import com.uniduka.app.data.repository.ReportsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SalesReportState {
    object Loading : SalesReportState()
    data class Success(val report: SalesReportFull) : SalesReportState()
    data class Error(val message: String) : SalesReportState()
}

sealed class InventoryReportState {
    object Loading : InventoryReportState()
    data class Success(val report: InventoryReport) : InventoryReportState()
    data class Error(val message: String) : InventoryReportState()
}

sealed class StaffReportState {
    object Loading : StaffReportState()
    data class Success(val report: StaffReport) : StaffReportState()
    data class Error(val message: String) : StaffReportState()
}

class ReportsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ReportsRepository()

    private val _salesState = MutableStateFlow<SalesReportState>(SalesReportState.Loading)
    val salesState: StateFlow<SalesReportState> = _salesState.asStateFlow()

    private val _inventoryState = MutableStateFlow<InventoryReportState>(InventoryReportState.Loading)
    val inventoryState: StateFlow<InventoryReportState> = _inventoryState.asStateFlow()

    private val _staffState = MutableStateFlow<StaffReportState>(StaffReportState.Loading)
    val staffState: StateFlow<StaffReportState> = _staffState.asStateFlow()

    private val _salesPeriod = MutableStateFlow("today")
    val salesPeriod: StateFlow<String> = _salesPeriod.asStateFlow()

    private val _inventoryPeriod = MutableStateFlow("month")
    val inventoryPeriod: StateFlow<String> = _inventoryPeriod.asStateFlow()

    private val _staffPeriod = MutableStateFlow("month")
    val staffPeriod: StateFlow<String> = _staffPeriod.asStateFlow()

    init {
        loadSalesReport("today")
        loadInventoryReport("month")
        loadStaffReport("month")
    }

    fun loadSalesReport(period: String) {
        _salesPeriod.value = period
        viewModelScope.launch {
            _salesState.value = SalesReportState.Loading
            val result = repository.getSalesReport(period)
            result.fold(
                onSuccess = { _salesState.value = SalesReportState.Success(it) },
                onFailure = { _salesState.value = SalesReportState.Error(it.message ?: "Failed to load sales report") }
            )
        }
    }

    fun loadInventoryReport(period: String) {
        _inventoryPeriod.value = period
        viewModelScope.launch {
            _inventoryState.value = InventoryReportState.Loading
            val result = repository.getInventoryReport(period)
            result.fold(
                onSuccess = { _inventoryState.value = InventoryReportState.Success(it) },
                onFailure = { _inventoryState.value = InventoryReportState.Error(it.message ?: "Failed to load inventory report") }
            )
        }
    }

    fun loadStaffReport(period: String) {
        _staffPeriod.value = period
        viewModelScope.launch {
            _staffState.value = StaffReportState.Loading
            val result = repository.getStaffReport(period)
            result.fold(
                onSuccess = { _staffState.value = StaffReportState.Success(it) },
                onFailure = { _staffState.value = StaffReportState.Error(it.message ?: "Failed to load staff report") }
            )
        }
    }
}
