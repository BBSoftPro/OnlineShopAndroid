package com.example.onlineshop.domain.repository

import com.example.onlineshop.domain.model.Product

interface CatalogRepository {
    suspend fun products(token: String): List<Product>
}
