package com.example.onlineshop.domain.model

data class LoginResult(
    val token: String,
    val refreshToken: String?,
    val requiresMfa: Boolean
)
