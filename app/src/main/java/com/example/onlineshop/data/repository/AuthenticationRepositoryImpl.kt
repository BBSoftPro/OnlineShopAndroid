package com.example.onlineshop.data.repository

import com.example.onlineshop.data.remote.AuthenticationApi
import com.example.onlineshop.domain.repository.AuthenticationRepository

class AuthenticationRepositoryImpl(private val api: AuthenticationApi) : AuthenticationRepository {
    override suspend fun login(userName: String, password: String) = api.login(userName, password)
    override suspend fun sendLoginOtp(token: String) = api.sendLoginOtp(token)
    override suspend fun completeMfa(token: String, ticketId: String, code: String) =
        api.completeMfa(token, ticketId, code)

    override suspend fun logout(refreshToken: String) = api.logout(refreshToken)
}
