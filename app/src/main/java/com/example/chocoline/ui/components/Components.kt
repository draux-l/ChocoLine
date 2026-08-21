package com.example.chocoline.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chocoline.domain.Money
import com.example.chocoline.ui.theme.AlertaStock
import com.example.chocoline.ui.theme.Chocolate
import com.example.chocoline.ui.theme.Durazno
import com.example.chocoline.ui.theme.Fresa
import com.example.chocoline.ui.theme.GananciaVerde

@Composable
fun productColor(nombre: String): Color = when {
    nombre.contains("chocoteja", ignoreCase = true) -> Chocolate
    nombre.contains("helado", ignoreCase = true) -> Fresa
    else -> Durazno
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = { Column(Modifier.padding(16.dp), content = content) },
    )
}

@Composable
fun MoneyText(cents: Long, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onBackground) {
    Text(
        text = Money.format(cents),
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        color = color,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
fun SummaryMetric(label: String, value: String, color: Color = MaterialTheme.colorScheme.onBackground) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CounterButtons(
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    plusEnabled: Boolean,
    minusEnabled: Boolean,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        FilledIconButton(
            onClick = onMinus,
            enabled = minusEnabled,
            modifier = Modifier.size(56.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Restar una venta")
        }
        FilledIconButton(
            onClick = onPlus,
            enabled = plusEnabled,
            modifier = Modifier.size(64.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            ),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Sumar una venta", modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun StockBadge(restantes: Int, agotado: Boolean, stockBajo: Boolean) {
    val color = when {
        agotado -> AlertaStock
        stockBajo -> Durazno
        else -> GananciaVerde
    }
    val text = when {
        agotado -> "Agotado"
        else -> "Quedan $restantes"
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
