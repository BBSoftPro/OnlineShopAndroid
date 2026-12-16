package com.example.onlineshop.domain.repository

import com.example.onlineshop.domain.model.CartLine

interface CartRepository {
    suspend fun cart(token: String): List<Pair<Int, Int>>
    suspend fun replaceCart(token: String, lines: List<CartLine>)
}
