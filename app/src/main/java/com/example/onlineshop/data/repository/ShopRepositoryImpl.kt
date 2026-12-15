package com.example.onlineshop.data.repository

import com.example.onlineshop.data.remote.ShopApi
import com.example.onlineshop.domain.model.*
import com.example.onlineshop.domain.repository.ShopRepository

class ShopRepositoryImpl(private val api: ShopApi) : ShopRepository {
    override suspend fun login(userName: String, password: String) = api.login(userName, password)
    override suspend fun sendOtp(token: String, type: String) = api.sendOtp(token, type)
    override suspend fun verifyOtp(token: String, ticketId: String, code: String) = api.verifyOtp(token, ticketId, code)
    override suspend fun completeMfa(token: String, ticketId: String, code: String) = api.completeMfa(token, ticketId, code)
    override suspend fun products(token: String) = api.products(token)
    override suspend fun cart(token: String) = api.cart(token)
    override suspend fun replaceCart(token: String, lines: List<CartLine>) = api.replaceCart(token, lines)
    override suspend fun orders(token: String) = api.orders(token)
    override suspend fun createOrder(token: String, lines: List<CartLine>) = api.createOrder(token, lines)
    override suspend fun cancelOrder(token: String, id: Int) = api.cancelOrder(token, id)
    override suspend fun logout(refreshToken: String) = api.logout(refreshToken)
    override suspend fun mfaStatus(token: String) = api.mfaStatus(token)
    override suspend fun setMfaStatus(token: String, enable: Boolean, verificationId: String) =
        api.setMfaStatus(token, enable, verificationId)
}