package com.arthiq.app.ui.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arthiq.app.data.local.TokenManager
import com.arthiq.app.data.model.Budget
import com.arthiq.app.data.repository.BudgetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetUiState(
    val isLoading: Boolean = true,
    val budgets: List<Budget> = emptyList(),
    val error: String? = null,
    val isAdding: Boolean = false
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    init {
        loadBudgets()
    }

    fun loadBudgets() {
        viewModelScope.launch {
            _uiState.value = BudgetUiState(isLoading = true)

            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val result = budgetRepository.getBudgets(userId)

                result.onSuccess { budgets ->
                    _uiState.value = BudgetUiState(
                        isLoading = false,
                        budgets = budgets
                    )
                }.onFailure { error ->
                    _uiState.value = BudgetUiState(
                        isLoading = false,
                        error = error.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = BudgetUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun addBudget(category: String, monthlyLimit: Double, alertThreshold: Double) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAdding = true)

            try {
                val userId = tokenManager.getUserId().first() ?: return@launch

                val budget = Budget(
                    id = null,
                    category = category,
                    monthlyLimit = monthlyLimit,
                    alertThreshold = alertThreshold,
                    userId = userId
                )

                val result = budgetRepository.addBudget(budget)

                result.onSuccess {
                    loadBudgets()
                }.onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isAdding = false,
                        error = error.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAdding = false,
                    error = e.message
                )
            }
        }
    }

    fun deleteBudget(budgetId: Long) {
        viewModelScope.launch {
            val result = budgetRepository.deleteBudget(budgetId)
            result.onSuccess {
                loadBudgets()
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
