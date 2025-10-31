package com.arthiq.app.ui.screens.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arthiq.app.data.local.TokenManager
import com.arthiq.app.data.model.CategorySummary
import com.arthiq.app.data.model.MonthlySummary
import com.arthiq.app.data.model.SpendingTrend
import com.arthiq.app.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ReportUiState(
    val isLoading: Boolean = true,
    val monthlySummary: MonthlySummary? = null,
    val weeklySummary: MonthlySummary? = null,
    val spendingTrends: List<SpendingTrend> = emptyList(),
    val topCategories: List<CategorySummary> = emptyList(),
    val topMerchants: List<CategorySummary> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        loadReports()
    }

    fun loadReports() {
        viewModelScope.launch {
            _uiState.value = ReportUiState(isLoading = true)

            try {
                val userId = tokenManager.getUserId().first() ?: return@launch
                val now = LocalDate.now()

                // Load all reports in parallel
                val monthlyResult = reportRepository.getMonthlySummary(userId, now.monthValue, now.year)
                val weeklyResult = reportRepository.getWeeklySummary(userId, now.dayOfYear / 7, now.year)
                val trendsResult = reportRepository.getSpendingTrends(userId, 6)
                val categoriesResult = reportRepository.getTopCategories(userId, 5)
                val merchantsResult = reportRepository.getTopMerchants(userId, 5)

                _uiState.value = ReportUiState(
                    isLoading = false,
                    monthlySummary = monthlyResult.getOrNull(),
                    weeklySummary = weeklyResult.getOrNull(),
                    spendingTrends = trendsResult.getOrNull() ?: emptyList(),
                    topCategories = categoriesResult.getOrNull() ?: emptyList(),
                    topMerchants = merchantsResult.getOrNull() ?: emptyList()
                )
            } catch (e: Exception) {
                _uiState.value = ReportUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
