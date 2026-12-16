package com.example.onlineshop.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.domain.model.Product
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

@Preview(name = "Cart", showBackground = true)
@Composable
fun CartScreenPreview() {
    PreviewScreen {
        CartScreen(
            listOf(
                CartLine(
                    Product(1, "Wireless headphones", BigDecimal("89.99"), 12, "HEAD-01"),
                    2
                )
            ),
            busy = false,
            onChange = { _, _ -> },
            onCheckout = {}
        )
    }
}
