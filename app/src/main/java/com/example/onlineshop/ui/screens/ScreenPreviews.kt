package com.example.onlineshop.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.onlineshop.domain.model.*
import com.example.onlineshop.ui.theme.OnlineShopTheme
import java.math.BigDecimal
import java.time.LocalDate
@Composable
fun PreviewScreen(content: @Composable () -> Unit) {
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
fun LoginScreenPreview() {
    PreviewScreen {
        LoginScreen("", {}, "", {}, false, {})
    }
}

@Preview(name = "Verification", showBackground = true)
@Composable
fun MfaScreenPreview() {
    PreviewScreen {
        MfaScreen("", {}, false, {}, {})
    }
}

@Preview(name = "Home", showBackground = true)
@Composable
fun HomeScreenPreview() {
    PreviewScreen { HomeScreen() }
}

@Preview(name = "More", showBackground = true)
@Composable
fun MoreScreenPreview() {
    PreviewScreen {
        MoreScreen({}, {}, {}, {})
    }
}

@Preview(name = "Profile", showBackground = true)
@Composable
fun ProfileScreenPreview() {
    PreviewScreen {
        ProfileScreen("shop-user", {})
    }
}

@Preview(name = "Settings", showBackground = true)
@Composable
fun SettingsScreenPreview() {
    PreviewScreen {
        SettingsScreen(false, {}, false, false, {}, {})
    }
}

@Preview(name = "Products", showBackground = true)
@Composable
fun CatalogScreenPreview() {
    PreviewScreen {
        CatalogScreen(
            listOf(
                Product(1, "Wireless headphones", BigDecimal("89.99"), 12, "HEAD-01"),
                Product(2, "Coffee mug", BigDecimal("14.50"), 8, "MUG-02")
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
fun CartScreenPreview() {
    PreviewScreen {
        CartScreen(
            listOf(CartLine(Product(1, "Wireless headphones", BigDecimal("89.99"), 12, "HEAD-01"), 2)),
            busy = false,
            onChange = { _, _ -> },
            onCheckout = {}
        )
    }
}

@Preview(name = "Orders", showBackground = true)
@Composable
fun OrdersScreenPreview() {
    PreviewScreen {
        OrdersScreen(
            listOf(ShopOrder(42, BigDecimal("179.98"), OrderStatus("Pending"), LocalDate.parse("2026-12-10"))),
            busy = false,
            onCancel = {}
        )
    }
}
