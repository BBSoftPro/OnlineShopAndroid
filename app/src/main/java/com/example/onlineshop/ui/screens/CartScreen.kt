package com.example.onlineshop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.onlineshop.domain.model.CartLine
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
