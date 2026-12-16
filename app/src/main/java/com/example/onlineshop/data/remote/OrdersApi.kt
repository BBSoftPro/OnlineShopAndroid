package com.example.onlineshop.data.remote

import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.domain.model.OrderStatus
import com.example.onlineshop.domain.model.ShopOrder
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class OrdersApi(private val client: ApiClient) {
    suspend fun orders(token: String): List<ShopOrder> {
        val items =
            client.request("GET", "${client.ordering}/orders?pageNumber=1&pageSize=100", token)
                .getJSONArray("result")
        return (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            ShopOrder(
                item.getInt("id"),
                BigDecimal(item.getString("totalPrice")),
                OrderStatus(item.getString("status")),
                LocalDate.parse(item.getString("orderDate").take(10))
            )
        }
    }

    suspend fun createOrder(token: String, lines: List<CartLine>) {
        val items = JSONArray()
        lines.forEach { line ->
            items.put(
                JSONObject().put("productId", line.product.id)
                    .put("quantity", line.quantity).put("price", line.product.price)
            )
        }
        client.request(
            "POST", "${client.ordering}/orders/create-order", token,
            JSONObject().put("items", items), UUID.randomUUID().toString()
        )
    }

    suspend fun cancelOrder(token: String, id: Int) {
        client.request("POST", "${client.ordering}/orders/$id/cancel", token)
    }
}
