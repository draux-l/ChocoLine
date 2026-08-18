package com.example.chocoline.ui.costs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chocoline.data.repository.ChocoLineRepository
import com.example.chocoline.domain.Insumo
import com.example.chocoline.domain.Money
import com.example.chocoline.domain.TipoInsumo
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CostsViewModel(
    private val repository: ChocoLineRepository,
) : ViewModel() {
    val insumos = repository.insumos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val productos = repository.productos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensajes = MutableSharedFlow<String>()
    val mensajes = _mensajes.asSharedFlow()

    fun aplicarCostos(productoId: Long, nombre: String) {
        viewModelScope.launch {
            val costo = repository.aplicarCostoUnitario(productoId)
            _mensajes.emit("Costo unitario de $nombre actualizado a ${Money.format(costo)}")
        }
    }

    fun eliminar(insumo: Insumo) {
        viewModelScope.launch { repository.eliminarInsumo(insumo) }
    }
}

data class InsumoFormState(
    val id: Long = 0,
    val nombre: String = "",
    val costo: String = "",
    val unidades: String = "1",
    val tipo: TipoInsumo = TipoInsumo.VARIABLE,
    val productoId: Long? = null,
    val fechaCompra: Long = 0L,
    val error: String? = null,
    val saved: Boolean = false,
    val cargado: Boolean = false,
)

class InsumoFormViewModel(
    private val repository: ChocoLineRepository,
    private val insumoId: Long,
) : ViewModel() {
    val productos = repository.productos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _state = MutableStateFlow(InsumoFormState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            if (insumoId > 0) {
                val insumo = repository.getInsumo(insumoId)
                if (insumo != null) {
                    _state.value = InsumoFormState(
                        id = insumo.id,
                        nombre = insumo.nombre,
                        costo = Money.centsToInput(insumo.costoTotalCents),
                        unidades = insumo.unidadesRinde.toString(),
                        tipo = insumo.tipo,
                        productoId = insumo.productoId,
                        fechaCompra = insumo.fechaCompra,
                        cargado = true,
                    )
                } else {
                    _state.update { it.copy(cargado = true, error = "No se encontró el insumo") }
                }
            } else {
                _state.update { it.copy(cargado = true) }
            }
        }
    }

    fun onNombre(value: String) = _state.update { it.copy(nombre = value, error = null) }
    fun onCosto(value: String) = _state.update { it.copy(costo = value, error = null) }
    fun onUnidades(value: String) = _state.update { it.copy(unidades = value.filter { ch -> ch.isDigit() }, error = null) }
    fun onTipo(tipo: TipoInsumo) = _state.update { it.copy(tipo = tipo) }
    fun onProducto(id: Long?) = _state.update { it.copy(productoId = id) }

    fun guardar() {
        val current = _state.value
        val nombre = current.nombre.trim()
        val costo = Money.parseSoles(current.costo)
        val unidades = current.unidades.toIntOrNull() ?: 0
        when {
            nombre.isEmpty() -> _state.update { it.copy(error = "Escribe el nombre del insumo") }
            costo == null -> _state.update { it.copy(error = "El costo total no es válido") }
            current.tipo == TipoInsumo.VARIABLE && unidades <= 0 ->
                _state.update { it.copy(error = "Indica cuántas unidades rinde este insumo") }
            else -> viewModelScope.launch {
                repository.guardarInsumo(
                    Insumo(
                        id = current.id,
                        nombre = nombre,
                        costoTotalCents = costo,
                        fechaCompra = if (current.id == 0L) System.currentTimeMillis() else current.fechaCompra,
                        unidadesRinde = if (current.tipo == TipoInsumo.FIJO) 1 else unidades,
                        tipo = current.tipo,
                        productoId = current.productoId,
                    ),
                )
                _state.update { it.copy(saved = true) }
            }
        }
    }
}
