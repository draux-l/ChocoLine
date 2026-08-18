package com.example.chocoline.ui.sales

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chocoline.domain.Fechas
import com.example.chocoline.domain.Money
import com.example.chocoline.domain.SaborDia
import com.example.chocoline.ui.appViewModel
import com.example.chocoline.ui.components.CounterButtons
import com.example.chocoline.ui.components.SectionCard
import com.example.chocoline.ui.components.StockBadge
import com.example.chocoline.ui.components.productColor
import com.example.chocoline.ui.theme.GananciaVerde

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(
    onPrepararDia: () -> Unit,
    viewModel: SalesViewModel = appViewModel { SalesViewModel(it) },
) {
    val resumen by viewModel.resumen.collectAsStateWithLifecycle()
    val productos by viewModel.productos.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var productoId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(productos) {
        if (productoId == null) productoId = productos.firstOrNull()?.id
    }
    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { snackbar.showSnackbar(it) }
    }

    val sabores = resumen?.sabores.orEmpty().filter { productoId == null || it.productoId == productoId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Vender")
                        Text(
                            Fechas.mostrarLarga(resumen?.fecha ?: Fechas.hoy()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (resumen?.preparada == false) {
                item {
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Prepara el día", fontWeight = FontWeight.Bold)
                                Text("Carga cuántas unidades preparaste para vender hoy.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onPrepararDia, modifier = Modifier.fillMaxWidth()) {
                            Text("Preparar el día")
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    productos.forEach { producto ->
                        FilterChip(
                            selected = productoId == producto.id,
                            onClick = { productoId = producto.id },
                            label = { Text(producto.nombre) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = productColor(producto.nombre),
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                }
            }
            if (sabores.isEmpty()) {
                item { Text("Aún no hay sabores en el catálogo. Agrégalos desde Más → Catálogo.") }
            }
            items(sabores, key = { it.saborId }) { sabor ->
                SaborVentaCard(
                    sabor = sabor,
                    onPlus = { viewModel.vender(sabor.saborId) },
                    onMinus = { viewModel.deshacer(sabor.saborId) },
                )
            }
        }
    }
}

@Composable
private fun SaborVentaCard(
    sabor: SaborDia,
    onPlus: () -> Unit,
    onMinus: () -> Unit,
) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.Icecream,
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(productColor(sabor.productoNombre).copy(alpha = 0.18f))
                    .padding(8.dp),
                tint = productColor(sabor.productoNombre),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(sabor.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${sabor.productoNombre} · ${Money.format(sabor.precioVentaCents)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StockBadge(sabor.restantes, sabor.agotado, sabor.stockBajo)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("${sabor.vendidos} vendidos", fontWeight = FontWeight.SemiBold, color = GananciaVerde)
                Text("de ${sabor.stockInicial} preparados", style = MaterialTheme.typography.bodyMedium)
            }
            CounterButtons(
                onMinus = onMinus,
                onPlus = onPlus,
                plusEnabled = sabor.restantes > 0,
                minusEnabled = sabor.vendidos > 0,
            )
        }
    }
}
