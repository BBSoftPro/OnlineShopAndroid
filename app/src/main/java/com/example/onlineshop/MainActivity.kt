package com.example.onlineshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.onlineshop.presentation.CartViewModel
import com.example.onlineshop.presentation.CatalogViewModel
import com.example.onlineshop.presentation.OrdersViewModel
import com.example.onlineshop.presentation.SessionViewModel
import com.example.onlineshop.presentation.SettingsViewModel
import com.example.onlineshop.ui.ShopApp
import com.example.onlineshop.ui.theme.OnlineShopTheme

class MainActivity : ComponentActivity() {
    private val container get() = (application as OnlineShopApplication).container
    private val session: SessionViewModel by viewModels {
        FeatureFactory { SessionViewModel(container.authenticationRepository) }
    }
    private val catalog: CatalogViewModel by viewModels {
        FeatureFactory { CatalogViewModel(container.catalogRepository, session) }
    }
    private val cart: CartViewModel by viewModels {
        FeatureFactory { CartViewModel(container.cartRepository, session) }
    }
    private val orders: OrdersViewModel by viewModels {
        FeatureFactory {
            OrdersViewModel(
                container.ordersRepository,
                container.cartRepository,
                session
            )
        }
    }
    private val settings: SettingsViewModel by viewModels {
        FeatureFactory { SettingsViewModel(container.accountRepository, session) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkThemeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val darkTheme = darkThemeOverride ?: isSystemInDarkTheme()
            OnlineShopTheme(darkTheme = darkTheme) {
                ShopApp(session, catalog, cart, orders, settings, darkTheme) {
                    darkThemeOverride = it
                }
            }
        }
    }
}

private class FeatureFactory(private val createViewModel: () -> ViewModel) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val model = createViewModel()
        require(modelClass.isInstance(model))
        return model as T
    }
}
