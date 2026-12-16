package com.example.onlineshop.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlineshop.domain.model.LoginResult
import com.example.onlineshop.domain.repository.AuthenticationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionUiState(
    val username: String = "",
    val loginCode: String = "",
    val requiresMfa: Boolean = false,
    val isSignedIn: Boolean = false,
    val isBusy: Boolean = false,
    val alert: String? = null
)

class SessionViewModel(private val repository: AuthenticationRepository) : ViewModel() {
    private val state = MutableStateFlow(SessionUiState())
    val uiState = state.asStateFlow()
    private var token: String? = null
    private var refreshToken: String? = null
    private var partialToken: String? = null
    private var loginTicket: String? = null

    fun requireToken(): String = token ?: error("Please sign in again")
    fun updateUsername(value: String) = state.update { it.copy(username = value) }
    fun updateLoginCode(value: String) = state.update { it.copy(loginCode = value) }
    fun clearAlert() = state.update { it.copy(alert = null) }

    fun signIn(password: String) {
        val username = state.value.username.trim()
        if (username.isBlank() || password.isBlank()) {
            state.update { it.copy(alert = "Enter your username and password") }
            return
        }
        runAction("Sign in failed") {
            val result = repository.login(username, password)
            if (result.requiresMfa) {
                partialToken = result.token
                loginTicket = repository.sendLoginOtp(result.token)
                state.update { it.copy(requiresMfa = true) }
            } else authenticate(result)
        }
    }

    fun verifyLoginCode() {
        val partial = partialToken ?: return showNotReady()
        val ticket = loginTicket ?: return showNotReady()
        runAction("Verification failed") {
            val session = repository.completeMfa(partial, ticket, state.value.loginCode.trim())
            authenticate(session)
        }
    }

    private fun showNotReady() = state.update { it.copy(alert = "Verification code is not ready") }

    fun cancelLoginVerification() {
        partialToken = null
        loginTicket = null
        state.update { it.copy(requiresMfa = false, loginCode = "", alert = null) }
    }

    private fun authenticate(result: LoginResult) {
        token = result.token
        refreshToken = result.refreshToken
        partialToken = null
        loginTicket = null
        state.update { it.copy(isSignedIn = true, requiresMfa = false, loginCode = "") }
    }

    fun logout() {
        refreshToken?.let { old -> viewModelScope.launch { runCatching { repository.logout(old) } } }
        token = null
        refreshToken = null
        partialToken = null
        loginTicket = null
        state.value = SessionUiState(username = state.value.username)
    }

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
