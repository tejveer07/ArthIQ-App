package com.arthiq.app.ui.screens.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arthiq.app.data.local.TokenManager
import com.arthiq.app.data.model.Expense
import com.arthiq.app.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AddExpenseUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    fun addExpense(
        title: String,
        amount: Double,
        category: String,
        date: LocalDate,
        description: String?,
        merchant: String?,
        recurring: Boolean
    ) {
        viewModelScope.launch {
            _uiState.value = AddExpenseUiState(isLoading = true)

            try {
                val userId = tokenManager.getUserId().first() ?: run {
                    _uiState.value = AddExpenseUiState(error = "User not found")
                    return@launch
                }

                val expense = Expense(
                    id = null,
                    title = title,
                    amount = amount,
                    category = category,
                    expenseDate = date.toString(),
                    description = description?.ifBlank { null },
                    merchant = merchant?.ifBlank { null },
                    recurring = recurring,
                    userId = userId
                )

                val result = expenseRepository.addExpense(expense)

                result.onSuccess {
                    _uiState.value = AddExpenseUiState(isSuccess = true)
                }.onFailure { error ->
                    _uiState.value = AddExpenseUiState(error = error.message ?: "Failed to add expense")
                }
            } catch (e: Exception) {
                _uiState.value = AddExpenseUiState(error = e.message ?: "Unknown error occurred")
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
