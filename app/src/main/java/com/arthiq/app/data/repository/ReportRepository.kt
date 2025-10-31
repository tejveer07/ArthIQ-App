package com.arthiq.app.data.repository

import com.arthiq.app.data.api.ArthiqApi
import com.arthiq.app.data.model.CategorySummary
import com.arthiq.app.data.model.MonthlySummary
import com.arthiq.app.data.model.SpendingTrend
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepository @Inject constructor(
    private val api: ArthiqApi
) {
    suspend fun getMonthlySummary(userId: Long, month: Int, year: Int): Result<MonthlySummary> {
        return try {
            val response = api.getMonthlySummary(userId, month, year)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch summary"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeeklySummary(userId: Long, week: Int, year: Int): Result<MonthlySummary> {
        return try {
            val response = api.getWeeklySummary(userId, week, year)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch summary"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSpendingTrends(userId: Long, months: Int): Result<List<SpendingTrend>> {
        return try {
            val response = api.getSpendingTrends(userId, months)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch trends"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTopCategories(userId: Long, limit: Int): Result<List<CategorySummary>> {
        return try {
            val response = api.getTopCategories(userId, limit)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch categories"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTopMerchants(userId: Long, limit: Int): Result<List<CategorySummary>> {
        return try {
            val response = api.getTopMerchants(userId, limit)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch merchants"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
