package com.example.onlineshop.data.repository

import com.example.onlineshop.data.remote.AccountApi
import com.example.onlineshop.domain.repository.AccountRepository

class AccountRepositoryImpl(private val api: AccountApi) : AccountRepository {
    override suspend fun mfaStatus(token: String) = api.mfaStatus(token)
    override suspend fun sendSettingsOtp(token: String) = api.sendSettingsOtp(token)
    override suspend fun verifySettingsOtp(token: String, ticketId: String, code: String) =
        api.verifySettingsOtp(token, ticketId, code)

    override suspend fun setMfaStatus(token: String, enable: Boolean, verificationId: String) =
        api.setMfaStatus(token, enable, verificationId)
}
