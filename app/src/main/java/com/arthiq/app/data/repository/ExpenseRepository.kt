package com.arthiq.app.data.repository

import com.arthiq.app.data.api.ArthiqApi
import com.arthiq.app.data.model.Expense
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    private val api: ArthiqApi
) {
    suspend fun getExpenses(userId: Long): Result<List<Expense>> {
        return try {
            val response = api.getExpenses(userId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch expenses"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getExpensesByDateRange(
        userId: Long,
        startDate: String,
        endDate: String
    ): Result<List<Expense>> {
        return try {
            val response = api.getExpensesByDateRange(userId, startDate, endDate)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch expenses"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addExpense(expense: Expense): Result<Expense> {
        return try {
            val response = api.addExpense(expense)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to add expense"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateExpense(id: Long, expense: Expense): Result<Expense> {
        return try {
            val response = api.updateExpense(id, expense)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to update expense"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteExpense(id: Long): Result<Unit> {
        return try {
            val response = api.deleteExpense(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to delete expense"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
