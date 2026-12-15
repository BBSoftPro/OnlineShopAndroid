package com.example.onlineshop

import android.app.Application
import com.example.onlineshop.data.remote.ShopApi
import com.example.onlineshop.data.repository.ShopRepositoryImpl
import com.example.onlineshop.domain.repository.ShopRepository

class OnlineShopApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}

class AppContainer {
    val shopRepository: ShopRepository by lazy { ShopRepositoryImpl(ShopApi()) }
}