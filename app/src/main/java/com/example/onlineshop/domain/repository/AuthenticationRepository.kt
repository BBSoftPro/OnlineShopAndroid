package com.example.onlineshop.domain.repository

import com.example.onlineshop.domain.model.LoginResult

interface AuthenticationRepository {
    suspend fun login(userName: String, password: String): LoginResult
    suspend fun sendLoginOtp(token: String): String
    suspend fun completeMfa(token: String, ticketId: String, code: String): LoginResult
    suspend fun logout(refreshToken: String)
}
