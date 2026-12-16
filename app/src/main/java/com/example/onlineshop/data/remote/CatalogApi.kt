package com.example.onlineshop.data.remote

import com.example.onlineshop.domain.model.Product
import java.math.BigDecimal

class CatalogApi(private val client: ApiClient) {
    suspend fun products(token: String): List<Product> {
        val items = client.request("GET", "${client.catalog}/products?page=1&pageSize=100", token)
            .getJSONObject("result").getJSONArray("products")
        return (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            Product(
                item.getInt("id"), item.getString("name"), BigDecimal(item.getString("price")),
                item.getInt("stockQuantity"), item.optString("sku")
            )
        }
    }
}
