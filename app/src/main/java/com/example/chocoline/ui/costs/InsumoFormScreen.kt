package com.example.chocoline.ui.costs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chocoline.domain.TipoInsumo
import com.example.chocoline.ui.rememberRepository
import com.example.chocoline.ui.viewModelFactory

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InsumoFormScreen(
    insumoId: Long,
    onBack: () -> Unit,
) {
    val repository = rememberRepository()
    val viewModel: InsumoFormViewModel = viewModel(
        key = "insumo-form-$insumoId",
        factory = viewModelFactory { InsumoFormViewModel(repository, insumoId) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val productos by viewModel.productos.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar insumo") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.nombre,
                onValueChange = viewModel::onNombre,
                label = { Text("Nombre") },
                placeholder = { Text("Ej. Cobertura bitter 1 kg") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = state.costo,
                onValueChange = viewModel::onCosto,
                label = { Text("Costo total (S/)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            Text("Tipo")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.tipo == TipoInsumo.VARIABLE,
                    onClick = { viewModel.onTipo(TipoInsumo.VARIABLE) },
                    label = { Text("Variable (por unidad)") },
                )
                FilterChip(
                    selected = state.tipo == TipoInsumo.FIJO,
                    onClick = { viewModel.onTipo(TipoInsumo.FIJO) },
                    label = { Text("Fijo / operativo") },
                )
            }
            if (state.tipo == TipoInsumo.VARIABLE) {
                OutlinedTextField(
                    value = state.unidades,
                    onValueChange = viewModel::onUnidades,
                    label = { Text("Unidades que rinde") },
                    supportingText = { Text("Con esta compra, ¿cuántas chocotejas/helados/gelatinas produces?") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
            Text("Asociar a producto (opcional)")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.productoId == null,
                    onClick = { viewModel.onProducto(null) },
                    label = { Text("Ninguno") },
                )
                productos.forEach { producto ->
                    FilterChip(
                        selected = state.productoId == producto.id,
                        onClick = { viewModel.onProducto(producto.id) },
                        label = { Text(producto.nombre) },
                    )
                }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(8.dp))
            Button(onClick = viewModel::guardar, modifier = Modifier.fillMaxWidth()) {
                Text("Guardar compra")
            }
        }
    }
}
