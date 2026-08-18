package com.example.chocoline.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chocoline.data.repository.ChocoLineRepository
import com.example.chocoline.domain.Producto
import com.example.chocoline.domain.Sabor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val repository: ChocoLineRepository,
) : ViewModel() {
    val sabores: StateFlow<List<Sabor>> = repository.sabores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val productos: StateFlow<List<Producto>> = repository.productos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleActivo(sabor: Sabor) {
        viewModelScope.launch {
            if (sabor.activo) repository.desactivarSabor(sabor.id) else repository.reactivarSabor(sabor.id)
        }
    }
}
