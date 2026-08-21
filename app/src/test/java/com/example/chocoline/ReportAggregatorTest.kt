package com.example.chocoline.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ReportAggregatorTest {
    @Test
    fun agrupaVentasPorSaborYTendenciaDiaria() {
        val ventas = listOf(
            VentaDetalle(1, 1, "Maní", "Chocoteja", 350, 120, 1_000L),
            VentaDetalle(2, 1, "Maní", "Chocoteja", 350, 120, 2_000L),
            VentaDetalle(3, 2, "Fresa", "Helado", 200, 80, 86_400_000L + 3_000L),
        )
        val reporte = VentasCalculator.reportePeriodo(
            desde = "2026-01-01",
            hasta = "2026-01-31",
            ventas = ventas,
            insumos = listOf(
                Insumo(1, "Bolsas", 100, 1_000L, 1, TipoInsumo.FIJO, null),
            ),
        )
        assertEquals(3, reporte.totalVendidos)
        assertEquals(900L, reporte.ingresosCents)
        assertEquals(320L, reporte.costosVariablesCents)
        assertEquals(100L, reporte.costosFijosCents)
        assertEquals(480L, reporte.gananciaNetaCents)
        assertEquals("Maní", reporte.porSabor.first().saborNombre)
        assertEquals(2, reporte.porSabor.first().vendidos)
        assertEquals(2, reporte.tendencia.size)
    }
}
