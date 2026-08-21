package com.example.chocoline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VentasCalculatorTest {
    @Test
    fun restantesNuncaEsNegativo() {
        assertEquals(6, VentasCalculator.restantes(20, 14))
        assertEquals(0, VentasCalculator.restantes(10, 10))
        assertEquals(0, VentasCalculator.restantes(5, 8))
    }

    @Test
    fun noSePuedeVenderSinStock() {
        assertTrue(VentasCalculator.puedeVender(stockInicial = 10, vendidos = 9))
        assertFalse(VentasCalculator.puedeVender(stockInicial = 10, vendidos = 10))
        assertFalse(VentasCalculator.puedeVender(stockInicial = 0, vendidos = 0))
    }

    @Test
    fun gananciaUsaPrecioMenosCostoPorUnidades() {
        val ganancia = VentasCalculator.ganancia(
            precioVentaCents = 350,
            costoUnitarioCents = 120,
            vendidos = 14,
        )
        assertEquals((350L - 120L) * 14, ganancia)
    }

    @Test
    fun deshacerVentaBajaElConteo() {
        val stock = 20
        val ventas = mutableListOf(350L, 350L, 350L)
        val antes = VentasCalculator.construirSaborDia(
            saborId = 1,
            productoId = 1,
            productoNombre = "Chocoteja",
            nombre = "Maní",
            precioVentaCents = 350,
            costoUnitarioCents = 120,
            stockInicial = stock,
            ventasDelSabor = ventas,
        )
        assertEquals(3, antes.vendidos)
        assertEquals(17, antes.restantes)

        ventas.removeLast()
        val despues = VentasCalculator.construirSaborDia(
            saborId = 1,
            productoId = 1,
            productoNombre = "Chocoteja",
            nombre = "Maní",
            precioVentaCents = 350,
            costoUnitarioCents = 120,
            stockInicial = stock,
            ventasDelSabor = ventas,
        )
        assertEquals(2, despues.vendidos)
        assertEquals(18, despues.restantes)
        assertEquals(700L, despues.ingresosCents)
    }

    @Test
    fun resumenDelDiaAgrupaPorProductoYRestaCostosFijos() {
        val maní = VentasCalculator.construirSaborDia(
            saborId = 1, productoId = 1, productoNombre = "Chocoteja", nombre = "Maní",
            precioVentaCents = 350, costoUnitarioCents = 100, stockInicial = 10,
            ventasDelSabor = listOf(350, 350),
        )
        val fresa = VentasCalculator.construirSaborDia(
            saborId = 2, productoId = 2, productoNombre = "Helado", nombre = "Fresa",
            precioVentaCents = 200, costoUnitarioCents = 80, stockInicial = 5,
            ventasDelSabor = listOf(200),
        )
        val resumen = VentasCalculator.resumenDia(
            fecha = "2026-08-18",
            jornadaId = 1,
            sabores = listOf(maní, fresa),
            costosFijosCents = 150,
        )
        assertEquals(3, resumen.totalVendidos)
        assertEquals(900L, resumen.ingresosCents)
        assertEquals(280L, resumen.costosVariablesCents)
        assertEquals(430L, resumen.costosTotalesCents)
        assertEquals(470L, resumen.gananciaNetaCents)
        assertEquals(2, resumen.porProducto.size)
    }

    @Test
    fun costoVariableSumaInsumosDelProducto() {
        val insumos = listOf(
            Insumo(1, "Cobertura", 2000, 0L, 10, TipoInsumo.VARIABLE, 1),
            Insumo(2, "Maní", 500, 0L, 10, TipoInsumo.VARIABLE, 1),
            Insumo(3, "Bolsas", 300, 0L, 1, TipoInsumo.FIJO, 1),
            Insumo(4, "Leche", 800, 0L, 8, TipoInsumo.VARIABLE, 2),
        )
        assertEquals(250L, VentasCalculator.costoVariableUnidad(insumos, productoId = 1))
        assertEquals(100L, VentasCalculator.costoVariableUnidad(insumos, productoId = 2))
    }
}
