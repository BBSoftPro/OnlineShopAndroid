package com.example.onlineshop.data.repository

import com.example.onlineshop.data.remote.CatalogApi
import com.example.onlineshop.domain.repository.CatalogRepository

class CatalogRepositoryImpl(private val api: CatalogApi) : CatalogRepository {
    override suspend fun products(token: String) = api.products(token)
}
