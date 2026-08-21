package com.example.chocoline.ui.prepare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chocoline.data.repository.ChocoLineRepository
import com.example.chocoline.domain.Fechas
import com.example.chocoline.domain.Money
import com.example.chocoline.domain.Producto
import com.example.chocoline.domain.Sabor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrepareItem(
    val sabor: Sabor,
    val productoNombre: String,
    val stock: String,
    val precio: String,
)

data class PrepareUiState(
    val fecha: String = Fechas.hoy(),
    val items: List<PrepareItem> = emptyList(),
    val saved: Boolean = false,
    val error: String? = null,
)

private data class PrepareInputs(
    val stocks: Map<Long, String>,
    val precios: Map<Long, String>,
    val saved: Boolean,
    val error: String?,
)

class PrepareDayViewModel(
    private val repository: ChocoLineRepository,
) : ViewModel() {
    private val stocks = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val precios = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val saved = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    private val inputs = combine(stocks, precios, saved, error) { stockMap, precioMap, yaGuardado, errorMsg ->
        PrepareInputs(stockMap, precioMap, yaGuardado, errorMsg)
    }

    val state = combine(
        repository.saboresActivos,
        repository.productos,
        inputs,
    ) { sabores: List<Sabor>, productos: List<Producto>, input: PrepareInputs ->
        val nombres = productos.associate { it.id to it.nombre }
        PrepareUiState(
            items = sabores.map { sabor ->
                PrepareItem(
                    sabor = sabor,
                    productoNombre = nombres[sabor.productoId] ?: "",
                    stock = input.stocks[sabor.id] ?: "0",
                    precio = input.precios[sabor.id] ?: Money.centsToInput(sabor.precioVentaCents),
                )
            },
            saved = input.saved,
            error = input.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrepareUiState())

    init {
        viewModelScope.launch {
            val sugerido = repository.stockSugerido()
            stocks.update { current -> sugerido.mapValues { it.value.toString() } + current }
        }
    }

    fun onStock(saborId: Long, value: String) {
        stocks.update { it + (saborId to value.filter { ch -> ch.isDigit() }) }
    }

    fun onPrecio(saborId: Long, value: String) {
        precios.update { it + (saborId to value) }
    }

    fun guardar() {
        viewModelScope.launch {
            val current = state.value.items
            val stockMap = mutableMapOf<Long, Int>()
            val precioMap = mutableMapOf<Long, Long>()
            current.forEach { item ->
                val stock = item.stock.toIntOrNull()
                val precio = Money.parseSoles(item.precio)
                if (stock == null) {
                    error.value = "El stock de ${item.sabor.nombre} no es válido"
                    return@launch
                }
                if (precio == null) {
                    error.value = "El precio de ${item.sabor.nombre} no es válido"
                    return@launch
                }
                stockMap[item.sabor.id] = stock
                precioMap[item.sabor.id] = precio
            }
            repository.prepararDia(Fechas.hoy(), stockMap, precioMap)
            error.value = null
            saved.value = true
        }
    }
}
