package com.example.chocoline.ui.sales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chocoline.data.repository.ChocoLineRepository
import com.example.chocoline.domain.Producto
import com.example.chocoline.domain.ResumenDia
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SalesViewModel(
    private val repository: ChocoLineRepository,
) : ViewModel() {
    val resumen: StateFlow<ResumenDia?> = repository.observeResumenHoy()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val productos: StateFlow<List<Producto>> = repository.productos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensajes = MutableSharedFlow<String>()
    val mensajes = _mensajes.asSharedFlow()

    fun vender(saborId: Long) {
        viewModelScope.launch {
            repository.registrarVenta(saborId).onFailure { error ->
                _mensajes.emit(error.message ?: "No se pudo registrar la venta")
            }
        }
    }

    fun deshacer(saborId: Long) {
        viewModelScope.launch {
            repository.deshacerVenta(saborId).onFailure { error ->
                _mensajes.emit(error.message ?: "No se pudo deshacer")
            }
        }
    }
}
