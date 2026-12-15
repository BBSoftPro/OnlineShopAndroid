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
fun CartScreen(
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
                            line.product.price.toPlainString()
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
                sum + line.product.price.multiply(BigDecimal(line.quantity))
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
fun OrdersScreen(orders: List<ShopOrder>, busy: Boolean, onCancel: (Int) -> Unit) {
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
                        Text("${order.status.value} · ${order.total.toPlainString()}")
                        Text(
                            order.date.toString(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (order.status.canBeCancelled()) {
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

