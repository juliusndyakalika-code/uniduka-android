package com.uniduka.app.data.repository

import com.uniduka.app.data.api.ApiClient
import com.uniduka.app.data.api.models.Appointment

class AppointmentRepository {

    private val api = ApiClient.service

    suspend fun getAppointments(limit: Int = 50): Result<List<Appointment>> {
        return try {
            val response = api.getAppointments(limit = limit)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to load appointments"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelAppointment(id: String): Result<Appointment> {
        return try {
            val response = api.cancelAppointment(id)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Failed to cancel appointment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
