package com.uniduka.app.data.api

import com.uniduka.app.data.api.models.ApiResponse
import com.uniduka.app.data.api.models.AppUser
import com.uniduka.app.data.api.models.Appointment
import com.uniduka.app.data.api.models.AwardPointsRequest
import com.uniduka.app.data.api.models.CreateCustomerRequest
import com.uniduka.app.data.api.models.Customer
import com.uniduka.app.data.api.models.CustomerHistoryItem
import com.uniduka.app.data.api.models.DashboardStats
import com.uniduka.app.data.api.models.InventoryReport
import com.uniduka.app.data.api.models.LoginData
import com.uniduka.app.data.api.models.LoginRequest
import com.uniduka.app.data.api.models.LoyaltyProgram
import com.uniduka.app.data.api.models.LoyaltyStats
import com.uniduka.app.data.api.models.PosTransactionRequest
import com.uniduka.app.data.api.models.Product
import com.uniduka.app.data.api.models.RedeemPointsRequest
import com.uniduka.app.data.api.models.RefreshData
import com.uniduka.app.data.api.models.RefreshRequest
import com.uniduka.app.data.api.models.SalesReport
import com.uniduka.app.data.api.models.SalesReportFull
import com.uniduka.app.data.api.models.Shop
import com.uniduka.app.data.api.models.ShopUpdateRequest
import com.uniduka.app.data.api.models.StaffReport
import com.uniduka.app.data.api.models.Transaction
import com.uniduka.app.data.api.models.UserData
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginData>

    @GET("auth/me")
    suspend fun getMe(): ApiResponse<UserData>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): ApiResponse<RefreshData>

    // ── Shops ─────────────────────────────────────────────────────────────────

    @GET("shops")
    suspend fun getShops(): ApiResponse<List<Shop>>

    @GET("shops/{id}")
    suspend fun getShop(@Path("id") id: String): ApiResponse<Shop>

    @PUT("shops/{id}")
    suspend fun updateShop(
        @Path("id") id: String,
        @Body request: ShopUpdateRequest
    ): ApiResponse<Shop>

    // ── Inventory ─────────────────────────────────────────────────────────────

    @GET("inventory/products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("active") active: Boolean = true
    ): ApiResponse<List<Product>>

    // ── POS ───────────────────────────────────────────────────────────────────

    @POST("pos/transactions")
    suspend fun createTransaction(@Body request: PosTransactionRequest): ApiResponse<Transaction>

    // ── Reporting ─────────────────────────────────────────────────────────────

    @GET("reporting/dashboard")
    suspend fun getDashboardStats(): ApiResponse<DashboardStats>

    @GET("reporting/sales")
    suspend fun getSalesReport(
        @Query("period") period: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): ApiResponse<SalesReport>

    @GET("reporting/sales")
    suspend fun getSalesReportFull(
        @Query("period") period: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): ApiResponse<SalesReportFull>

    @GET("reporting/inventory")
    suspend fun getInventoryReport(
        @Query("period") period: String? = "month"
    ): ApiResponse<InventoryReport>

    @GET("reporting/staff")
    suspend fun getStaffReport(
        @Query("period") period: String? = "month"
    ): ApiResponse<StaffReport>

    // ── CRM ───────────────────────────────────────────────────────────────────

    @GET("crm")
    suspend fun getCustomers(
        @Query("search") search: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("page") page: Int = 1
    ): ApiResponse<List<Customer>>

    @GET("crm/{id}/history")
    suspend fun getCustomerHistory(@Path("id") id: String): ApiResponse<List<CustomerHistoryItem>>

    @POST("crm")
    suspend fun createCustomer(@Body request: CreateCustomerRequest): ApiResponse<Customer>

    // ── Appointments ──────────────────────────────────────────────────────────

    @GET("appointments")
    suspend fun getAppointments(
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<Appointment>>

    @POST("appointments/{id}/cancel")
    suspend fun cancelAppointment(@Path("id") id: String): ApiResponse<Appointment>

    // ── Loyalty ───────────────────────────────────────────────────────────────

    @GET("loyalty")
    suspend fun getLoyaltyProgram(): ApiResponse<LoyaltyProgram>

    @GET("loyalty/stats")
    suspend fun getLoyaltyStats(): ApiResponse<LoyaltyStats>

    @POST("loyalty/award")
    suspend fun awardPoints(@Body request: AwardPointsRequest): ApiResponse<Unit>

    @POST("loyalty/redeem")
    suspend fun redeemPoints(@Body request: RedeemPointsRequest): ApiResponse<Unit>

    // ── Users ─────────────────────────────────────────────────────────────────

    @GET("users")
    suspend fun getUsers(): ApiResponse<List<AppUser>>
}
