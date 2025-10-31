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

data class ExpenseListUiState(
    val isLoading: Boolean = true,
    val expenses: List<Expense> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseListUiState())
    val uiState: StateFlow<ExpenseListUiState> = _uiState.asStateFlow()

    init {
        loadExpenses()
    }

    fun loadExpenses() {
        viewModelScope.launch {
            _uiState.value = ExpenseListUiState(isLoading = true)

            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val result = expenseRepository.getExpenses(userId)

                result.onSuccess { expenses ->
                    _uiState.value = ExpenseListUiState(
                        isLoading = false,
                        expenses = expenses.sortedByDescending { it.expenseDate }
                    )
                }.onFailure { error ->
                    _uiState.value = ExpenseListUiState(
                        isLoading = false,
                        error = error.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = ExpenseListUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch {
            val result = expenseRepository.deleteExpense(expenseId)
            result.onSuccess {
                loadExpenses() // Reload list
            }
        }
    }
}
