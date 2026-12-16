package com.example.onlineshop.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlineshop.domain.model.CartLine
import com.example.onlineshop.domain.model.Product
import com.example.onlineshop.domain.repository.CartRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartUiState(
    val lines: List<CartLine> = emptyList(),
    val isBusy: Boolean = false,
    val alert: String? = null,
    val message: String? = null
)

class CartViewModel(private val repository: CartRepository, private val session: SessionViewModel) :
    ViewModel() {
    private val state = MutableStateFlow(CartUiState())
    val uiState = state.asStateFlow()

    fun load(products: List<Product>) = runAction("Could not load cart") {
        val quantities = repository.cart(session.requireToken()).toMap()
        state.update {
            it.copy(lines = products.filter { product -> quantities.containsKey(product.id) }
                .map { product -> CartLine(product, quantities.getValue(product.id)) })
        }
    }

    fun add(product: Product) {
        val old = state.value.lines
        val existing = old.firstOrNull { it.product.id == product.id }
        if (product.stock < 1 || (existing != null && existing.quantity >= product.stock)) return
        val changed = if (existing == null) old + CartLine(product, 1)
        else old.map { if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it }
        save(changed, product.name + " added to cart")
    }

    fun changeQuantity(id: Int, delta: Int) {
        val old = state.value.lines
        val line = old.firstOrNull { it.product.id == id } ?: return
        val quantity = line.quantity + delta
        if (quantity > line.product.stock) return
        val changed = if (quantity < 1) old.filterNot { it.product.id == id }
        else old.map { if (it.product.id == id) it.copy(quantity = quantity) else it }
        save(changed)
    }

    private fun save(lines: List<CartLine>, message: String? = null) =
        runAction("Could not save cart") {
            repository.replaceCart(session.requireToken(), lines)
            state.update { it.copy(lines = lines, message = message) }
        }

    fun orderPlaced() {
        state.update { it.copy(lines = emptyList()) }
    }

    fun clear() {
        state.value = CartUiState()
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
