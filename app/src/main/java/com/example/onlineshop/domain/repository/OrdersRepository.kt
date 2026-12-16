package com.example.onlineshop.domain.repository

import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.domain.model.ShopOrder

interface OrdersRepository {
    suspend fun orders(token: String): List<ShopOrder>
    suspend fun createOrder(token: String, lines: List<CartLine>)
    suspend fun cancelOrder(token: String, id: Int)
}
