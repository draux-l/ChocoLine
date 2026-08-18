package com.example.chocoline.domain

object VentasCalculator {
    fun puedeVender(stockInicial: Int, vendidos: Int): Boolean = vendidos < stockInicial

    fun restantes(stockInicial: Int, vendidos: Int): Int = (stockInicial - vendidos).coerceAtLeast(0)

    fun ganancia(precioVentaCents: Long, costoUnitarioCents: Long, vendidos: Int): Long =
        (precioVentaCents - costoUnitarioCents) * vendidos

    fun construirSaborDia(
        saborId: Long,
        productoId: Long,
        productoNombre: String,
        nombre: String,
        precioVentaCents: Long,
        costoUnitarioCents: Long,
        stockInicial: Int,
        ventasDelSabor: List<Long>,
    ): SaborDia {
        return SaborDia(
            saborId = saborId,
            productoId = productoId,
            productoNombre = productoNombre,
            nombre = nombre,
            precioVentaCents = precioVentaCents,
            costoUnitarioCents = costoUnitarioCents,
            stockInicial = stockInicial,
            vendidos = ventasDelSabor.size,
            ingresosCents = ventasDelSabor.sum(),
        )
    }

    fun resumenDia(
        fecha: String,
        jornadaId: Long?,
        sabores: List<SaborDia>,
        costosFijosCents: Long,
    ): ResumenDia = ResumenDia(
        fecha = fecha,
        jornadaId = jornadaId,
        preparada = jornadaId != null,
        sabores = sabores,
        costosFijosCents = costosFijosCents,
    )

    fun costoVariableUnidad(insumos: List<Insumo>, productoId: Long): Long {
        return insumos
            .filter { it.productoId == productoId && it.tipo == TipoInsumo.VARIABLE && it.unidadesRinde > 0 }
            .sumOf { it.costoTotalCents / it.unidadesRinde }
    }

    fun reportePeriodo(
        desde: String,
        hasta: String,
        ventas: List<VentaDetalle>,
        insumos: List<Insumo>,
    ): ReportePeriodo {
        val porSabor = ventas
            .groupBy { Triple(it.saborId, it.saborNombre, it.productoNombre) }
            .map { (key, items) ->
                TotalSaborPeriodo(
                    saborId = key.first,
                    saborNombre = key.second,
                    productoNombre = key.third,
                    vendidos = items.size,
                    ingresosCents = items.sumOf { it.precioCents },
                    gananciaCents = items.sumOf { it.precioCents - it.costoUnitarioCents },
                )
            }
            .sortedByDescending { it.vendidos }

        val tendencia = ventas
            .groupBy { Fechas.formatear(java.util.Date(it.fechaHora)) }
            .map { (fecha, items) ->
                PuntoTendencia(
                    fecha = fecha,
                    ingresosCents = items.sumOf { it.precioCents },
                    gananciaCents = items.sumOf { it.precioCents - it.costoUnitarioCents },
                    vendidos = items.size,
                )
            }
            .sortedBy { it.fecha }

        return ReportePeriodo(
            desde = desde,
            hasta = hasta,
            ventas = ventas.sortedBy { it.fechaHora },
            insumos = insumos,
            porSabor = porSabor,
            tendencia = tendencia,
        )
    }
}
