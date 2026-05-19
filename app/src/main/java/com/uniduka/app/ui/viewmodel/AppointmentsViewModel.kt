package com.uniduka.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uniduka.app.data.api.models.Appointment
import com.uniduka.app.data.repository.AppointmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppointmentsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppointmentRepository()

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _cancelSuccess = MutableStateFlow(false)
    val cancelSuccess: StateFlow<Boolean> = _cancelSuccess.asStateFlow()

    // Filter: "today", "upcoming", "all"
    private val _filter = MutableStateFlow("upcoming")
    val filter: StateFlow<String> = _filter.asStateFlow()

    init {
        loadAppointments()
    }

    fun loadAppointments() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = repository.getAppointments()
            result.fold(
                onSuccess = { list -> _appointments.value = list },
                onFailure = { t -> _error.value = t.message ?: "Failed to load appointments" }
            )
            _isLoading.value = false
        }
    }

    fun setFilter(f: String) {
        _filter.value = f
    }

    fun cancelAppointment(id: String) {
        viewModelScope.launch {
            val result = repository.cancelAppointment(id)
            result.fold(
                onSuccess = {
                    _cancelSuccess.value = true
                    loadAppointments()
                },
                onFailure = { t -> _error.value = t.message ?: "Failed to cancel appointment" }
            )
        }
    }

    fun resetCancelState() {
        _cancelSuccess.value = false
    }
}
