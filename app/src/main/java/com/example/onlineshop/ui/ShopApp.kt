package com.example.onlineshop.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.onlineshop.presentation.CartViewModel
import com.example.onlineshop.presentation.CatalogViewModel
import com.example.onlineshop.presentation.OrdersViewModel
import com.example.onlineshop.presentation.SessionViewModel
import com.example.onlineshop.presentation.SettingsViewModel
import com.example.onlineshop.ui.screens.CartScreen
import com.example.onlineshop.ui.screens.CatalogScreen
import com.example.onlineshop.ui.screens.HomeScreen
import com.example.onlineshop.ui.screens.LoginScreen
import com.example.onlineshop.ui.screens.MfaScreen
import com.example.onlineshop.ui.screens.MfaSettingsScreen
import com.example.onlineshop.ui.screens.MoreScreen
import com.example.onlineshop.ui.screens.OrdersScreen
import com.example.onlineshop.ui.screens.ProfileScreen
import com.example.onlineshop.ui.screens.SettingsScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

@Composable
fun ShopApp(
    sessionViewModel: SessionViewModel,
    catalogViewModel: CatalogViewModel,
    cartViewModel: CartViewModel,
    ordersViewModel: OrdersViewModel,
    settingsViewModel: SettingsViewModel,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {
    val session by sessionViewModel.uiState.collectAsState()
    val catalog by catalogViewModel.uiState.collectAsState()
    val cart by cartViewModel.uiState.collectAsState()
    val orders by ordersViewModel.uiState.collectAsState()
    val settings by settingsViewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var password by rememberSaveable { mutableStateOf("") }
    var destination by rememberSaveable { mutableStateOf(ShopDestination.Home) }
    var cartOrdersTab by rememberSaveable { mutableStateOf(CartOrdersTab.Cart) }

    LaunchedEffect(session.isSignedIn) {
        if (session.isSignedIn) catalogViewModel.load(cartViewModel::load)
    }
    ShowAlert(session.alert, sessionViewModel::clearAlert, snackbar)
    ShowAlert(catalog.alert, catalogViewModel::clearAlert, snackbar)
    ShowAlert(cart.alert, cartViewModel::clearAlert, snackbar)
    ShowAlert(orders.alert, ordersViewModel::clearAlert, snackbar)
    ShowAlert(settings.alert, settingsViewModel::clearAlert, snackbar)
    ClearMessage(cart.message, cartViewModel::clearMessage)
    ClearMessage(orders.message, ordersViewModel::clearMessage)
    ClearMessage(settings.message, settingsViewModel::clearMessage)

    fun navigate(target: ShopDestination) {
        destination = target
        if (target == ShopDestination.Settings) settingsViewModel.load()
        if (target == ShopDestination.CartAndOrders && cartOrdersTab == CartOrdersTab.Orders) ordersViewModel.load()
    }

    fun logout() {
        sessionViewModel.logout()
        catalogViewModel.clear()
        cartViewModel.clear()
        ordersViewModel.clear()
        settingsViewModel.clear()
        destination = ShopDestination.Home
        cartOrdersTab = CartOrdersTab.Cart
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(bottomBar = {
            if (session.isSignedIn) NavigationBar {
                val tabs = listOf(
                    Triple("⌂", "Home", ShopDestination.Home),
                    Triple("▦", "Products", ShopDestination.Products),
                    Triple("☰", "More", ShopDestination.More)
                )
                tabs.forEach { (icon, label, target) ->
                    NavigationBarItem(
                        selected = destination == target || (target == ShopDestination.More &&
                                destination !in listOf(
                            ShopDestination.Home,
                            ShopDestination.Products
                        )),
                        onClick = { navigate(target) },
                        icon = { Text(icon) }, label = { Text(label) }
                    )
                }
            }
        }) { padding ->
            Column(Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(20.dp))
                Text(
                    "Online Shop",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Browse, choose, and order",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                (cart.message ?: orders.message ?: settings.message)?.let {
                    Text(it, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                }
                if (session.isBusy || catalog.isBusy || cart.isBusy || orders.isBusy || settings.isBusy)
                    LinearProgressIndicator(Modifier.fillMaxWidth())

                when {
                    !session.isSignedIn && !session.requiresMfa -> LoginScreen(
                        session.username, sessionViewModel::updateUsername, password,
                        { password = it }, session.isBusy,
                        { sessionViewModel.signIn(password); password = "" }
                    )

                    !session.isSignedIn -> MfaScreen(
                        session.loginCode, sessionViewModel::updateLoginCode, session.isBusy,
                        sessionViewModel::verifyLoginCode, sessionViewModel::cancelLoginVerification
                    )

                    else -> when (destination) {
                        ShopDestination.Home -> HomeScreen()
                        ShopDestination.Products -> CatalogScreen(
                            catalog.products, cart.lines.sumOf { it.quantity },
                            { navigate(ShopDestination.CartAndOrders) },
                            { catalogViewModel.load(cartViewModel::load) }, cartViewModel::add,
                            isRefreshing = catalog.isBusy
                        )

                        ShopDestination.More -> MoreScreen(
                            { navigate(ShopDestination.CartAndOrders) },
                            { navigate(ShopDestination.Profile) },
                            { navigate(ShopDestination.Settings) }, ::logout
                        )

                        ShopDestination.CartAndOrders -> {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CartOrdersTab.entries.forEach { tab ->
                                    val label =
                                        if (tab == CartOrdersTab.Cart) "Cart (${cart.lines.sumOf { it.quantity }})" else "Orders"
                                    val click = {
                                        cartOrdersTab = tab
                                        if (tab == CartOrdersTab.Orders) ordersViewModel.load()
                                    }
                                    if (cartOrdersTab == tab) Button(
                                        onClick = click,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(label)
                                    } else OutlinedButton(
                                        onClick = click,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(label)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            if (cartOrdersTab == CartOrdersTab.Cart) CartScreen(
                                cart.lines,
                                cart.isBusy || orders.isBusy,
                                cartViewModel::changeQuantity,
                                {
                                    ordersViewModel.place(cart.lines) {
                                        cartViewModel.orderPlaced(); cartOrdersTab =
                                        CartOrdersTab.Orders
                                    }
                                }
                            ) else OrdersScreen(
                                orders.orders,
                                orders.isBusy,
                                ordersViewModel::cancel
                            )
                        }

                        ShopDestination.Profile -> ProfileScreen(session.username) {
                            navigate(
                                ShopDestination.More
                            )
                        }

                        ShopDestination.Settings -> SettingsScreen(
                            darkTheme, onDarkThemeChange, settings.mfaEnabled, settings.isBusy,
                            { enabled ->
                                settingsViewModel.requestChange(enabled) {
                                    destination = ShopDestination.MfaSettings
                                }
                            }
                        ) { navigate(ShopDestination.More) }

                        ShopDestination.MfaSettings -> MfaSettingsScreen(
                            settings.pendingMfaEnabled == true,
                            settings.code,
                            settingsViewModel::updateCode,
                            settings.isBusy,
                            {
                                settingsViewModel.verifyChange {
                                    destination = ShopDestination.Settings
                                }
                            }
                        ) { navigate(ShopDestination.Settings) }
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            snackbar = { data ->
                Snackbar(
                    data, containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            }
        )
    }
}

@Composable
private fun ShowAlert(text: String?, clear: () -> Unit, snackbar: SnackbarHostState) {
    LaunchedEffect(text) {
        if (text != null) {
            withTimeoutOrNull(10.seconds) {
                snackbar.showSnackbar(
                    text,
                    duration = SnackbarDuration.Indefinite
                )
            }
            clear()
        }
    }
}

@Composable
private fun ClearMessage(text: String?, clear: () -> Unit) {
    LaunchedEffect(text) {
        if (text != null) {
            delay(3.seconds)
            clear()
        }
    }
}
