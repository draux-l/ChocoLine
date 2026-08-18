package com.example.chocoline.ui.costs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chocoline.domain.Fechas
import com.example.chocoline.domain.Insumo
import com.example.chocoline.domain.Money
import com.example.chocoline.domain.TipoInsumo
import com.example.chocoline.ui.appViewModel
import com.example.chocoline.ui.components.SectionCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CostsScreen(
    onBack: () -> Unit,
    onNuevo: () -> Unit,
    viewModel: CostsViewModel = appViewModel { CostsViewModel(it) },
) {
    val insumos by viewModel.insumos.collectAsStateWithLifecycle()
    val productos by viewModel.productos.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val nombres = productos.associate { it.id to it.nombre }

    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { snackbar.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Costos e insumos") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevo) {
                Icon(Icons.Rounded.Add, contentDescription = "Registrar compra")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Registra una compra (cobertura, maní, gelatinas, bolsas…) y, si es un insumo por unidad, aplícalo al producto para recalcular el costo unitario.")
            }
            if (productos.isNotEmpty()) {
                item {
                    SectionCard {
                        Text("Aplicar costo unitario", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            productos.forEach { producto ->
                                FilledTonalButton(onClick = { viewModel.aplicarCostos(producto.id, producto.nombre) }) {
                                    Text(producto.nombre)
                                }
                            }
                        }
                    }
                }
            }
            items(insumos, key = { it.id }) { insumo ->
                InsumoRow(
                    insumo = insumo,
                    productoNombre = insumo.productoId?.let { nombres[it] },
                    onDelete = { viewModel.eliminar(insumo) },
                )
            }
        }
    }
}

@Composable
private fun InsumoRow(insumo: Insumo, productoNombre: String?, onDelete: () -> Unit) {
    SectionCard {
        Text(insumo.nombre, fontWeight = FontWeight.SemiBold)
        Text(
            "${if (insumo.tipo == TipoInsumo.VARIABLE) "Variable" else "Fijo / operativo"} · ${Money.format(insumo.costoTotalCents)}",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            "Compra ${Fechas.formatearFechaHora(insumo.fechaCompra)}" +
                (productoNombre?.let { " · $it" } ?: "") +
                if (insumo.tipo == TipoInsumo.VARIABLE) " · rinde ${insumo.unidadesRinde} · ${Money.format(insumo.costoUnitarioEstimadoCents)} c/u" else "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDelete) { Text("Eliminar") }
        }
    }
}
