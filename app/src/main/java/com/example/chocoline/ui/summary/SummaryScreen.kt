package com.example.chocoline.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chocoline.domain.Fechas
import com.example.chocoline.domain.Money
import com.example.chocoline.ui.appViewModel
import com.example.chocoline.ui.components.SectionCard
import com.example.chocoline.ui.components.StockBadge
import com.example.chocoline.ui.components.SummaryMetric
import com.example.chocoline.ui.theme.AlertaStock
import com.example.chocoline.ui.theme.CostoTerracota
import com.example.chocoline.ui.theme.GananciaVerde

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    viewModel: SummaryViewModel = appViewModel { SummaryViewModel(it) },
) {
    val resumen by viewModel.resumen.collectAsStateWithLifecycle()
    val data = resumen

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resumen del día") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        if (data == null) {
            Column(Modifier.padding(padding).padding(16.dp)) { Text("Cargando…") }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(Fechas.mostrarLarga(data.fecha), style = MaterialTheme.typography.titleMedium)
            }
            item {
                SectionCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        SummaryMetric("Vendidos", "${data.totalVendidos} und.")
                        SummaryMetric("Ingresos", Money.format(data.ingresosCents))
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        SummaryMetric("Costos", Money.format(data.costosTotalesCents), CostoTerracota)
                        SummaryMetric("Ganancia", Money.format(data.gananciaNetaCents), GananciaVerde)
                    }
                }
            }
            item {
                Text("Por producto", style = MaterialTheme.typography.titleMedium)
            }
            items(data.porProducto, key = { it.productoId }) { producto ->
                SectionCard {
                    Text(producto.nombre, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("${producto.vendidos} vendidos · ${Money.format(producto.ingresosCents)} · ganancia ${Money.format(producto.gananciaCents)}")
                }
            }
            item { Text("Por sabor", style = MaterialTheme.typography.titleMedium) }
            items(data.sabores, key = { it.saborId }) { sabor ->
                SectionCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(sabor.nombre, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${sabor.stockInicial} preparadas, ${sabor.vendidos} vendidas, ${sabor.restantes} quedan",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                "Ganancia ${Money.format(sabor.gananciaCents)}",
                                color = GananciaVerde,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        StockBadge(sabor.restantes, sabor.agotado, sabor.stockBajo)
                    }
                }
            }
            if (data.agotados.isNotEmpty()) {
                item {
                    Text("Se agotaron", color = AlertaStock, fontWeight = FontWeight.Bold)
                    Text(data.agotados.joinToString { it.nombre })
                }
            }
        }
    }
}
