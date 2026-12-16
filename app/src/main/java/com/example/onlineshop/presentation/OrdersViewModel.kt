package com.example.onlineshop.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.domain.model.ShopOrder
import com.example.onlineshop.domain.repository.CartRepository
import com.example.onlineshop.domain.repository.OrdersRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrdersUiState(
    val orders: List<ShopOrder> = emptyList(),
    val isBusy: Boolean = false,
    val alert: String? = null,
    val message: String? = null
)

class OrdersViewModel(
    private val repository: OrdersRepository,
    private val cartRepository: CartRepository,
    private val session: SessionViewModel
) : ViewModel() {
    private val state = MutableStateFlow(OrdersUiState())
    val uiState = state.asStateFlow()

    fun load() = runAction("Could not load orders") {
        state.update { it.copy(orders = repository.orders(session.requireToken())) }
    }

    fun cancel(id: Int) = runAction("Could not cancel order") {
        repository.cancelOrder(session.requireToken(), id)
        state.update {
            it.copy(
                orders = repository.orders(session.requireToken()),
                message = "Order cancelled"
            )
        }
    }

    fun place(lines: List<CartLine>, onPlaced: () -> Unit) {
        if (lines.isEmpty()) return
        runAction("Could not place order") {
            val token = session.requireToken()
            repository.createOrder(token, lines)
            onPlaced()
            state.update { it.copy(message = "Order placed successfully") }
            try {
                cartRepository.replaceCart(token, emptyList())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(alert = "Order was placed, but the saved cart could not be cleared") }
            }
            try {
                state.update { it.copy(orders = repository.orders(token)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(alert = "Order was placed, but the order list could not be refreshed") }
            }
        }
    }

    fun clear() {
        state.value = OrdersUiState()
    }

    fun clearAlert() = state.update { it.copy(alert = null) }
    fun clearMessage() = state.update { it.copy(message = null) }

    private fun runAction(fallback: String, block: suspend () -> Unit) {
        if (state.value.isBusy) return
        viewModelScope.launch {
            state.update { it.copy(isBusy = true, alert = null) }
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(alert = e.message ?: fallback) }
            } finally {
                state.update { it.copy(isBusy = false) }
            }
        }
    }
}
