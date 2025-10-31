package com.arthiq.app.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arthiq.app.data.local.TokenManager
import com.arthiq.app.data.model.Expense
import com.arthiq.app.data.repository.AuthRepository
import com.arthiq.app.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val expenses: List<Expense> = emptyList(),
    val totalExpenses: Double = 0.0,
    val monthlyExpenses: Double = 0.0,
    val error: String? = null
)

private const val TAG = "HomeViewModel"

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val expenseRepository: ExpenseRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            try {
                Log.d(TAG, "Starting to load user data...")

                val userName = tokenManager.getUserName().first() ?: "User"
                val userId = tokenManager.getUserId().first()

                Log.d(TAG, "User ID: $userId, User Name: $userName")

                if (userId == null) {
                    Log.e(TAG, "User ID is null!")
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        userName = userName,
                        error = "User not found. Please login again."
                    )
                    return@launch
                }

                _uiState.value = _uiState.value.copy(
                    userName = userName,
                    isLoading = true
                )

                // Fetch expenses
                Log.d(TAG, "Fetching expenses for user ID: $userId")
                val result = expenseRepository.getExpenses(userId)

                result.onSuccess { expenses ->
                    Log.d(TAG, "Successfully fetched ${expenses.size} expenses")
                    expenses.forEach { expense ->
                        Log.d(TAG, "Expense: ${expense.title} - ${expense.amount} - ${expense.expenseDate}")
                    }

                    val total = expenses.sumOf { it.amount }
                    val monthlyTotal = calculateMonthlyTotal(expenses)

                    Log.d(TAG, "Total: $total, Monthly: $monthlyTotal")

                    _uiState.value = HomeUiState(
                        isLoading = false,
                        userName = userName,
                        expenses = expenses,
                        totalExpenses = total,
                        monthlyExpenses = monthlyTotal
                    )
                }.onFailure { error ->
                    Log.e(TAG, "Failed to fetch expenses: ${error.message}", error)
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        userName = userName,
                        error = error.message
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception in loadUserData: ${e.message}", e)
                _uiState.value = HomeUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    private fun calculateMonthlyTotal(expenses: List<Expense>): Double {
        return try {
            val currentMonth = java.time.LocalDate.now().monthValue
            val currentYear = java.time.LocalDate.now().year

            Log.d(TAG, "Calculating monthly total for month: $currentMonth, year: $currentYear")

            val monthlyExpenses = expenses.filter { expense ->
                val date = java.time.LocalDate.parse(expense.expenseDate)
                date.monthValue == currentMonth && date.year == currentYear
            }

            val total = monthlyExpenses.sumOf { it.amount }
            Log.d(TAG, "Monthly expenses count: ${monthlyExpenses.size}, total: $total")

            total
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating monthly total: ${e.message}", e)
            0.0
        }
    }

    fun refreshExpenses() {
        Log.d(TAG, "Refreshing expenses...")
        loadUserData()
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
