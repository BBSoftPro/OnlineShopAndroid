package com.example.onlineshop.domain.repository

interface AccountRepository {
    suspend fun mfaStatus(token: String): Boolean
    suspend fun sendSettingsOtp(token: String): String
    suspend fun verifySettingsOtp(token: String, ticketId: String, code: String): String
    suspend fun setMfaStatus(token: String, enable: Boolean, verificationId: String): Boolean
}
