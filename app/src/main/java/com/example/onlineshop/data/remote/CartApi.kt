package com.example.onlineshop.data.remote

import com.example.onlineshop.domain.model.CartLine
import org.json.JSONArray
import org.json.JSONObject

class CartApi(private val client: ApiClient) {
    suspend fun cart(token: String): List<Pair<Int, Int>> {
        val items = client.request("GET", "${client.ordering}/cart", token).getJSONArray("result")
        return (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            item.getInt("productId") to item.getInt("quantity")
        }
    }

    suspend fun replaceCart(token: String, lines: List<CartLine>) {
        val items = JSONArray()
        lines.forEach { line ->
            items.put(JSONObject().put("productId", line.product.id).put("quantity", line.quantity))
        }
        client.request("PUT", "${client.ordering}/cart", token, JSONObject().put("items", items))
    }
}
