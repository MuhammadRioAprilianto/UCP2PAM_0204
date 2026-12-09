package com.ktp.ternakku_204.model

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

data class MessageResponse(
    val success: Boolean,
    val message: String
)
