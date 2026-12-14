package com.example.onlineshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.onlineshop.ui.theme.OnlineShopTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.math.BigDecimal
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkThemeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val darkTheme = darkThemeOverride ?: isSystemInDarkTheme()
            OnlineShopTheme(darkTheme = darkTheme) {
                ShopApp(darkTheme, onDarkThemeChange = { darkThemeOverride = it })
            }
        }
    }
}

@Composable
private fun ShopApp(darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    val api = remember { ShopApi() }
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf<String?>(null) }
    var refreshToken by remember { mutableStateOf<String?>(null) }
    var partialToken by remember { mutableStateOf<String?>(null) }
    var ticketId by remember { mutableStateOf<String?>(null) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) }
    var cartOrdersTab by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var alertMessage by remember { mutableStateOf<String?>(null) }
    var mfaEnabled by remember { mutableStateOf<Boolean?>(null) }
    var pendingMfaEnabled by remember { mutableStateOf<Boolean?>(null) }
    var settingsOtpTicket by remember { mutableStateOf<String?>(null) }
    var settingsOtp by remember { mutableStateOf("") }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var orders by remember { mutableStateOf<List<ShopOrder>>(emptyList()) }
    val cart = remember { mutableStateListOf<CartLine>() }
    val snackbarHostState = remember { SnackbarHostState() }

    fun saveCart(lines: List<CartLine>) {
        val current = token ?: return
        scope.launch {
            runCatching { api.replaceCart(current, lines) }
                .onFailure { alertMessage = it.message ?: "Could not save cart" }
        }
    }

    LaunchedEffect(token) {
        val current = token ?: return@LaunchedEffect
        runCatching { api.products(current) }.onSuccess { loadedProducts ->
            products = loadedProducts
            runCatching { api.cart(current) }.onSuccess { savedItems ->
                cart.clear()
                savedItems.forEach { (productId, quantity) ->
                    loadedProducts.firstOrNull { it.id == productId }
                        ?.let { cart.add(CartLine(it, quantity)) }
                }
            }.onFailure { alertMessage = it.message ?: "Could not load cart" }
        }.onFailure { alertMessage = it.message ?: "Could not load products" }
    }
    LaunchedEffect(token, tab, cartOrdersTab) {
        val current = token ?: return@LaunchedEffect
        if (tab == 3 && cartOrdersTab == 1) runCatching { api.orders(current) }.onSuccess {
            orders = it
        }
            .onFailure { alertMessage = it.message ?: "Could not load orders" }
    }
    LaunchedEffect(token, tab) {
        val current = token ?: return@LaunchedEffect
        if (tab == 6) runCatching { api.mfaStatus(current) }
            .onSuccess { mfaEnabled = it }
            .onFailure { alertMessage = it.message ?: "Could not load two-factor setting" }
    }

    LaunchedEffect(message) {
        if (message != null) {
            delay(3000.milliseconds)
            message = null
        }
    }

    LaunchedEffect(alertMessage) {
        val detail = alertMessage ?: return@LaunchedEffect
        withTimeoutOrNull(10_000.milliseconds) {
            snackbarHostState.showSnackbar(detail, duration = SnackbarDuration.Indefinite)
        }
        alertMessage = null
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(bottomBar = {
            if (token != null) {
                NavigationBar {
                    listOf("Home", "Products", "More").forEachIndexed { index, label ->
                        val selected = when (index) {
                            0 -> tab == 0
                            1 -> tab == 1
                            else -> tab == 2 || tab == 3 || tab == 4 || tab == 5 || tab == 6 || tab == 7
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { tab = index },
                            icon = { Text(listOf("⌂", "▦", "☰")[index]) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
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
                message?.let {
                    Text(it, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())

                when {
                    token == null && partialToken == null -> LoginScreen(
                        username,
                        { username = it },
                        password,
                        { password = it },
                        busy
                    ) {
                        if (username.isBlank() || password.isBlank()) {
                            alertMessage = "Enter your username and password"
                        } else scope.launch {
                            busy = true; message = null
                            runCatching {
                                api.login(
                                    username.trim(),
                                    password
                                )
                            }.onSuccess { result ->
                                if (result.requiresMfa) {
                                    partialToken = result.token
                                    runCatching { api.sendOtp(result.token) }.onSuccess {
                                        ticketId = it
                                    }
                                        .onFailure {
                                            alertMessage =
                                                it.message ?: "Could not send verification code"
                                        }
                                } else {
                                    token = result.token; refreshToken = result.refreshToken
                                }
                            }.onFailure { alertMessage = it.message ?: "Sign in failed" }
                            busy = false
                        }
                    }

                    token == null -> MfaScreen(otp, { otp = it }, busy, onVerify = {
                        val current = partialToken
                        val ticket = ticketId
                        if (current == null || ticket == null) alertMessage =
                            "Verification code is not ready"
                        else scope.launch {
                            busy = true; message = null
                            runCatching { api.completeMfa(current, ticket, otp.trim()) }
                                .onSuccess {
                                    token = it.token; refreshToken = it.refreshToken; partialToken =
                                    null; ticketId = null; otp = ""
                                }
                                .onFailure { alertMessage = it.message ?: "Verification failed" }
                            busy = false
                        }
                    }, onBack = { partialToken = null; ticketId = null; otp = ""; message = null })

                    else -> {
                        when (tab) {
                            0 -> HomeScreen()
                            1 -> CatalogScreen(
                                products = products,
                                cartCount = cart.sumOf { it.quantity },
                                onCart = { cartOrdersTab = 0; tab = 3 },
                                onRefresh = {
                                    scope.launch {
                                        busy = true; message = null
                                        runCatching { api.products(token!!) }.onSuccess {
                                            products = it
                                        }
                                            .onFailure {
                                                alertMessage =
                                                    it.message ?: "Could not load products"
                                            }
                                        busy = false
                                    }
                                }, onAdd = { product ->
                                    val index = cart.indexOfFirst { it.product.id == product.id }
                                    if (index < 0) cart.add(CartLine(product, 1))
                                    else if (cart[index].quantity < product.stock) cart[index] =
                                        cart[index].copy(quantity = cart[index].quantity + 1)
                                    saveCart(cart.toList())
                                    message = "${product.name} added to cart"
                                })

                            2 -> MoreScreen(
                                onCartOrders = { cartOrdersTab = 0; tab = 3 },
                                onProfile = { tab = 5 },
                                onSettings = { tab = 6 },
                                onLogout = {
                                    val currentRefresh = refreshToken
                                    if (currentRefresh != null) scope.launch {
                                        runCatching {
                                            api.logout(
                                                currentRefresh
                                            )
                                        }
                                    }
                                    token = null; refreshToken = null; partialToken = null
                                    cart.clear(); products = emptyList(); orders = emptyList()
                                    password = ""; tab = 0; message = null
                                    mfaEnabled = null; pendingMfaEnabled = null; settingsOtpTicket =
                                    null; settingsOtp = ""
                                }
                            )

                            3 -> {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "Cart (${cart.sumOf { it.quantity }})",
                                        "Orders"
                                    ).forEachIndexed { index, label ->
                                        if (cartOrdersTab == index) Button(onClick = {
                                            cartOrdersTab = index
                                        }, modifier = Modifier.weight(1f)) { Text(label) }
                                        else OutlinedButton(
                                            onClick = { cartOrdersTab = index },
                                            modifier = Modifier.weight(1f)
                                        ) { Text(label) }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                if (cartOrdersTab == 0) CartScreen(
                                    cart,
                                    busy,
                                    onChange = { id, change ->
                                        val index = cart.indexOfFirst { it.product.id == id }
                                        if (index >= 0) {
                                            val updated = cart[index].quantity + change
                                            if (updated <= 0) cart.removeAt(index)
                                            else if (updated <= cart[index].product.stock) cart[index] =
                                                cart[index].copy(quantity = updated)
                                            saveCart(cart.toList())
                                        }
                                    },
                                    onCheckout = {
                                        val lines = cart.toList()
                                        scope.launch {
                                            busy = true; message = null
                                            runCatching { api.createOrder(token!!, lines) }
                                                .onSuccess {
                                                    runCatching {
                                                        api.replaceCart(
                                                            token!!,
                                                            emptyList()
                                                        )
                                                    }
                                                    cart.clear(); cartOrdersTab = 1; message =
                                                    "Order placed successfully"
                                                }
                                                .onFailure {
                                                    alertMessage =
                                                        it.message ?: "Could not place order"
                                                }
                                            busy = false
                                        }
                                    }) else OrdersScreen(orders, busy, onCancel = { id ->
                                    scope.launch {
                                        busy = true; message = null
                                        runCatching {
                                            api.cancelOrder(
                                                token!!,
                                                id
                                            ); api.orders(token!!)
                                        }
                                            .onSuccess { orders = it; message = "Order cancelled" }
                                            .onFailure {
                                                alertMessage =
                                                    it.message ?: "Could not cancel order"
                                            }
                                        busy = false
                                    }
                                })
                            }

                            5 -> ProfileScreen(username, onBack = { tab = 2 })
                            6 -> SettingsScreen(
                                darkTheme = darkTheme,
                                onDarkThemeChange = onDarkThemeChange,
                                mfaEnabled = mfaEnabled,
                                busy = busy,
                                onMfaChange = { enable ->
                                    scope.launch {
                                        busy = true
                                        runCatching { api.sendOtp(token!!, "ProfileUpdate") }
                                            .onSuccess { ticket ->
                                                pendingMfaEnabled = enable
                                                settingsOtpTicket = ticket
                                                settingsOtp = ""
                                                tab = 7
                                            }
                                            .onFailure {
                                                alertMessage =
                                                    it.message ?: "Could not send verification code"
                                            }
                                        busy = false
                                    }
                                },
                                onBack = { tab = 2 }
                            )

                            7 -> MfaSettingsScreen(
                                enable = pendingMfaEnabled == true,
                                code = settingsOtp,
                                onCodeChange = { settingsOtp = it },
                                busy = busy,
                                onVerify = {
                                    val ticket = settingsOtpTicket
                                    val enable = pendingMfaEnabled
                                    if (ticket == null || enable == null) {
                                        alertMessage = "Verification session is not ready"
                                    } else scope.launch {
                                        busy = true
                                        runCatching {
                                            val verificationId =
                                                api.verifyOtp(token!!, ticket, settingsOtp.trim())
                                            api.setMfaStatus(token!!, enable, verificationId)
                                        }.onSuccess {
                                            mfaEnabled = it
                                            pendingMfaEnabled = null
                                            settingsOtpTicket = null
                                            settingsOtp = ""
                                            tab = 6
                                            message =
                                                if (it) "Two-factor authentication enabled" else "Two-factor authentication disabled"
                                        }.onFailure {
                                            alertMessage =
                                                it.message ?: "Could not change two-factor setting"
                                        }
                                        busy = false
                                    }
                                },
                                onBack = { tab = 6 }
                            )
                        }
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            snackbar = { data ->
                Snackbar(
                    data,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            }
        )
    }
}

@Composable
private fun HomeScreen() = Unit

@Composable
private fun MoreScreen(
    onCartOrders: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    Column {
        Text("More", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        ListItem(
            headlineContent = { Text("Cart & Orders") },
            modifier = Modifier.clickable(onClick = onCartOrders)
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Profile") },
            modifier = Modifier.clickable(onClick = onProfile)
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Settings") },
            modifier = Modifier.clickable(onClick = onSettings)
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Log out") },
            modifier = Modifier.clickable(onClick = onLogout)
        )
    }
}

@Composable
private fun ProfileScreen(username: String, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("‹ More") }
        Text("Profile", style = MaterialTheme.typography.titleLarge)
        Text("Username", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(username, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    mfaEnabled: Boolean?,
    busy: Boolean,
    onMfaChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("‹ More") }
        Text("Settings", style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Dark mode")
            Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
        }
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Two-factor authentication")
                Text(
                    "Require a verification code at sign in",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = mfaEnabled == true,
                onCheckedChange = onMfaChange,
                enabled = mfaEnabled != null && !busy
            )
        }
    }
}

@Composable
private fun MfaSettingsScreen(
    enable: Boolean,
    code: String,
    onCodeChange: (String) -> Unit,
    busy: Boolean,
    onVerify: () -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("‹ Settings") }
        Text(
            if (enable) "Enable two-factor authentication" else "Disable two-factor authentication",
            style = MaterialTheme.typography.titleLarge
        )
        Text("Enter the verification code to confirm this change.")
        OutlinedTextField(
            code,
            onCodeChange,
            label = { Text("Verification code") },
            singleLine = true
        )
        Button(onClick = onVerify, enabled = !busy && code.isNotBlank()) { Text("Confirm") }
    }
}

@Composable
private fun LoginScreen(
    user: String, onUser: (String) -> Unit, password: String,
    onPassword: (String) -> Unit, busy: Boolean, onLogin: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Sign in to shop", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            user,
            onUser,
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            password,
            onPassword,
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onLogin,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Sign in") }
    }
}

@Composable
private fun MfaScreen(
    code: String, onCode: (String) -> Unit, busy: Boolean,
    onVerify: () -> Unit, onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Verify your login", style = MaterialTheme.typography.titleLarge)
        Text("Enter the one-time code sent to your account.")
        OutlinedTextField(code, onCode, label = { Text("Verification code") }, singleLine = true)
        Button(onClick = onVerify, enabled = !busy && code.isNotBlank()) { Text("Verify") }
        TextButton(onClick = onBack) { Text("Back to sign in") }
    }
}

@Composable
private fun CatalogScreen(
    products: List<Product>,
    cartCount: Int,
    onCart: () -> Unit,
    onRefresh: () -> Unit,
    onAdd: (Product) -> Unit
) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Products", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onRefresh) { Text("Refresh") }
                Box {
                    IconButton(onClick = onCart) {
                        Text(
                            "🛒",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    if (cartCount > 0) Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            if (cartCount > 99) "99+" else cartCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
        if (products.isEmpty()) Text("No products available yet.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(products, key = { it.id }) { product ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            product.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "SKU ${product.sku} · ${product.stock} in stock",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(product.price, style = MaterialTheme.typography.titleMedium)
                            Button(
                                onClick = { onAdd(product) },
                                enabled = product.stock > 0
                            ) { Text("Add") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartScreen(
    cart: List<CartLine>,
    busy: Boolean,
    onChange: (Int, Int) -> Unit,
    onCheckout: () -> Unit
) {
    Column {
        Text("Your cart", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        if (cart.isEmpty()) Text("Your cart is empty. Add a product to begin.")
        else {
            cart.forEach { line ->
                ElevatedCard(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(line.product.name, fontWeight = FontWeight.SemiBold); Text(
                            line.product.price
                        )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onChange(line.product.id, -1) }) { Text("−") }
                            Text("${line.quantity}")
                            TextButton(onClick = { onChange(line.product.id, 1) }) { Text("+") }
                        }
                    }
                }
            }
            val total = cart.fold(BigDecimal.ZERO) { sum, line ->
                sum + BigDecimal(line.product.price) * BigDecimal(line.quantity)
            }
            Text("Total: $total", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onCheckout,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Place order") }
        }
    }
}

@Composable
private fun OrdersScreen(orders: List<ShopOrder>, busy: Boolean, onCancel: (Int) -> Unit) {
    Column {
        Text("My orders", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        if (orders.isEmpty()) Text("No orders yet.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(orders, key = { it.id }) { order ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("Order #${order.id}", fontWeight = FontWeight.SemiBold)
                        Text("${order.status} · ${order.total}")
                        Text(
                            order.date.take(10),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (order.status.equals("Pending", true)) {
                            TextButton(
                                onClick = { onCancel(order.id) },
                                enabled = !busy
                            ) { Text("Cancel order") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewScreen(content: @Composable () -> Unit) {
    OnlineShopTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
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
                content()
            }
        }
    }
}

@Preview(name = "Sign in", showBackground = true)
@Composable
private fun LoginScreenPreview() {
    PreviewScreen {
        LoginScreen("", {}, "", {}, false, {})
    }
}

@Preview(name = "Verification", showBackground = true)
@Composable
private fun MfaScreenPreview() {
    PreviewScreen {
        MfaScreen("", {}, false, {}, {})
    }
}

@Preview(name = "Home", showBackground = true)
@Composable
private fun HomeScreenPreview() {
    PreviewScreen { HomeScreen() }
}

@Preview(name = "More", showBackground = true)
@Composable
private fun MoreScreenPreview() {
    PreviewScreen {
        MoreScreen({}, {}, {}, {})
    }
}

@Preview(name = "Profile", showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    PreviewScreen {
        ProfileScreen("shop-user", {})
    }
}

@Preview(name = "Settings", showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    PreviewScreen {
        SettingsScreen(false, {}, false, false, {}, {})
    }
}

@Preview(name = "Products", showBackground = true)
@Composable
private fun CatalogScreenPreview() {
    PreviewScreen {
        CatalogScreen(
            listOf(
                Product(1, "Wireless headphones", "89.99", 12, "HEAD-01"),
                Product(2, "Coffee mug", "14.50", 8, "MUG-02")
            ),
            cartCount = 2,
            onCart = {},
            onRefresh = {},
            onAdd = {}
        )
    }
}

@Preview(name = "Cart", showBackground = true)
@Composable
private fun CartScreenPreview() {
    PreviewScreen {
        CartScreen(
            listOf(CartLine(Product(1, "Wireless headphones", "89.99", 12, "HEAD-01"), 2)),
            busy = false,
            onChange = { _, _ -> },
            onCheckout = {}
        )
    }
}

@Preview(name = "Orders", showBackground = true)
@Composable
private fun OrdersScreenPreview() {
    PreviewScreen {
        OrdersScreen(
            listOf(ShopOrder(42, "179.98", "Pending", "2026-12-10T10:00:00")),
            busy = false,
            onCancel = {}
        )
    }
}
