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
import javax.inject.Inject

data class EditExpenseUiState(
    val isLoading: Boolean = true,
    val expense: Expense? = null,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class EditExpenseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditExpenseUiState())
    val uiState: StateFlow<EditExpenseUiState> = _uiState.asStateFlow()

    fun loadExpense(expenseId: Long) {
        viewModelScope.launch {
            _uiState.value = EditExpenseUiState(isLoading = true)

            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val result = expenseRepository.getExpenses(userId)

                result.onSuccess { expenses ->
                    val expense = expenses.find { it.id == expenseId }
                    _uiState.value = EditExpenseUiState(
                        isLoading = false,
                        expense = expense
                    )
                }.onFailure { error ->
                    _uiState.value = EditExpenseUiState(
                        isLoading = false,
                        error = error.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = EditExpenseUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val result = expenseRepository.updateExpense(expense.id!!, expense)

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSuccess = true
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
