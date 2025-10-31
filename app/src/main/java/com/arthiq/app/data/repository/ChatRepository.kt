package com.arthiq.app.data.repository

import com.arthiq.app.data.api.ArthiqApi
import com.arthiq.app.data.model.ChatRequest
import com.arthiq.app.data.model.ChatResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val api: ArthiqApi
) {
    suspend fun sendMessage(message: String): Result<ChatResponse> {
        return try {
            val response = api.chat(ChatRequest(message))
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to get AI response"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSuggestions(): Result<List<String>> {
        return try {
            val response = api.getSuggestions()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to get suggestions"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
