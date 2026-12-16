package com.example.onlineshop.data.repository

import com.example.onlineshop.data.remote.OrdersApi
import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.domain.repository.OrdersRepository

class OrdersRepositoryImpl(private val api: OrdersApi) : OrdersRepository {
    override suspend fun orders(token: String) = api.orders(token)
    override suspend fun createOrder(token: String, lines: List<CartLine>) =
        api.createOrder(token, lines)

    override suspend fun cancelOrder(token: String, id: Int) = api.cancelOrder(token, id)
}
