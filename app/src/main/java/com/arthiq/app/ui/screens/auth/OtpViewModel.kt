package com.arthiq.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arthiq.app.data.model.AuthResponse
import com.arthiq.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OtpUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val isResending: Boolean = false,
    val resendSuccess: Boolean = false,
    val authResponse: AuthResponse? = null  // NEW: Store auth response
)

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OtpUiState())
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _uiState.value = OtpUiState(isLoading = true)

            val result = authRepository.verifyOtp(email, otp)

            result.onSuccess { authResponse ->
                _uiState.value = OtpUiState(
                    isSuccess = true,
                    authResponse = authResponse
                )
            }.onFailure { error ->
                _uiState.value = OtpUiState(error = error.message ?: "Invalid OTP")
            }
        }
    }

    fun resendOtp(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isResending = true, error = null)

            val result = authRepository.resendOtp(email)

            result.onSuccess {
                _uiState.value = OtpUiState(resendSuccess = true)
            }.onFailure { error ->
                _uiState.value = OtpUiState(error = error.message ?: "Failed to resend OTP")
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearResendSuccess() {
        _uiState.value = _uiState.value.copy(resendSuccess = false)
    }
}
