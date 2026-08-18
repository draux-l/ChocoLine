package com.example.chocoline.data.repository

import com.example.chocoline.data.local.ChocoLineDatabase
import com.example.chocoline.data.local.entity.JornadaEntity
import com.example.chocoline.data.local.entity.ProductoEntity
import com.example.chocoline.data.local.entity.SaborEntity
import com.example.chocoline.data.local.entity.StockDiaEntity
import com.example.chocoline.data.local.entity.VentaEntity
import com.example.chocoline.domain.Fechas
import com.example.chocoline.domain.Insumo
import com.example.chocoline.domain.Producto
import com.example.chocoline.domain.ReportePeriodo
import com.example.chocoline.domain.ResumenDia
import com.example.chocoline.domain.Sabor
import com.example.chocoline.domain.TipoInsumo
import com.example.chocoline.domain.TipoPeriodo
import com.example.chocoline.domain.VentasCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@OptIn(ExperimentalCoroutinesApi::class)
class ChocoLineRepository(
    private val db: ChocoLineDatabase,
) {
    private val productoDao = db.productoDao()
    private val saborDao = db.saborDao()
    private val jornadaDao = db.jornadaDao()
    private val stockDao = db.stockDiaDao()
    private val ventaDao = db.ventaDao()
    private val insumoDao = db.insumoDao()
    private val seedMutex = Mutex()

    val productos: Flow<List<Producto>> = productoDao.observeAll().map { list -> list.map { it.toDomain() } }
    val saboresActivos: Flow<List<Sabor>> = saborDao.observeActivos().map { list -> list.map { it.toDomain() } }
    val sabores: Flow<List<Sabor>> = saborDao.observeAll().map { list -> list.map { it.toDomain() } }
    val insumos: Flow<List<Insumo>> = insumoDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun seedIfEmpty() {
        seedMutex.withLock {
            if (productoDao.count() > 0) return
            val chocotejaId = productoDao.insert(ProductoEntity(nombre = "Chocoteja"))
            val heladoId = productoDao.insert(ProductoEntity(nombre = "Helado"))
            val gelatinaId = productoDao.insert(ProductoEntity(nombre = "Gelatina"))
            saborDao.insertAll(
                listOf(
                    SaborEntity(productoId = chocotejaId, nombre = "Maní", precioVentaCents = 350, costoUnitarioCents = 120),
                    SaborEntity(productoId = chocotejaId, nombre = "Coco", precioVentaCents = 350, costoUnitarioCents = 120),
                    SaborEntity(productoId = chocotejaId, nombre = "Higo", precioVentaCents = 400, costoUnitarioCents = 150),
                    SaborEntity(productoId = chocotejaId, nombre = "Cereza", precioVentaCents = 400, costoUnitarioCents = 150),
                    SaborEntity(productoId = heladoId, nombre = "Fresa", precioVentaCents = 200, costoUnitarioCents = 80),
                    SaborEntity(productoId = heladoId, nombre = "Chocolate", precioVentaCents = 200, costoUnitarioCents = 80),
                    SaborEntity(productoId = heladoId, nombre = "Vainilla", precioVentaCents = 200, costoUnitarioCents = 80),
                    SaborEntity(productoId = gelatinaId, nombre = "Limón", precioVentaCents = 150, costoUnitarioCents = 50),
                    SaborEntity(productoId = gelatinaId, nombre = "Fresa", precioVentaCents = 150, costoUnitarioCents = 50),
                    SaborEntity(productoId = gelatinaId, nombre = "Naranja", precioVentaCents = 150, costoUnitarioCents = 50),
                    SaborEntity(productoId = gelatinaId, nombre = "Tutti frutti", precioVentaCents = 150, costoUnitarioCents = 50),
                ),
            )
        }
    }

    suspend fun getSabor(id: Long): Sabor? = saborDao.getById(id)?.toDomain()

    suspend fun guardarSabor(sabor: Sabor): Long {
        val entity = SaborEntity(
            id = sabor.id,
            productoId = sabor.productoId,
            nombre = sabor.nombre.trim(),
            precioVentaCents = sabor.precioVentaCents,
            costoUnitarioCents = sabor.costoUnitarioCents,
            activo = sabor.activo,
        )
        return if (sabor.id == 0L) {
            saborDao.insert(entity)
        } else {
            saborDao.update(entity)
            sabor.id
        }
    }

    suspend fun desactivarSabor(id: Long) {
        val current = saborDao.getById(id) ?: return
        saborDao.update(current.copy(activo = false))
    }

    suspend fun reactivarSabor(id: Long) {
        val current = saborDao.getById(id) ?: return
        saborDao.update(current.copy(activo = true))
    }

    fun observeResumenHoy(): Flow<ResumenDia> = observeResumen(Fechas.hoy())

    fun observeResumen(fecha: String): Flow<ResumenDia> {
        return combine(
            jornadaDao.observeByFecha(fecha),
            saborDao.observeActivos(),
            productoDao.observeAll(),
            insumoDao.observeAll(),
        ) { jornada, sabores, productos, insumos ->
            Triple(jornada, sabores to productos, insumos)
        }.flatMapLatest { (jornada, catalog, insumos) ->
            val (sabores, productos) = catalog
            if (jornada == null) {
                flowOf(resumenSinJornada(fecha, sabores, productos, insumos.map { it.toDomain() }))
            } else {
                combine(
                    stockDao.observeByJornada(jornada.id),
                    ventaDao.observeByJornada(jornada.id),
                ) { stocks, ventas ->
                    construirResumen(
                        fecha = fecha,
                        jornadaId = jornada.id,
                        sabores = sabores,
                        productos = productos,
                        stocks = stocks.associate { it.saborId to it.stockInicial },
                        ventasPorSabor = ventas.groupBy { it.saborId },
                        insumos = insumos.map { it.toDomain() },
                    )
                }
            }
        }
    }

    suspend fun stockSugerido(): Map<Long, Int> {
        val ultima = jornadaDao.getUltima() ?: return emptyMap()
        return stockDao.getByJornada(ultima.id).associate { it.saborId to it.stockInicial }
    }

    suspend fun prepararDia(fecha: String, stocks: Map<Long, Int>, precios: Map<Long, Long>) {
        precios.forEach { (saborId, precio) ->
            val current = saborDao.getById(saborId) ?: return@forEach
            if (current.precioVentaCents != precio) {
                saborDao.update(current.copy(precioVentaCents = precio))
            }
        }
        val existing = jornadaDao.getByFecha(fecha)
        val jornadaId = existing?.id ?: jornadaDao.insert(JornadaEntity(fecha = fecha)).let { inserted ->
            if (inserted == -1L) jornadaDao.getByFecha(fecha)!!.id else inserted
        }
        val rows = stocks.map { (saborId, cantidad) ->
            StockDiaEntity(jornadaId = jornadaId, saborId = saborId, stockInicial = cantidad.coerceAtLeast(0))
        }
        stockDao.upsertAll(rows)
    }

    suspend fun registrarVenta(saborId: Long): Result<Unit> {
        val sabor = saborDao.getById(saborId) ?: return Result.failure(IllegalStateException("El sabor no existe"))
        if (!sabor.activo) return Result.failure(IllegalStateException("El sabor está desactivado"))
        val fecha = Fechas.hoy()
        val jornada = jornadaDao.getByFecha(fecha)
            ?: return Result.failure(IllegalStateException("Primero prepara el día para cargar el stock"))
        val stock = stockDao.getByJornada(jornada.id).firstOrNull { it.saborId == saborId }?.stockInicial ?: 0
        val vendidos = ventaDao.countDeSabor(jornada.id, saborId)
        if (!VentasCalculator.puedeVender(stock, vendidos)) {
            return Result.failure(IllegalStateException("Ya no queda stock de ${sabor.nombre}"))
        }
        ventaDao.insert(
            VentaEntity(
                jornadaId = jornada.id,
                saborId = saborId,
                precioCents = sabor.precioVentaCents,
                fechaHora = System.currentTimeMillis(),
            ),
        )
        return Result.success(Unit)
    }

    suspend fun deshacerVenta(saborId: Long): Result<Unit> {
        val jornada = jornadaDao.getByFecha(Fechas.hoy())
            ?: return Result.failure(IllegalStateException("No hay ventas para deshacer"))
        val ultima = ventaDao.ultimaDeSabor(jornada.id, saborId)
            ?: return Result.failure(IllegalStateException("No hay una venta reciente de este sabor"))
        ventaDao.delete(ultima)
        return Result.success(Unit)
    }

    suspend fun guardarInsumo(insumo: Insumo): Long {
        val entity = insumo.toEntity()
        return if (insumo.id == 0L) insumoDao.insert(entity) else {
            insumoDao.update(entity)
            insumo.id
        }
    }

    suspend fun getInsumo(id: Long): Insumo? = insumoDao.getById(id)?.toDomain()

    suspend fun eliminarInsumo(insumo: Insumo) {
        insumoDao.delete(insumo.toEntity())
    }

    suspend fun aplicarCostoUnitario(productoId: Long): Long {
        val costo = VentasCalculator.costoVariableUnidad(insumoDao.getAll().map { it.toDomain() }, productoId)
        saborDao.updateCostoByProducto(productoId, costo)
        return costo
    }

    suspend fun reporte(tipo: TipoPeriodo, fechaRef: String = Fechas.hoy()): ReportePeriodo {
        val (desde, hastaExclusivo) = when (tipo) {
            TipoPeriodo.DIA -> fechaRef to Fechas.sumarDias(fechaRef, 1)
            TipoPeriodo.SEMANA -> {
                val inicio = Fechas.inicioSemana(fechaRef)
                inicio to Fechas.sumarDias(inicio, 7)
            }
            TipoPeriodo.MES -> {
                val inicio = Fechas.inicioMes(fechaRef)
                val cal = java.util.Calendar.getInstance()
                cal.time = Fechas.parse(inicio)!!
                cal.add(java.util.Calendar.MONTH, 1)
                inicio to Fechas.formatear(cal.time)
            }
        }
        val ventas = ventaDao.getEntre(Fechas.inicioMillis(desde), Fechas.inicioMillis(hastaExclusivo))
        val insumosRango = insumoDao.getEntre(Fechas.inicioMillis(desde), Fechas.inicioMillis(hastaExclusivo))
        val productos = productoDao.getAll().associateBy { it.id }
        val saboresById = saborDao.getAll().associateBy { it.id }

        val detalles = ventas.map { venta ->
            val sabor = saboresById[venta.saborId]
            val productoNombre = sabor?.let { productos[it.productoId]?.nombre } ?: "Producto"
            venta.toDetalle(
                saborNombre = sabor?.nombre ?: "Sabor",
                productoNombre = productoNombre,
                costoUnitarioCents = sabor?.costoUnitarioCents ?: 0L,
            )
        }
        return VentasCalculator.reportePeriodo(
            desde = desde,
            hasta = Fechas.sumarDias(hastaExclusivo, -1),
            ventas = detalles,
            insumos = insumosRango.map { it.toDomain() },
        )
    }

    private fun resumenSinJornada(
        fecha: String,
        sabores: List<SaborEntity>,
        productos: List<ProductoEntity>,
        insumos: List<Insumo>,
    ): ResumenDia {
        val productoNombres = productos.associate { it.id to it.nombre }
        val saborDias = sabores.map { sabor ->
            VentasCalculator.construirSaborDia(
                saborId = sabor.id,
                productoId = sabor.productoId,
                productoNombre = productoNombres[sabor.productoId] ?: "",
                nombre = sabor.nombre,
                precioVentaCents = sabor.precioVentaCents,
                costoUnitarioCents = sabor.costoUnitarioCents,
                stockInicial = 0,
                ventasDelSabor = emptyList(),
            )
        }
        return VentasCalculator.resumenDia(
            fecha = fecha,
            jornadaId = null,
            sabores = saborDias,
            costosFijosCents = costosFijosDelDia(fecha, insumos),
        )
    }

    private fun construirResumen(
        fecha: String,
        jornadaId: Long,
        sabores: List<SaborEntity>,
        productos: List<ProductoEntity>,
        stocks: Map<Long, Int>,
        ventasPorSabor: Map<Long, List<VentaEntity>>,
        insumos: List<Insumo>,
    ): ResumenDia {
        val productoNombres = productos.associate { it.id to it.nombre }
        val saborDias = sabores.map { sabor ->
            VentasCalculator.construirSaborDia(
                saborId = sabor.id,
                productoId = sabor.productoId,
                productoNombre = productoNombres[sabor.productoId] ?: "",
                nombre = sabor.nombre,
                precioVentaCents = sabor.precioVentaCents,
                costoUnitarioCents = sabor.costoUnitarioCents,
                stockInicial = stocks[sabor.id] ?: 0,
                ventasDelSabor = ventasPorSabor[sabor.id].orEmpty().map { it.precioCents },
            )
        }
        return VentasCalculator.resumenDia(
            fecha = fecha,
            jornadaId = jornadaId,
            sabores = saborDias,
            costosFijosCents = costosFijosDelDia(fecha, insumos),
        )
    }

    private fun costosFijosDelDia(fecha: String, insumos: List<Insumo>): Long {
        val desde = Fechas.inicioMillis(fecha)
        val hasta = Fechas.finExclusivoMillis(fecha)
        return insumos
            .filter { it.tipo == TipoInsumo.FIJO && it.fechaCompra in desde until hasta }
            .sumOf { it.costoTotalCents }
    }
}
