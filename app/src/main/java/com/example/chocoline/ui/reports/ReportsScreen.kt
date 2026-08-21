package com.example.chocoline.ui.reports

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chocoline.domain.Money
import com.example.chocoline.domain.TipoPeriodo
import com.example.chocoline.ui.components.SectionCard
import com.example.chocoline.ui.components.SimpleBarChart
import com.example.chocoline.ui.components.SimpleLineChart
import com.example.chocoline.ui.components.SummaryMetric
import com.example.chocoline.ui.rememberRepository
import com.example.chocoline.ui.theme.GananciaVerde
import com.example.chocoline.ui.viewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val repository = rememberRepository()
    val viewModel: ReportsViewModel = viewModel(
        factory = viewModelFactory { ReportsViewModel(application, repository) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { snackbar.showSnackbar(it) }
    }
    LaunchedEffect(Unit) {
        viewModel.shareUri.collect { uri ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Exportar reporte"))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportes") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val reporte = state.reporte
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PeriodChip("Día", TipoPeriodo.DIA, state.tipo, viewModel::recargar)
                    PeriodChip("Semana", TipoPeriodo.SEMANA, state.tipo, viewModel::recargar)
                    PeriodChip("Mes", TipoPeriodo.MES, state.tipo, viewModel::recargar)
                }
            }
            if (state.cargando) {
                item { Text("Cargando reporte…") }
            }
            state.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
            if (reporte != null) {
                item {
                    Text("${reporte.desde} a ${reporte.hasta}", style = MaterialTheme.typography.titleMedium)
                }
                item {
                    SectionCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            SummaryMetric("Vendidos", "${reporte.totalVendidos}")
                            SummaryMetric("Ingresos", Money.format(reporte.ingresosCents))
                            SummaryMetric("Ganancia", Money.format(reporte.gananciaNetaCents), GananciaVerde)
                        }
                    }
                }
                item {
                    SectionCard {
                        Text("Ventas por sabor", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        SimpleBarChart(values = reporte.porSabor.map { it.vendidos.toFloat() })
                    }
                }
                item {
                    SectionCard {
                        Text("Tendencia de ganancia", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        SimpleLineChart(values = reporte.tendencia.map { it.gananciaCents.toFloat().coerceAtLeast(0f) })
                    }
                }
                items(reporte.porSabor, key = { it.saborId }) { item ->
                    SectionCard {
                        Text("${item.productoNombre} · ${item.saborNombre}", fontWeight = FontWeight.SemiBold)
                        Text("${item.vendidos} vendidos · ${Money.format(item.ingresosCents)} · ganancia ${Money.format(item.gananciaCents)}")
                    }
                }
                item {
                    Button(onClick = viewModel::exportar, modifier = Modifier.fillMaxWidth()) {
                        Text("Exportar a Excel")
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodChip(
    label: String,
    tipo: TipoPeriodo,
    selected: TipoPeriodo,
    onSelect: (TipoPeriodo) -> Unit,
) {
    FilterChip(
        selected = selected == tipo,
        onClick = { onSelect(tipo) },
        label = { Text(label) },
    )
}
