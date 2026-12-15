package com.example.onlineshop.domain.model

import java.math.BigDecimal
import java.time.LocalDate

@JvmInline
value class OrderStatus(val value: String) {
    fun canBeCancelled(): Boolean = value.equals("Pending", ignoreCase = true)
}

data class ShopOrder(
    val id: Int,
    val total: BigDecimal,
    val status: OrderStatus,
    val date: LocalDate
)