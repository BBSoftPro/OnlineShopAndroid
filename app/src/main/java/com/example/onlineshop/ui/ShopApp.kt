package com.example.onlineshop.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.presentation.CartOrdersTab
import com.example.onlineshop.presentation.ShopDestination
import com.example.onlineshop.presentation.ShopViewModel
import com.example.onlineshop.ui.screens.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

@Composable
fun ShopApp(viewModel: ShopViewModel, darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var password by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.alertMessage) {
        val text = state.alertMessage ?: return@LaunchedEffect
        withTimeoutOrNull(10.seconds) {
            snackbar.showSnackbar(text, duration = SnackbarDuration.Indefinite)
        }
        viewModel.clearAlert()
    }
    LaunchedEffect(state.message) {
        if (state.message != null) {
            delay(3.seconds)
            viewModel.clearMessage()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (state.isSignedIn) {
                    NavigationBar {
                        val tabs = listOf(
                            Triple("\u2302", "Home", ShopDestination.Home),
                            Triple("\u25A6", "Products", ShopDestination.Products),
                            Triple("\u2630", "More", ShopDestination.More)
                        )
                        tabs.forEach { (icon, label, destination) ->
                            NavigationBarItem(
                                selected = state.destination == destination ||
                                    (destination == ShopDestination.More && state.destination !in listOf(
                                        ShopDestination.Home, ShopDestination.Products
                                    )),
                                onClick = { viewModel.navigate(destination) },
                                icon = { Text(icon) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(20.dp))
                Text("Online Shop", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Browse, choose, and order", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))
                state.message?.let {
                    Text(it, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                }
                if (state.isBusy) LinearProgressIndicator(Modifier.fillMaxWidth())

                when {
                    !state.isSignedIn && !state.requiresLoginMfa -> LoginScreen(
                        state.username, viewModel::updateUsername, password,
                        { password = it }, state.isBusy,
                        { viewModel.signIn(password); password = "" }
                    )
                    !state.isSignedIn -> MfaScreen(
                        state.loginCode, viewModel::updateLoginCode, state.isBusy,
                        viewModel::verifyLoginCode, viewModel::cancelLoginVerification
                    )
                    else -> when (state.destination) {
                        ShopDestination.Home -> HomeScreen()
                        ShopDestination.Products -> CatalogScreen(
                            state.products,
                            state.cart.sumOf { it.quantity },
                            { viewModel.navigate(ShopDestination.CartAndOrders) },
                            viewModel::refreshProducts,
                            viewModel::addToCart
                        )
                        ShopDestination.More -> MoreScreen(
                            { viewModel.navigate(ShopDestination.CartAndOrders) },
                            { viewModel.navigate(ShopDestination.Profile) },
                            { viewModel.navigate(ShopDestination.Settings) },
                            viewModel::logout
                        )
                        ShopDestination.CartAndOrders -> {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CartOrdersTab.entries.forEach { tab ->
                                    val label = if (tab == CartOrdersTab.Cart) {
                                        "Cart (" + state.cart.sumOf { it.quantity } + ")"
                                    } else "Orders"
                                    if (state.cartOrdersTab == tab) Button(
                                        onClick = { viewModel.selectCartOrdersTab(tab) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text(label) }
                                    else OutlinedButton(
                                        onClick = { viewModel.selectCartOrdersTab(tab) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text(label) }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            if (state.cartOrdersTab == CartOrdersTab.Cart) CartScreen(
                                state.cart, state.isBusy, viewModel::changeCartQuantity, viewModel::placeOrder
                            ) else OrdersScreen(state.orders, state.isBusy, viewModel::cancelOrder)
                        }
                        ShopDestination.Profile -> ProfileScreen(state.username) {
                            viewModel.navigate(ShopDestination.More)
                        }
                        ShopDestination.Settings -> SettingsScreen(
                            darkTheme, onDarkThemeChange, state.mfaEnabled, state.isBusy,
                            viewModel::requestMfaChange
                        ) { viewModel.navigate(ShopDestination.More) }
                        ShopDestination.MfaSettings -> MfaSettingsScreen(
                            state.pendingMfaEnabled == true, state.settingsCode, viewModel::updateSettingsCode,
                            state.isBusy, viewModel::verifyMfaChange
                        ) { viewModel.navigate(ShopDestination.Settings) }
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            snackbar = { data ->
                Snackbar(data, containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError)
            }
        )
    }
}
