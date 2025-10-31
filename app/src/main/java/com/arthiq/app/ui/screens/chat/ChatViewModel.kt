package com.arthiq.app.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arthiq.app.data.model.ChatMessage
import com.arthiq.app.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val suggestions: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadSuggestions()
        // Add welcome message
        addWelcomeMessage()
    }

    private fun addWelcomeMessage() {
        val welcomeMessage = ChatMessage(
            content = "👋 Hi! I'm arthIQ Assistant. I can help you understand your spending habits and provide financial insights. Ask me anything about your expenses!",
            isFromUser = false
        )
        _uiState.value = _uiState.value.copy(messages = listOf(welcomeMessage))
    }

    private fun loadSuggestions() {
        viewModelScope.launch {
            val result = chatRepository.getSuggestions()
            result.onSuccess { suggestions ->
                _uiState.value = _uiState.value.copy(suggestions = suggestions)
            }
        }
    }

    fun sendMessage(message: String) {
        if (message.isBlank()) return

        viewModelScope.launch {
            // Add user message
            val userMessage = ChatMessage(content = message, isFromUser = true)
            val currentMessages = _uiState.value.messages + userMessage
            _uiState.value = _uiState.value.copy(
                messages = currentMessages,
                isLoading = true,
                error = null
            )

            // Get AI response
            val result = chatRepository.sendMessage(message)

            result.onSuccess { response ->
                val aiMessage = ChatMessage(content = response.reply, isFromUser = false)
                _uiState.value = _uiState.value.copy(
                    messages = currentMessages + aiMessage,
                    suggestions = response.suggestions,
                    isLoading = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Failed to get response"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
