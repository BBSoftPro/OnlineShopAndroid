package com.example.onlineshop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.onlineshop.domain.model.OrderStatus
import java.math.BigDecimal
import java.time.LocalDate
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.onlineshop.domain.model.ShopOrder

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
