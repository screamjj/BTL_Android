package com.example.smartspend.ui.dashboard

import com.example.smartspend.util.CurrentMonth
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartspend.data.local.entity.BudgetEntity
import com.example.smartspend.data.local.entity.CategoryEntity
import com.example.smartspend.data.local.entity.TransactionEntity
import com.example.smartspend.data.repository.SmartSpendRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class BudgetViewMode {
    WEEKLY, MONTHLY
}

data class DashboardUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val budgetViewMode: BudgetViewMode = BudgetViewMode.MONTHLY,
    val monthlyBudgetLimit: Double = 6400000.0,
    val monthlyBudgetSpent: Double = 5345000.0,
    val weeklyBudgetLimit: Double = 1600000.0,
    val weeklyBudgetSpent: Double = 1336250.0,
    val aiSuggestion: String = "SpendMate gợi ý: Bạn đang chi tiêu hợp lý trong tuần này, thấp hơn 15% so với tháng trước.",
    val isLoading: Boolean = false
)

class DashboardViewModel(
    private val repository: SmartSpendRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            combine(
                repository.allTransactions,
                repository.allCategories,
                repository.getBudgetsByMonth(CurrentMonth.key())
            ) { transactions, categories, budgets ->
                val income = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
                val expense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                val balance = income - expense

                val totalLimit = if (budgets.isNotEmpty()) budgets.sumOf { it.monthlyLimit } else 6400000.0
                val totalSpent = if (transactions.isNotEmpty()) {
                    transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                } else {
                    5345000.0
                }

                val weeklyLimit = totalLimit / 4.0
                val weeklySpent = totalSpent / 4.0

                val isOverBudget = if (_uiState.value.budgetViewMode == BudgetViewMode.WEEKLY) weeklySpent > weeklyLimit else totalSpent > totalLimit
                val suggestion = if (isOverBudget) {
                    "SpendMate cảnh báo 😤: Chi tiêu của bạn đã vượt quá hạn mức ngân sách! Hãy thắt chặt chi tiêu ngay."
                } else {
                    "SpendMate gợi ý: Chi tiêu của bạn đang trong tầm kiểm soát, duy trì phong độ tiết kiệm này nhé!"
                }

                _uiState.value.copy(
                    transactions = transactions,
                    categories = categories,
                    budgets = budgets,
                    totalIncome = if (income > 0) income else 32000000.0,
                    totalExpense = if (expense > 0) expense else 5345000.0,
                    balance = if (balance != 0.0) balance else 26655000.0,
                    monthlyBudgetLimit = if (totalLimit > 0) totalLimit else 6400000.0,
                    monthlyBudgetSpent = totalSpent,
                    weeklyBudgetLimit = weeklyLimit,
                    weeklyBudgetSpent = weeklySpent,
                    aiSuggestion = suggestion,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun setBudgetViewMode(mode: BudgetViewMode) {
        _uiState.update { state ->
            val limit = if (mode == BudgetViewMode.WEEKLY) state.weeklyBudgetLimit else state.monthlyBudgetLimit
            val spent = if (mode == BudgetViewMode.WEEKLY) state.weeklyBudgetSpent else state.monthlyBudgetSpent
            val suggestion = if (spent > limit) {
                "SpendMate cảnh báo 😤: Bạn đã tiêu vượt quá hạn mức ngân sách ${if (mode == BudgetViewMode.WEEKLY) "tuần" else "tháng"} này!"
            } else {
                "SpendMate gợi ý: Ngân sách ${if (mode == BudgetViewMode.WEEKLY) "tuần" else "tháng"} này còn ổn định, tiếp tục phát huy!"
            }
            state.copy(budgetViewMode = mode, aiSuggestion = suggestion)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
}
