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
@Composable
fun HomeScreen() = Unit

@Composable
fun CatalogScreen(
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
                            Text(product.price.toPlainString(), style = MaterialTheme.typography.titleMedium)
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

