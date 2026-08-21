package com.example.chocoline.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chocoline.data.repository.ChocoLineRepository
import com.example.chocoline.domain.Money
import com.example.chocoline.domain.Producto
import com.example.chocoline.domain.Sabor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SaborFormState(
    val id: Long = 0,
    val nombre: String = "",
    val productoId: Long? = null,
    val precio: String = "",
    val costo: String = "",
    val activo: Boolean = true,
    val error: String? = null,
    val saved: Boolean = false,
    val cargado: Boolean = false,
)

class SaborFormViewModel(
    private val repository: ChocoLineRepository,
    private val saborId: Long,
) : ViewModel() {
    val productos: StateFlow<List<Producto>> = repository.productos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _state = MutableStateFlow(SaborFormState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            if (saborId > 0) {
                val sabor = repository.getSabor(saborId)
                if (sabor != null) {
                    _state.value = SaborFormState(
                        id = sabor.id,
                        nombre = sabor.nombre,
                        productoId = sabor.productoId,
                        precio = Money.centsToInput(sabor.precioVentaCents),
                        costo = Money.centsToInput(sabor.costoUnitarioCents),
                        activo = sabor.activo,
                        cargado = true,
                    )
                } else {
                    _state.update { it.copy(cargado = true, error = "No se encontró el sabor") }
                }
            } else {
                _state.update { it.copy(cargado = true) }
            }
        }
    }

    fun onNombre(value: String) = _state.update { it.copy(nombre = value, error = null) }
    fun onProducto(id: Long) = _state.update { it.copy(productoId = id, error = null) }
    fun onPrecio(value: String) = _state.update { it.copy(precio = value, error = null) }
    fun onCosto(value: String) = _state.update { it.copy(costo = value, error = null) }

    fun guardar() {
        val current = _state.value
        val nombre = current.nombre.trim()
        val productoId = current.productoId
        val precio = Money.parseSoles(current.precio)
        val costo = Money.parseSoles(current.costo) ?: 0L
        when {
            nombre.isEmpty() -> _state.update { it.copy(error = "Escribe el nombre del sabor") }
            productoId == null -> _state.update { it.copy(error = "Elige un producto") }
            precio == null -> _state.update { it.copy(error = "El precio de venta no es válido") }
            else -> viewModelScope.launch {
                repository.guardarSabor(
                    Sabor(
                        id = current.id,
                        productoId = productoId,
                        nombre = nombre,
                        precioVentaCents = precio,
                        costoUnitarioCents = costo,
                        activo = current.activo,
                    ),
                )
                _state.update { it.copy(saved = true) }
            }
        }
    }
}
