package com.arthiq.app.data.model

data class Expense(
    val id: Long? = null,
    val title: String,
    val amount: Double,
    val category: String,
    val description: String? = null,
    val expenseDate: String, // Format: "2025-10-29"
    val merchant: String? = null,
    val recurring: Boolean = false,
    val userId: Long
)
