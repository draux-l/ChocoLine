package com.example.chocoline.ui.reports

import android.app.Application
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.chocoline.data.repository.ChocoLineRepository
import com.example.chocoline.domain.Fechas
import com.example.chocoline.domain.ReportePeriodo
import com.example.chocoline.domain.TipoPeriodo
import com.example.chocoline.export.XlsxExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class ReportsUiState(
    val tipo: TipoPeriodo = TipoPeriodo.DIA,
    val reporte: ReportePeriodo? = null,
    val cargando: Boolean = true,
    val error: String? = null,
)

class ReportsViewModel(
    application: Application,
    private val repository: ChocoLineRepository,
) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(ReportsUiState())
    val state = _state.asStateFlow()

    private val _shareUri = MutableSharedFlow<android.net.Uri>()
    val shareUri = _shareUri.asSharedFlow()

    private val _mensajes = MutableSharedFlow<String>()
    val mensajes = _mensajes.asSharedFlow()

    init {
        recargar(TipoPeriodo.DIA)
    }

    fun recargar(tipo: TipoPeriodo) {
        viewModelScope.launch {
            _state.value = ReportsUiState(tipo = tipo, cargando = true)
            runCatching { repository.reporte(tipo) }
                .onSuccess { reporte ->
                    _state.value = ReportsUiState(tipo = tipo, reporte = reporte, cargando = false)
                }
                .onFailure { error ->
                    _state.value = ReportsUiState(tipo = tipo, cargando = false, error = error.message)
                }
        }
    }

    fun exportar() {
        val reporte = _state.value.reporte ?: return
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val dir = File(getApplication<Application>().cacheDir, "reports").apply { mkdirs() }
                    val file = File(dir, "reporte_chocoline_${reporte.desde}_${reporte.hasta}.xlsx")
                    file.outputStream().use { XlsxExporter.write(reporte, it) }
                    FileProvider.getUriForFile(
                        getApplication(),
                        "${getApplication<Application>().packageName}.fileprovider",
                        file,
                    )
                }
            }.onSuccess { uri ->
                _shareUri.emit(uri)
            }.onFailure {
                _mensajes.emit("No se pudo exportar el Excel")
            }
        }
    }
}
