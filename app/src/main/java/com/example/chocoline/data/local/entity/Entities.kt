package com.example.chocoline.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
)

@Entity(
    tableName = "sabores",
    indices = [Index("productoId")],
)
data class SaborEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productoId: Long,
    val nombre: String,
    val precioVentaCents: Long,
    val costoUnitarioCents: Long,
    val activo: Boolean = true,
)

@Entity(
    tableName = "jornadas",
    indices = [Index(value = ["fecha"], unique = true)],
)
data class JornadaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: String,
)

@Entity(
    tableName = "stock_dia",
    indices = [Index(value = ["jornadaId", "saborId"], unique = true)],
)
data class StockDiaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jornadaId: Long,
    val saborId: Long,
    val stockInicial: Int,
)

@Entity(
    tableName = "ventas",
    indices = [Index("jornadaId"), Index("saborId")],
)
data class VentaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val jornadaId: Long,
    val saborId: Long,
    val precioCents: Long,
    val fechaHora: Long,
)

@Entity(
    tableName = "insumos",
    indices = [Index("productoId")],
)
data class InsumoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val costoTotalCents: Long,
    val fechaCompra: Long,
    val unidadesRinde: Int,
    val tipo: String,
    val productoId: Long?,
)
