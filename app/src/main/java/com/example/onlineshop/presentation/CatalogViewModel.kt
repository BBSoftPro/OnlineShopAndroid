package com.example.onlineshop.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlineshop.domain.model.Product
import com.example.onlineshop.domain.repository.CatalogRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val isBusy: Boolean = false,
    val alert: String? = null
)

class CatalogViewModel(
    private val repository: CatalogRepository,
    private val session: SessionViewModel
) : ViewModel() {
    private val state = MutableStateFlow(CatalogUiState())
    val uiState = state.asStateFlow()

    fun load(onLoaded: (List<Product>) -> Unit) {
        if (state.value.isBusy) return
        state.update { it.copy(isBusy = true, alert = null) }
        viewModelScope.launch {
            try {
                val products = repository.products(session.requireToken())
                state.update { it.copy(products = products) }
                onLoaded(products)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.update { it.copy(alert = e.message ?: "Could not refresh products") }
            } finally {
                state.update { it.copy(isBusy = false) }
            }
        }
    }

    fun clear() {
        state.value = CatalogUiState()
    }

    fun clearAlert() = state.update { it.copy(alert = null) }
}
