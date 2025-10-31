package com.arthiq.app.data.repository

import com.arthiq.app.data.api.ArthiqApi
import com.arthiq.app.data.model.Template
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TemplateRepository @Inject constructor(
    private val api: ArthiqApi
) {
    suspend fun getTemplates(userId: Long): Result<List<Template>> {
        return try {
            val response = api.getTemplates(userId)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to fetch templates"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addTemplate(template: Template): Result<Template> {
        return try {
            val response = api.addTemplate(template)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to add template"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTemplate(id: Long): Result<Unit> {
        return try {
            val response = api.deleteTemplate(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Failed to delete template"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
