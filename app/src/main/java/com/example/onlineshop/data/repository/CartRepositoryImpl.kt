package com.example.onlineshop.data.repository

import com.example.onlineshop.data.remote.CartApi
import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.domain.repository.CartRepository

class CartRepositoryImpl(private val api: CartApi) : CartRepository {
    override suspend fun cart(token: String) = api.cart(token)
    override suspend fun replaceCart(token: String, lines: List<CartLine>) =
        api.replaceCart(token, lines)
}
