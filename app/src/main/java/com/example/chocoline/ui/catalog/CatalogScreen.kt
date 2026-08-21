package com.example.chocoline.ui.catalog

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chocoline.domain.Money
import com.example.chocoline.domain.Sabor
import com.example.chocoline.ui.appViewModel
import com.example.chocoline.ui.components.SectionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    onBack: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Long) -> Unit,
    viewModel: CatalogViewModel = appViewModel { CatalogViewModel(it) },
) {
    val sabores by viewModel.sabores.collectAsStateWithLifecycle()
    val productos by viewModel.productos.collectAsStateWithLifecycle()
    val nombres = productos.associate { it.id to it.nombre }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevo) {
                Icon(Icons.Rounded.Add, contentDescription = "Agregar sabor")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Agrega o quita sabores según la temporada. Quitar uno lo oculta, pero no borra las ventas anteriores.")
            }
            items(sabores, key = { it.id }) { sabor ->
                SaborRow(
                    sabor = sabor,
                    productoNombre = nombres[sabor.productoId] ?: "",
                    onEditar = { onEditar(sabor.id) },
                    onToggle = { viewModel.toggleActivo(sabor) },
                )
            }
        }
    }
}

@Composable
private fun SaborRow(
    sabor: Sabor,
    productoNombre: String,
    onEditar: () -> Unit,
    onToggle: () -> Unit,
) {
    SectionCard {
        Text("$productoNombre · ${sabor.nombre}", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Venta ${Money.format(sabor.precioVentaCents)} · Costo ${Money.format(sabor.costoUnitarioCents)}",
            style = MaterialTheme.typography.bodyMedium,
        )
        if (!sabor.activo) {
            Text("Oculto del mostrador", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = onEditar) { Text("Editar") }
            TextButton(onClick = onToggle) {
                Text(if (sabor.activo) "Quitar" else "Reactivar")
            }
        }
    }
}
