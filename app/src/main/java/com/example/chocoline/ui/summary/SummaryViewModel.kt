package com.example.chocoline.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chocoline.data.repository.ChocoLineRepository
import com.example.chocoline.domain.ResumenDia
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SummaryViewModel(
    repository: ChocoLineRepository,
) : ViewModel() {
    val resumen: StateFlow<ResumenDia?> = repository.observeResumenHoy()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
