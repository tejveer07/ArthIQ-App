package com.arthiq.app.data.model

data class Budget(
    val id: Long? = null,
    val category: String,
    val monthlyLimit: Double,
    val alertThreshold: Double,
    val userId: Long
)
