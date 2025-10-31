package com.arthiq.app.data.repository

import com.arthiq.app.data.api.ArthiqApi
import com.arthiq.app.data.local.TokenManager
import com.arthiq.app.data.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ArthiqApi,
    private val tokenManager: TokenManager
) {
    // Register user - OTP is sent automatically by backend
    suspend fun register(name: String, email: String, password: String): Result<String> {
        return try {
            val response = api.register(RegisterRequest(name, email, password))
            if (response.isSuccessful) {
                val body = response.body()?.string() ?: "Registration successful"
                Result.success(body)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Registration failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun verifyOtp(email: String, otp: String): Result<AuthResponse> {
        return try {
            val response = api.verifyOtp(OtpVerifyRequest(email, otp))
            if (response.isSuccessful) {
                val authResponse = response.body()!!
                // Save token and user data (auto-login)
                tokenManager.saveAuthData(
                    token = authResponse.token,
                    userId = authResponse.user.id,
                    userName = authResponse.user.name,
                    userEmail = authResponse.user.email
                )
                Result.success(authResponse)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "OTP verification failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resendOtp(email: String): Result<String> {
        return try {
            val response = api.resendOtp(OtpRequest(email))
            if (response.isSuccessful) {
                Result.success(response.body() ?: "OTP resent successfully")
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to resend OTP"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val authResponse = response.body()!!
                // Save token and user data
                tokenManager.saveAuthData(
                    token = authResponse.token,
                    userId = authResponse.user.id,
                    userName = authResponse.user.name,
                    userEmail = authResponse.user.email
                )
                Result.success(authResponse)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Login failed"
                Result.failure(Exception(errorBody))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        tokenManager.clearAuthData()
    }
}
