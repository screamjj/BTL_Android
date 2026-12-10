package com.example.smartspend.data.repository

import com.example.smartspend.data.local.InMemoryDatabase
import com.example.smartspend.data.local.dao.*
import com.example.smartspend.data.local.entity.*
import com.example.smartspend.data.remote.api.ApiService
import com.example.smartspend.data.remote.api.RetrofitClient
import com.example.smartspend.data.remote.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

open class SmartSpendRepository(
    private val userDao: UserDao,
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val savingsGoalDao: SavingsGoalDao,
    private val aiRuleDao: AiRuleDao,
    private val apiService: ApiService = RetrofitClient.apiService
) {
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    init {
        // Đồng bộ dữ liệu ban đầu từ API MongoDB backend khi khởi tạo Repository
        syncAllDataFromNetwork()
    }

    /**
     * Đồng bộ toàn bộ dữ liệu từ MongoDB Backend API về Local DAO cache.
     * Xử lý ngoại lệ mạng cơ bản (mất mạng, server down...) bằng runCatching.
     */
    fun syncAllDataFromNetwork(userId: Long = 1) {
        repositoryScope.launch {
            runCatching {
                val response = apiService.getSyncData(userId)
                if (response.isSuccessful && response.body() != null) {
                    val syncData = response.body()!!
                    if (syncData.users.isNotEmpty()) {
                        syncData.users.forEach { userDao.insertUser(it.toEntity()) }
                    }
                    if (syncData.categories.isNotEmpty()) {
                        categoryDao.insertCategories(syncData.categories.map { it.toEntity() })
                    }
                    if (syncData.transactions.isNotEmpty()) {
                        transactionDao.insertTransactions(syncData.transactions.map { it.toEntity() })
                    }
                    if (syncData.budgets.isNotEmpty()) {
                        budgetDao.insertBudgets(syncData.budgets.map { it.toEntity() })
                    }
                    if (syncData.savingsGoals.isNotEmpty()) {
                        savingsGoalDao.insertSavingsGoals(syncData.savingsGoals.map { it.toEntity() })
                    }
                    if (syncData.aiRules.isNotEmpty()) {
                        aiRuleDao.insertAiRules(syncData.aiRules.map { it.toEntity() })
                    }
                }
            }.onFailure { exception ->
                System.err.println("SmartSpendRepository - Network Sync Exception: ${exception.localizedMessage}")
            }
        }
    }

    // ================= Users =================
    open suspend fun getUserByEmail(email: String): UserEntity? {
        val networkUser = runCatching {
            val resp = apiService.getUserByEmail(email)
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("getUserByEmail Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        if (networkUser != null) {
            userDao.insertUser(networkUser)
            return networkUser
        }
        return userDao.getUserByEmail(email)
    }

    open suspend fun getUserByPhone(phoneNumber: String): UserEntity? {
        val networkUser = runCatching {
            val resp = apiService.getUserByPhone(phoneNumber)
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("getUserByPhone Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        if (networkUser != null) {
            userDao.insertUser(networkUser)
            return networkUser
        }
        return userDao.getUserByPhone(phoneNumber)
    }

    open suspend fun registerUser(user: UserEntity): Long {
        val networkResult = runCatching {
            val resp = apiService.registerUser(user.toDto())
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("registerUser Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        val savedUser = networkResult ?: user
        return userDao.insertUser(savedUser)
    }

    open suspend fun loginOrRegisterWithPhone(phoneNumber: String): UserEntity {
        val networkUser = runCatching {
            val resp = apiService.loginOrRegisterWithPhone(PhoneLoginRequest(phoneNumber))
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("loginOrRegisterWithPhone Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        if (networkUser != null) {
            userDao.insertUser(networkUser)
            return networkUser
        }

        val existing = userDao.getUserByPhone(phoneNumber)
        if (existing != null) return existing

        val newUser = UserEntity(
            phoneNumber = phoneNumber.trim(),
            name = "Người dùng ${phoneNumber.takeLast(4)}",
            authProvider = "PHONE"
        )
        val newId = userDao.insertUser(newUser)
        return newUser.copy(id = newId)
    }

    open suspend fun loginOrRegisterWithGoogle(email: String, displayName: String): UserEntity {
        val networkUser = runCatching {
            val resp = apiService.loginOrRegisterWithGoogle(GoogleLoginRequest(email, displayName))
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("loginOrRegisterWithGoogle Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        if (networkUser != null) {
            userDao.insertUser(networkUser)
            return networkUser
        }

        val cleanEmail = email.trim()
        val existing = userDao.getUserByEmail(cleanEmail)
        if (existing != null) return existing

        val finalName = displayName.trim().ifBlank { cleanEmail.substringBefore("@") }
        val newUser = UserEntity(
            email = cleanEmail,
            name = finalName,
            authProvider = "GOOGLE"
        )
        val newId = userDao.insertUser(newUser)
        return newUser.copy(id = newId)
    }

    // ================= Categories =================
    open val allCategories: Flow<List<CategoryEntity>>
        get() = categoryDao.getAllCategories()

    // ================= Transactions =================
    open val allTransactions: Flow<List<TransactionEntity>>
        get() = transactionDao.getAllTransactions()

    open val aiDraftTransactions: Flow<List<TransactionEntity>>
        get() = transactionDao.getAiDraftTransactions()

    open suspend fun insertTransaction(transaction: TransactionEntity): Long {
        val networkTx = runCatching {
            val resp = apiService.insertTransaction(transaction.toDto())
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("insertTransaction Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        val targetTx = networkTx ?: transaction
        return transactionDao.insertTransaction(targetTx)
    }

    open suspend fun updateTransaction(transaction: TransactionEntity) {
        runCatching {
            apiService.updateTransaction(transaction.id, transaction.toDto())
        }.onFailure {
            System.err.println("updateTransaction Network Exception: ${it.localizedMessage}")
        }
        transactionDao.updateTransaction(transaction)
    }

    open suspend fun deleteTransaction(transaction: TransactionEntity) {
        runCatching {
            apiService.deleteTransaction(transaction.id)
        }.onFailure {
            System.err.println("deleteTransaction Network Exception: ${it.localizedMessage}")
        }
        transactionDao.deleteTransaction(transaction)
    }

    // ================= Budgets =================
    open fun getBudgetsByMonth(month: String): Flow<List<BudgetEntity>> =
        budgetDao.getBudgetsByMonth(month)

    open suspend fun insertBudget(budget: BudgetEntity): Long {
        val networkBudget = runCatching {
            val resp = apiService.insertBudget(budget.toDto())
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("insertBudget Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        val targetBudget = networkBudget ?: budget
        return budgetDao.insertBudget(targetBudget)
    }

    // ================= Savings Goals =================
    open val allSavingsGoals: Flow<List<SavingsGoalEntity>>
        get() = savingsGoalDao.getAllSavingsGoals()

    open suspend fun insertSavingsGoal(goal: SavingsGoalEntity): Long {
        val networkGoal = runCatching {
            val resp = apiService.insertSavingsGoal(goal.toDto())
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("insertSavingsGoal Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        val targetGoal = networkGoal ?: goal
        return savingsGoalDao.insertSavingsGoal(targetGoal)
    }

    open suspend fun updateSavingsGoal(goal: SavingsGoalEntity) {
        runCatching {
            apiService.updateSavingsGoal(goal.id, goal.toDto())
        }.onFailure {
            System.err.println("updateSavingsGoal Network Exception: ${it.localizedMessage}")
        }
        savingsGoalDao.updateSavingsGoal(goal)
    }

    open suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        runCatching {
            apiService.deleteSavingsGoal(goal.id)
        }.onFailure {
            System.err.println("deleteSavingsGoal Network Exception: ${it.localizedMessage}")
        }
        savingsGoalDao.deleteSavingsGoal(goal)
    }

    // ================= AI Rules =================
    open val allAiRules: Flow<List<AiRuleEntity>>
        get() = aiRuleDao.getAllAiRules()

    open suspend fun insertAiRule(rule: AiRuleEntity): Long {
        val networkRule = runCatching {
            val resp = apiService.insertAiRule(rule.toDto())
            if (resp.isSuccessful) resp.body()?.toEntity() else null
        }.onFailure {
            System.err.println("insertAiRule Network Exception: ${it.localizedMessage}")
        }.getOrNull()

        val targetRule = networkRule ?: rule
        return aiRuleDao.insertAiRule(targetRule)
    }

    open suspend fun deleteAiRule(rule: AiRuleEntity) {
        runCatching {
            apiService.deleteAiRule(rule.id)
        }.onFailure {
            System.err.println("deleteAiRule Network Exception: ${it.localizedMessage}")
        }
        aiRuleDao.deleteAiRule(rule)
    }

    // ================= Clear All Data =================
    open suspend fun clearAllData() {
        runCatching {
            apiService.clearAllData()
        }.onFailure {
            System.err.println("clearAllData Network Exception: ${it.localizedMessage}")
        }
        InMemoryDatabase.clearAllData()
    }
}
