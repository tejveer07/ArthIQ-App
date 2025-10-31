package com.arthiq.app.data.model

data class Template(
    val id: Long? = null,
    val name: String,
    val amount: Double,
    val category: String,
    val userId: Long
)
