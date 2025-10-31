package com.arthiq.app.data.model

data class OtpVerifyRequest(
    val email: String,
    val otp: String
)

data class OtpRequest(
    val email: String
)
