package com.example.onlineshop

import android.app.Application
import com.example.onlineshop.data.remote.*
import com.example.onlineshop.data.repository.*
import com.example.onlineshop.domain.repository.*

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
    val authenticationRepository: AuthenticationRepository by lazy { AuthenticationRepositoryImpl(AuthenticationApi(client)) }
    val accountRepository: AccountRepository by lazy { AccountRepositoryImpl(AccountApi(client)) }
    val catalogRepository: CatalogRepository by lazy { CatalogRepositoryImpl(CatalogApi(client)) }
    val cartRepository: CartRepository by lazy { CartRepositoryImpl(CartApi(client)) }
    val ordersRepository: OrdersRepository by lazy { OrdersRepositoryImpl(OrdersApi(client)) }
}