package com.arthiq.app.data.repository

import com.arthiq.app.data.api.ArthiqApi
import com.arthiq.app.data.model.Budget
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val api: ArthiqApi
) {
    suspend fun getBudgets(userId: Long): Result<List<Budget>> {
        return try {
            val response = api.getBudgets(userId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch budgets"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addBudget(budget: Budget): Result<Budget> {
        return try {
            val response = api.addBudget(budget)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to add budget"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBudget(id: Long): Result<Unit> {
        return try {
            val response = api.deleteBudget(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to delete budget"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
