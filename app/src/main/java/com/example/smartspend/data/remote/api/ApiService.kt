package com.example.smartspend.data.remote.api

import com.example.smartspend.data.remote.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Users
    @GET("api/users/by-email")
    suspend fun getUserByEmail(@Query("email") email: String): Response<UserDto>

    @GET("api/users/by-phone")
    suspend fun getUserByPhone(@Query("phoneNumber") phoneNumber: String): Response<UserDto>

    @POST("api/users/register")
    suspend fun registerUser(@Body user: UserDto): Response<UserDto>

    @POST("api/users/login-phone")
    suspend fun loginOrRegisterWithPhone(@Body request: PhoneLoginRequest): Response<UserDto>

    @POST("api/users/login-google")
    suspend fun loginOrRegisterWithGoogle(@Body request: GoogleLoginRequest): Response<UserDto>

    // Categories
    @GET("api/categories")
    suspend fun getCategories(@Query("userId") userId: Long = 1): Response<List<CategoryDto>>

    @POST("api/categories")
    suspend fun insertCategory(@Body category: CategoryDto): Response<CategoryDto>

    // Transactions
    @GET("api/transactions")
    suspend fun getTransactions(@Query("userId") userId: Long = 1): Response<List<TransactionDto>>

    @GET("api/transactions/ai-drafts")
    suspend fun getAiDraftTransactions(@Query("userId") userId: Long = 1): Response<List<TransactionDto>>

    @POST("api/transactions")
    suspend fun insertTransaction(
        @Body transaction: TransactionDto,
        @Query("userId") userId: Long = 1
    ): Response<TransactionDto>

    @PUT("api/transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Long,
        @Body transaction: TransactionDto,
        @Query("userId") userId: Long = 1
    ): Response<TransactionDto>

    @DELETE("api/transactions/{id}")
    suspend fun deleteTransaction(
        @Path("id") id: Long,
        @Query("userId") userId: Long = 1
    ): Response<Unit>

    // Budgets
    @GET("api/budgets")
    suspend fun getBudgetsByMonth(
        @Query("month") month: String,
        @Query("userId") userId: Long = 1
    ): Response<List<BudgetDto>>

    @POST("api/budgets")
    suspend fun insertBudget(
        @Body budget: BudgetDto,
        @Query("userId") userId: Long = 1
    ): Response<BudgetDto>

    // Savings Goals
    @GET("api/savings-goals")
    suspend fun getSavingsGoals(@Query("userId") userId: Long = 1): Response<List<SavingsGoalDto>>

    @POST("api/savings-goals")
    suspend fun insertSavingsGoal(
        @Body goal: SavingsGoalDto,
        @Query("userId") userId: Long = 1
    ): Response<SavingsGoalDto>

    @PUT("api/savings-goals/{id}")
    suspend fun updateSavingsGoal(
        @Path("id") id: Long,
        @Body goal: SavingsGoalDto,
        @Query("userId") userId: Long = 1
    ): Response<SavingsGoalDto>

    @DELETE("api/savings-goals/{id}")
    suspend fun deleteSavingsGoal(
        @Path("id") id: Long,
        @Query("userId") userId: Long = 1
    ): Response<Unit>

    // AI Rules
    @GET("api/ai-rules")
    suspend fun getAiRules(@Query("userId") userId: Long = 1): Response<List<AiRuleDto>>

    @POST("api/ai-rules")
    suspend fun insertAiRule(
        @Body rule: AiRuleDto,
        @Query("userId") userId: Long = 1
    ): Response<AiRuleDto>

    @DELETE("api/ai-rules/{id}")
    suspend fun deleteAiRule(
        @Path("id") id: Long,
        @Query("userId") userId: Long = 1
    ): Response<Unit>

    // Sync all
    @GET("api/sync")
    suspend fun getSyncData(@Query("userId") userId: Long = 1): Response<SyncDataResponse>

    // Clear all
    @POST("api/clear-all")
    suspend fun clearAllData(@Query("userId") userId: Long = 1): Response<Unit>
}
