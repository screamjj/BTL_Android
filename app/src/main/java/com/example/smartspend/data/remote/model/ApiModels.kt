package com.example.smartspend.data.remote.model

import com.example.smartspend.data.local.entity.*
import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("email") val email: String = "",
    @SerializedName("password") val password: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("phoneNumber") val phoneNumber: String = "",
    @SerializedName("authProvider") val authProvider: String = "EMAIL"
) {
    fun toEntity(): UserEntity = UserEntity(
        id = id,
        email = email,
        password = password,
        name = name,
        phoneNumber = phoneNumber,
        authProvider = authProvider
    )
}

fun UserEntity.toDto(): UserDto = UserDto(
    id = id,
    email = email,
    password = password,
    name = name,
    phoneNumber = phoneNumber,
    authProvider = authProvider
)

data class PhoneLoginRequest(
    @SerializedName("phoneNumber") val phoneNumber: String
)

data class GoogleLoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("displayName") val displayName: String = ""
)

data class CategoryDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("name") val name: String,
    @SerializedName("icon") val icon: String,
    @SerializedName("type") val type: String,
    @SerializedName("color") val color: String
) {
    fun toEntity(): CategoryEntity = CategoryEntity(
        id = id,
        name = name,
        icon = icon,
        type = type,
        color = color
    )
}

fun CategoryEntity.toDto(): CategoryDto = CategoryDto(
    id = id,
    name = name,
    icon = icon,
    type = type,
    color = color
)

data class TransactionDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("title") val title: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("type") val type: String,
    @SerializedName("categoryId") val categoryId: Long,
    @SerializedName("date") val date: String,
    @SerializedName("note") val note: String = "",
    @SerializedName("isAiDraft") val isAiDraft: Boolean = false
) {
    fun toEntity(): TransactionEntity = TransactionEntity(
        id = id,
        title = title,
        amount = amount,
        type = type,
        categoryId = categoryId,
        date = date,
        note = note,
        isAiDraft = isAiDraft
    )
}

fun TransactionEntity.toDto(): TransactionDto = TransactionDto(
    id = id,
    title = title,
    amount = amount,
    type = type,
    categoryId = categoryId,
    date = date,
    note = note,
    isAiDraft = isAiDraft
)

data class BudgetDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("categoryId") val categoryId: Long,
    @SerializedName("monthlyLimit") val monthlyLimit: Double,
    @SerializedName("month") val month: String
) {
    fun toEntity(): BudgetEntity = BudgetEntity(
        id = id,
        categoryId = categoryId,
        monthlyLimit = monthlyLimit,
        month = month
    )
}

fun BudgetEntity.toDto(): BudgetDto = BudgetDto(
    id = id,
    categoryId = categoryId,
    monthlyLimit = monthlyLimit,
    month = month
)

data class SavingsGoalDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("title") val title: String,
    @SerializedName("targetAmount") val targetAmount: Double,
    @SerializedName("currentAmount") val currentAmount: Double = 0.0,
    @SerializedName("targetDate") val targetDate: String,
    @SerializedName("icon") val icon: String = "savings"
) {
    fun toEntity(): SavingsGoalEntity = SavingsGoalEntity(
        id = id,
        title = title,
        targetAmount = targetAmount,
        currentAmount = currentAmount,
        targetDate = targetDate,
        icon = icon
    )
}

fun SavingsGoalEntity.toDto(): SavingsGoalDto = SavingsGoalDto(
    id = id,
    title = title,
    targetAmount = targetAmount,
    currentAmount = currentAmount,
    targetDate = targetDate,
    icon = icon
)

data class AiRuleDto(
    @SerializedName("id") val id: Long = 0,
    @SerializedName("keyword") val keyword: String,
    @SerializedName("categoryId") val categoryId: Long
) {
    fun toEntity(): AiRuleEntity = AiRuleEntity(
        id = id,
        keyword = keyword,
        categoryId = categoryId
    )
}

fun AiRuleEntity.toDto(): AiRuleDto = AiRuleDto(
    id = id,
    keyword = keyword,
    categoryId = categoryId
)

data class SyncDataResponse(
    @SerializedName("users") val users: List<UserDto> = emptyList(),
    @SerializedName("categories") val categories: List<CategoryDto> = emptyList(),
    @SerializedName("transactions") val transactions: List<TransactionDto> = emptyList(),
    @SerializedName("budgets") val budgets: List<BudgetDto> = emptyList(),
    @SerializedName("savings_goals") val savingsGoals: List<SavingsGoalDto> = emptyList(),
    @SerializedName("ai_rules") val aiRules: List<AiRuleDto> = emptyList()
)
