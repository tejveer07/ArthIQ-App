package com.arthiq.app.data.api

import com.arthiq.app.data.model.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ArthiqApi {

    // ============ Authentication APIs ============

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ResponseBody>

    @POST("api/auth/verify-otp")
    suspend fun verifyOtp(@Body request: OtpVerifyRequest): Response<AuthResponse>  // Changed from Response<String>


    @POST("api/auth/resend-otp")
    suspend fun resendOtp(@Body request: OtpRequest): Response<String>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    // ============ Expense APIs ============

    @GET("api/expenses/user/{userId}")
    suspend fun getExpenses(@Path("userId") userId: Long): Response<List<Expense>>

    @GET("api/expenses/user/{userId}/date-range")
    suspend fun getExpensesByDateRange(
        @Path("userId") userId: Long,
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String
    ): Response<List<Expense>>

    @POST("api/expenses")
    suspend fun addExpense(@Body expense: Expense): Response<Expense>

    @PUT("api/expenses/{id}")
    suspend fun updateExpense(
        @Path("id") id: Long,
        @Body expense: Expense
    ): Response<Expense>

    @DELETE("api/expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: Long): Response<Void>

    // ============ Budget APIs ============

    @GET("api/budgets/user/{userId}")
    suspend fun getBudgets(@Path("userId") userId: Long): Response<List<Budget>>

    @POST("api/budgets")
    suspend fun addBudget(@Body budget: Budget): Response<Budget>

    @DELETE("api/budgets/{id}")
    suspend fun deleteBudget(@Path("id") id: Long): Response<Void>

    // ============ Template APIs ============

    @GET("api/templates/user/{userId}")
    suspend fun getTemplates(@Path("userId") userId: Long): Response<List<Template>>

    @POST("api/templates")
    suspend fun addTemplate(@Body template: Template): Response<Template>

    @DELETE("api/templates/{id}")
    suspend fun deleteTemplate(@Path("id") id: Long): Response<Void>

    // ============ Reports & Analytics APIs ============

    @GET("api/reports/monthly-summary/{userId}")
    suspend fun getMonthlySummary(
        @Path("userId") userId: Long,
        @Query("month") month: Int,
        @Query("year") year: Int
    ): Response<MonthlySummary>

    @GET("api/reports/weekly-summary/{userId}")
    suspend fun getWeeklySummary(
        @Path("userId") userId: Long,
        @Query("week") week: Int,
        @Query("year") year: Int
    ): Response<MonthlySummary>

    @GET("api/reports/spending-trends/{userId}")
    suspend fun getSpendingTrends(
        @Path("userId") userId: Long,
        @Query("months") months: Int
    ): Response<List<SpendingTrend>>

    @GET("api/reports/top-categories/{userId}")
    suspend fun getTopCategories(
        @Path("userId") userId: Long,
        @Query("limit") limit: Int
    ): Response<List<CategorySummary>>

    @GET("api/reports/top-merchants/{userId}")
    suspend fun getTopMerchants(
        @Path("userId") userId: Long,
        @Query("limit") limit: Int
    ): Response<List<CategorySummary>>


    // AI Chatbot
    @POST("api/ai/chat")
    suspend fun chat(@Body request: ChatRequest): Response<ChatResponse>

    @GET("api/ai/suggestions")
    suspend fun getSuggestions(): Response<List<String>>
}
