package com.example.onlineshop

import android.app.Application
import com.example.onlineshop.data.remote.AccountApi
import com.example.onlineshop.data.remote.ApiClient
import com.example.onlineshop.data.remote.AuthenticationApi
import com.example.onlineshop.data.remote.CartApi
import com.example.onlineshop.data.remote.CatalogApi
import com.example.onlineshop.data.remote.OrdersApi
import com.example.onlineshop.data.repository.AccountRepositoryImpl
import com.example.onlineshop.data.repository.AuthenticationRepositoryImpl
import com.example.onlineshop.data.repository.CartRepositoryImpl
import com.example.onlineshop.data.repository.CatalogRepositoryImpl
import com.example.onlineshop.data.repository.OrdersRepositoryImpl
import com.example.onlineshop.domain.repository.AccountRepository
import com.example.onlineshop.domain.repository.AuthenticationRepository
import com.example.onlineshop.domain.repository.CartRepository
import com.example.onlineshop.domain.repository.CatalogRepository
import com.example.onlineshop.domain.repository.OrdersRepository

class OnlineShopApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}

class AppContainer {
    private val client by lazy { ApiClient() }
    val authenticationRepository: AuthenticationRepository by lazy {
        AuthenticationRepositoryImpl(
            AuthenticationApi(client)
        )
    }
    val accountRepository: AccountRepository by lazy { AccountRepositoryImpl(AccountApi(client)) }
    val catalogRepository: CatalogRepository by lazy { CatalogRepositoryImpl(CatalogApi(client)) }
    val cartRepository: CartRepository by lazy { CartRepositoryImpl(CartApi(client)) }
    val ordersRepository: OrdersRepository by lazy { OrdersRepositoryImpl(OrdersApi(client)) }
}