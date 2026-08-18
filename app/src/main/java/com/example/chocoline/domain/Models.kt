package com.example.chocoline.domain

data class Producto(
    val id: Long,
    val nombre: String,
)

data class Sabor(
    val id: Long,
    val productoId: Long,
    val nombre: String,
    val precioVentaCents: Long,
    val costoUnitarioCents: Long,
    val activo: Boolean,
)

data class Jornada(
    val id: Long,
    val fecha: String,
)

enum class TipoInsumo {
    VARIABLE,
    FIJO,
}

data class Insumo(
    val id: Long,
    val nombre: String,
    val costoTotalCents: Long,
    val fechaCompra: Long,
    val unidadesRinde: Int,
    val tipo: TipoInsumo,
    val productoId: Long?,
) {
    val costoUnitarioEstimadoCents: Long
        get() = if (unidadesRinde > 0) costoTotalCents / unidadesRinde else 0L
}

data class SaborDia(
    val saborId: Long,
    val productoId: Long,
    val productoNombre: String,
    val nombre: String,
    val precioVentaCents: Long,
    val costoUnitarioCents: Long,
    val stockInicial: Int,
    val vendidos: Int,
    val ingresosCents: Long,
) {
    val restantes: Int get() = (stockInicial - vendidos).coerceAtLeast(0)
    val costosVariablesCents: Long get() = costoUnitarioCents * vendidos
    val gananciaCents: Long get() = ingresosCents - costosVariablesCents
    val agotado: Boolean get() = stockInicial > 0 && restantes == 0
    val stockBajo: Boolean get() = restantes in 1..2 && stockInicial > 0
}

data class ProductoResumen(
    val productoId: Long,
    val nombre: String,
    val vendidos: Int,
    val ingresosCents: Long,
    val costosVariablesCents: Long,
    val gananciaCents: Long,
)

data class ResumenDia(
    val fecha: String,
    val jornadaId: Long?,
    val preparada: Boolean,
    val sabores: List<SaborDia>,
    val costosFijosCents: Long,
) {
    val totalVendidos: Int get() = sabores.sumOf { it.vendidos }
    val ingresosCents: Long get() = sabores.sumOf { it.ingresosCents }
    val costosVariablesCents: Long get() = sabores.sumOf { it.costosVariablesCents }
    val costosTotalesCents: Long get() = costosVariablesCents + costosFijosCents
    val gananciaNetaCents: Long get() = ingresosCents - costosTotalesCents
    val porProducto: List<ProductoResumen>
        get() = sabores
            .groupBy { it.productoId to it.productoNombre }
            .map { (key, items) ->
                ProductoResumen(
                    productoId = key.first,
                    nombre = key.second,
                    vendidos = items.sumOf { it.vendidos },
                    ingresosCents = items.sumOf { it.ingresosCents },
                    costosVariablesCents = items.sumOf { it.costosVariablesCents },
                    gananciaCents = items.sumOf { it.gananciaCents },
                )
            }
            .sortedBy { it.productoId }
    val agotados: List<SaborDia> get() = sabores.filter { it.agotado }
    val sobrantes: List<SaborDia> get() = sabores.filter { it.restantes > 0 && it.stockInicial > 0 }
}

data class VentaDetalle(
    val id: Long,
    val saborId: Long,
    val saborNombre: String,
    val productoNombre: String,
    val precioCents: Long,
    val costoUnitarioCents: Long,
    val fechaHora: Long,
)

data class PuntoTendencia(
    val fecha: String,
    val ingresosCents: Long,
    val gananciaCents: Long,
    val vendidos: Int,
)

data class TotalSaborPeriodo(
    val saborId: Long,
    val saborNombre: String,
    val productoNombre: String,
    val vendidos: Int,
    val ingresosCents: Long,
    val gananciaCents: Long,
)

data class ReportePeriodo(
    val desde: String,
    val hasta: String,
    val ventas: List<VentaDetalle>,
    val insumos: List<Insumo>,
    val porSabor: List<TotalSaborPeriodo>,
    val tendencia: List<PuntoTendencia>,
) {
    val totalVendidos: Int get() = ventas.size
    val ingresosCents: Long get() = ventas.sumOf { it.precioCents }
    val costosVariablesCents: Long get() = ventas.sumOf { it.costoUnitarioCents }
    val costosFijosCents: Long
        get() = insumos.filter { it.tipo == TipoInsumo.FIJO }.sumOf { it.costoTotalCents }
    val costosTotalesCents: Long get() = costosVariablesCents + costosFijosCents
    val gananciaNetaCents: Long get() = ingresosCents - costosTotalesCents
}
