package com.example.onlineshop.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.onlineshop.domain.model.Product
import java.math.BigDecimal

@Composable
fun HomeScreen() = Unit

@Composable
fun CatalogScreen(
    products: List<Product>,
    cartCount: Int,
    onCart: () -> Unit,
    onRefresh: () -> Unit,
    onAdd: (Product) -> Unit,
    isRefreshing: Boolean = false
) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Products", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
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
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { if (!isRefreshing) onRefresh() },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (products.isEmpty()) item { Text("No products available yet.") }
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
                                Text(
                                    product.price.toPlainString(),
                                    style = MaterialTheme.typography.titleMedium
                                )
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
}

@Preview(name = "Home", showBackground = true)
@Composable
fun HomeScreenPreview() {
    PreviewScreen { HomeScreen() }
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

@Preview(name = "Products refreshing", showBackground = true)
@Composable
fun CatalogRefreshingPreview() {
    PreviewScreen {
        CatalogScreen(
            products = listOf(
                Product(
                    1,
                    "Wireless headphones",
                    BigDecimal("89.99"),
                    12,
                    "HEAD-01"
                )
            ),
            cartCount = 2,
            onCart = {},
            onRefresh = {},
            onAdd = {},
            isRefreshing = true
        )
    }
}
