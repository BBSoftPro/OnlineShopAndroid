package com.example.onlineshop.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlineshop.domain.repository.AccountRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val mfaEnabled: Boolean? = null,
    val pendingMfaEnabled: Boolean? = null,
    val code: String = "",
    val isBusy: Boolean = false,
    val alert: String? = null,
    val message: String? = null
)

class SettingsViewModel(
    private val repository: AccountRepository,
    private val session: SessionViewModel
) : ViewModel() {
    private val state = MutableStateFlow(SettingsUiState())
    val uiState = state.asStateFlow()
    private var ticket: String? = null

    fun load() = runAction("Could not load two-factor setting") {
        state.update { it.copy(mfaEnabled = repository.mfaStatus(session.requireToken())) }
    }

    fun requestChange(enabled: Boolean, onRequested: () -> Unit) =
        runAction("Could not send verification code") {
            ticket = repository.sendSettingsOtp(session.requireToken())
            state.update { it.copy(pendingMfaEnabled = enabled, code = "") }
            onRequested()
        }

    fun updateCode(value: String) = state.update { it.copy(code = value) }

    fun verifyChange(onVerified: () -> Unit) {
        val currentTicket = ticket
        val enabled = state.value.pendingMfaEnabled
        if (currentTicket == null || enabled == null) {
            state.update { it.copy(alert = "Verification session is not ready") }
            return
        }
        runAction("Could not change two-factor setting") {
            val token = session.requireToken()
            val verification =
                repository.verifySettingsOtp(token, currentTicket, state.value.code.trim())
            val result = repository.setMfaStatus(token, enabled, verification)
            ticket = null
            state.update {
                it.copy(
                    mfaEnabled = result, pendingMfaEnabled = null, code = "",
                    message = if (result) "Two-factor authentication enabled" else "Two-factor authentication disabled"
                )
            }
            onVerified()
        }
    }

    fun clear() {
        ticket = null; state.value = SettingsUiState()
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
