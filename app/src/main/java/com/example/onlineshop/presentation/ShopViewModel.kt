package com.example.onlineshop.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.onlineshop.domain.model.*
import com.example.onlineshop.domain.repository.ShopRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ShopViewModel(private val repository: ShopRepository) : ViewModel() {
    private val state = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = state.asStateFlow()
    private var token: String? = null
    private var refreshToken: String? = null
    private var partialToken: String? = null
    private var loginTicket: String? = null
    private var settingsTicket: String? = null

    fun updateUsername(value: String) = state.update { it.copy(username = value) }
    fun updateLoginCode(value: String) = state.update { it.copy(loginCode = value) }
    fun updateSettingsCode(value: String) = state.update { it.copy(settingsCode = value) }

    fun signIn(password: String) {
        val username = state.value.username.trim()
        if (username.isBlank() || password.isBlank()) return alert("Enter your username and password")
        action("Sign in failed") {
            val result = repository.login(username, password)
            if (result.requiresMfa) {
                partialToken = result.token
                loginTicket = repository.sendOtp(result.token)
                state.update { it.copy(requiresLoginMfa = true) }
            } else authenticate(result)
        }
    }

    fun verifyLoginCode() {
        val partial = partialToken ?: return alert("Verification code is not ready")
        val ticket = loginTicket ?: return alert("Verification code is not ready")
        action("Verification failed") {
            val session = repository.completeMfa(partial, ticket, state.value.loginCode.trim())
            partialToken = null
            loginTicket = null
            state.update { it.copy(loginCode = "") }
            authenticate(session)
        }
    }

    fun cancelLoginVerification() {
        partialToken = null
        loginTicket = null
        state.update { it.copy(requiresLoginMfa = false, loginCode = "", alertMessage = null) }
    }

    private suspend fun authenticate(session: LoginResult) {
        token = session.token
        refreshToken = session.refreshToken
        state.update { it.copy(isSignedIn = true, requiresLoginMfa = false, destination = ShopDestination.Home) }
        loadShop()
    }

    private suspend fun loadShop() {
        try {
            val products = repository.products(requireToken())
            val lines = repository.cart(requireToken()).mapNotNull { pair ->
                products.firstOrNull { it.id == pair.first }?.let { CartLine(it, pair.second) }
            }
            state.update { it.copy(products = products, cart = lines) }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { alert(e.message ?: "Could not load products and cart") }
    }

    fun refreshProducts() = action("Could not refresh products") {
        val products = repository.products(requireToken())
        val quantities = repository.cart(requireToken()).toMap()
        state.update { current ->
            current.copy(products = products, cart = products.filter { quantities.containsKey(it.id) }
                .map { CartLine(it, quantities.getValue(it.id)) })
        }
    }

    fun addToCart(product: Product) {
        val old = state.value.cart
        val existing = old.firstOrNull { it.product.id == product.id }
        if (product.stock < 1 || (existing != null && existing.quantity >= product.stock)) return
        val changed = if (existing == null) old + CartLine(product, 1)
            else old.map { if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it }
        action("Could not save cart") {
            repository.replaceCart(requireToken(), changed)
            state.update { it.copy(cart = changed, message = product.name + " added to cart") }
        }
    }

    fun changeCartQuantity(id: Int, delta: Int) {
        val old = state.value.cart
        val line = old.firstOrNull { it.product.id == id } ?: return
        val quantity = line.quantity + delta
        if (quantity > line.product.stock) return
        val changed = if (quantity < 1) old.filterNot { it.product.id == id }
            else old.map { if (it.product.id == id) it.copy(quantity = quantity) else it }
        action("Could not save cart") {
            repository.replaceCart(requireToken(), changed)
            state.update { it.copy(cart = changed) }
        }
    }

    fun placeOrder() {
        val lines = state.value.cart
        if (lines.isEmpty()) return
        action("Could not place order") {
            repository.createOrder(requireToken(), lines)
            state.update { it.copy(cart = emptyList(), cartOrdersTab = CartOrdersTab.Orders, message = "Order placed successfully") }
            try {
                repository.replaceCart(requireToken(), emptyList())
            } catch (e: Exception) {
                alert("Order was placed, but the saved cart could not be cleared")
            }
            try {
                state.update { it.copy(orders = repository.orders(requireToken())) }
            } catch (e: Exception) {
                alert("Order was placed, but the order list could not be refreshed")
            }
        }
    }
    fun navigate(destination: ShopDestination) {
        state.update { it.copy(destination = destination) }
        if (destination == ShopDestination.Settings) loadMfa()
        if (destination == ShopDestination.CartAndOrders && state.value.cartOrdersTab == CartOrdersTab.Orders) loadOrders()
    }

    fun selectCartOrdersTab(tab: CartOrdersTab) {
        state.update { it.copy(cartOrdersTab = tab) }
        if (tab == CartOrdersTab.Orders) loadOrders()
    }

    private fun loadOrders() = action("Could not load orders") {
        state.update { it.copy(orders = repository.orders(requireToken())) }
    }

    fun cancelOrder(id: Int) = action("Could not cancel order") {
        repository.cancelOrder(requireToken(), id)
        state.update { it.copy(orders = repository.orders(requireToken()), message = "Order cancelled") }
    }

    private fun loadMfa() = action("Could not load two-factor setting") {
        state.update { it.copy(mfaEnabled = repository.mfaStatus(requireToken())) }
    }

    fun requestMfaChange(enabled: Boolean) = action("Could not send verification code") {
        settingsTicket = repository.sendOtp(requireToken(), "ProfileUpdate")
        state.update { it.copy(pendingMfaEnabled = enabled, settingsCode = "", destination = ShopDestination.MfaSettings) }
    }

    fun verifyMfaChange() {
        val ticket = settingsTicket ?: return alert("Verification session is not ready")
        val enabled = state.value.pendingMfaEnabled ?: return alert("Verification session is not ready")
        action("Could not change two-factor setting") {
            val verification = repository.verifyOtp(requireToken(), ticket, state.value.settingsCode.trim())
            val result = repository.setMfaStatus(requireToken(), enabled, verification)
            settingsTicket = null
            state.update { it.copy(mfaEnabled = result, pendingMfaEnabled = null, settingsCode = "",
                destination = ShopDestination.Settings, message = if (result) "Two-factor authentication enabled" else "Two-factor authentication disabled") }
        }
    }

    fun logout() {
        refreshToken?.let { old -> viewModelScope.launch { runCatching { repository.logout(old) } } }
        token = null; refreshToken = null; partialToken = null; loginTicket = null; settingsTicket = null
        state.value = ShopUiState(username = state.value.username)
    }

    fun clearAlert() = state.update { it.copy(alertMessage = null) }
    fun clearMessage() = state.update { it.copy(message = null) }
    private fun requireToken() = token ?: error("Please sign in again")
    private fun alert(text: String) = state.update { it.copy(alertMessage = text) }

    private fun action(fallback: String, block: suspend () -> Unit) {
        if (state.value.isBusy) return
        viewModelScope.launch {
            state.update { it.copy(isBusy = true, alertMessage = null) }
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { alert(e.message ?: fallback) }
            finally { state.update { it.copy(isBusy = false) } }
        }
    }

    class Factory(private val repository: ShopRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ShopViewModel::class.java))
            return ShopViewModel(repository) as T
        }
    }
}
