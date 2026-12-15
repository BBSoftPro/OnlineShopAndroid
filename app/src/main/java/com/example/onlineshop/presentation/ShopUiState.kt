package com.example.onlineshop.presentation

import com.example.onlineshop.domain.model.*

enum class ShopDestination { Home, Products, More, CartAndOrders, Profile, Settings, MfaSettings }
enum class CartOrdersTab { Cart, Orders }

data class ShopUiState(
    val isSignedIn: Boolean = false,
    val requiresLoginMfa: Boolean = false,
    val username: String = "",
    val loginCode: String = "",
    val settingsCode: String = "",
    val destination: ShopDestination = ShopDestination.Home,
    val cartOrdersTab: CartOrdersTab = CartOrdersTab.Cart,
    val isBusy: Boolean = false,
    val alertMessage: String? = null,
    val message: String? = null,
    val products: List<Product> = emptyList(),
    val cart: List<CartLine> = emptyList(),
    val orders: List<ShopOrder> = emptyList(),
    val mfaEnabled: Boolean? = null,
    val pendingMfaEnabled: Boolean? = null
)