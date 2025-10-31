package com.arthiq.app.ui.screens.template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arthiq.app.data.local.TokenManager
import com.arthiq.app.data.model.Expense
import com.arthiq.app.data.model.Template
import com.arthiq.app.data.repository.ExpenseRepository
import com.arthiq.app.data.repository.TemplateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class TemplateUiState(
    val isLoading: Boolean = true,
    val templates: List<Template> = emptyList(),
    val error: String? = null,
    val isAdding: Boolean = false
)

@HiltViewModel
class TemplateViewModel @Inject constructor(
    private val templateRepository: TemplateRepository,
    private val expenseRepository: ExpenseRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(TemplateUiState())
    val uiState: StateFlow<TemplateUiState> = _uiState.asStateFlow()

    init {
        loadTemplates()
    }

    fun loadTemplates() {
        viewModelScope.launch {
            _uiState.value = TemplateUiState(isLoading = true)

            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val result = templateRepository.getTemplates(userId)

                result.onSuccess { templates ->
                    _uiState.value = TemplateUiState(
                        isLoading = false,
                        templates = templates
                    )
                }.onFailure { error ->
                    _uiState.value = TemplateUiState(
                        isLoading = false,
                        error = error.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = TemplateUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun addTemplate(name: String, amount: Double, category: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAdding = true)

            try {
                val userId = tokenManager.getUserId().first() ?: return@launch

                val template = Template(
                    id = null,
                    name = name,
                    amount = amount,
                    category = category,
                    userId = userId
                )

                val result = templateRepository.addTemplate(template)

                result.onSuccess {
                    loadTemplates()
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

    fun deleteTemplate(templateId: Long) {
        viewModelScope.launch {
            val result = templateRepository.deleteTemplate(templateId)
            result.onSuccess {
                loadTemplates()
            }
        }
    }

    fun useTemplate(template: Template) {
        viewModelScope.launch {
            try {
                val userId = tokenManager.getUserId().first() ?: return@launch

                val expense = Expense(
                    id = null,
                    title = template.name,
                    amount = template.amount,
                    category = template.category,
                    expenseDate = LocalDate.now().toString(),
                    description = "From template: ${template.name}",
                    merchant = null,
                    recurring = false,
                    userId = userId
                )

                expenseRepository.addExpense(expense)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
