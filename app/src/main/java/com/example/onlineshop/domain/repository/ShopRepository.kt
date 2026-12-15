package com.example.onlineshop.domain.repository

import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.domain.model.LoginResult
import com.example.onlineshop.domain.model.Product
import com.example.onlineshop.domain.model.ShopOrder

interface ShopRepository {
    suspend fun login(userName: String, password: String): LoginResult
    suspend fun sendOtp(token: String, type: String = "Login"): String
    suspend fun verifyOtp(token: String, ticketId: String, code: String): String
    suspend fun completeMfa(token: String, ticketId: String, code: String): LoginResult
    suspend fun products(token: String): List<Product>
    suspend fun cart(token: String): List<Pair<Int, Int>>
    suspend fun replaceCart(token: String, lines: List<CartLine>)
    suspend fun orders(token: String): List<ShopOrder>
    suspend fun createOrder(token: String, lines: List<CartLine>)
    suspend fun cancelOrder(token: String, id: Int)
    suspend fun logout(refreshToken: String)
    suspend fun mfaStatus(token: String): Boolean
    suspend fun setMfaStatus(token: String, enable: Boolean, verificationId: String): Boolean
}