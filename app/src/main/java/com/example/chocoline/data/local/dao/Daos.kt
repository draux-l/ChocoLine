package com.example.chocoline.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.chocoline.data.local.entity.InsumoEntity
import com.example.chocoline.data.local.entity.JornadaEntity
import com.example.chocoline.data.local.entity.ProductoEntity
import com.example.chocoline.data.local.entity.SaborEntity
import com.example.chocoline.data.local.entity.StockDiaEntity
import com.example.chocoline.data.local.entity.VentaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Query("SELECT * FROM productos ORDER BY id")
    fun observeAll(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos ORDER BY id")
    suspend fun getAll(): List<ProductoEntity>

    @Query("SELECT COUNT(*) FROM productos")
    suspend fun count(): Int

    @Insert
    suspend fun insert(producto: ProductoEntity): Long

    @Insert
    suspend fun insertAll(productos: List<ProductoEntity>): List<Long>
}

@Dao
interface SaborDao {
    @Query("SELECT * FROM sabores WHERE activo = 1 ORDER BY productoId, nombre")
    fun observeActivos(): Flow<List<SaborEntity>>

    @Query("SELECT * FROM sabores ORDER BY productoId, nombre")
    fun observeAll(): Flow<List<SaborEntity>>

    @Query("SELECT * FROM sabores WHERE id = :id")
    suspend fun getById(id: Long): SaborEntity?

    @Query("SELECT * FROM sabores ORDER BY productoId, nombre")
    suspend fun getAll(): List<SaborEntity>

    @Query("SELECT * FROM sabores WHERE activo = 1 ORDER BY productoId, nombre")
    suspend fun getActivos(): List<SaborEntity>

    @Insert
    suspend fun insert(sabor: SaborEntity): Long

    @Insert
    suspend fun insertAll(sabores: List<SaborEntity>)

    @Update
    suspend fun update(sabor: SaborEntity)

    @Query("UPDATE sabores SET costoUnitarioCents = :costoCents WHERE productoId = :productoId AND activo = 1")
    suspend fun updateCostoByProducto(productoId: Long, costoCents: Long)
}

@Dao
interface JornadaDao {
    @Query("SELECT * FROM jornadas WHERE fecha = :fecha LIMIT 1")
    suspend fun getByFecha(fecha: String): JornadaEntity?

    @Query("SELECT * FROM jornadas WHERE fecha = :fecha LIMIT 1")
    fun observeByFecha(fecha: String): Flow<JornadaEntity?>

    @Query("SELECT * FROM jornadas ORDER BY fecha DESC LIMIT 1")
    suspend fun getUltima(): JornadaEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(jornada: JornadaEntity): Long
}

@Dao
interface StockDiaDao {
    @Query("SELECT * FROM stock_dia WHERE jornadaId = :jornadaId")
    fun observeByJornada(jornadaId: Long): Flow<List<StockDiaEntity>>

    @Query("SELECT * FROM stock_dia WHERE jornadaId = :jornadaId")
    suspend fun getByJornada(jornadaId: Long): List<StockDiaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<StockDiaEntity>)
}

@Dao
interface VentaDao {
    @Query("SELECT * FROM ventas WHERE jornadaId = :jornadaId ORDER BY fechaHora")
    fun observeByJornada(jornadaId: Long): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE jornadaId = :jornadaId ORDER BY fechaHora")
    suspend fun getByJornada(jornadaId: Long): List<VentaEntity>

    @Query("SELECT * FROM ventas WHERE fechaHora >= :desdeMillis AND fechaHora < :hastaMillis ORDER BY fechaHora")
    suspend fun getEntre(desdeMillis: Long, hastaMillis: Long): List<VentaEntity>

    @Query(
        """
        SELECT * FROM ventas
        WHERE jornadaId = :jornadaId AND saborId = :saborId
        ORDER BY fechaHora DESC, id DESC
        LIMIT 1
        """,
    )
    suspend fun ultimaDeSabor(jornadaId: Long, saborId: Long): VentaEntity?

    @Query("SELECT COUNT(*) FROM ventas WHERE jornadaId = :jornadaId AND saborId = :saborId")
    suspend fun countDeSabor(jornadaId: Long, saborId: Long): Int

    @Insert
    suspend fun insert(venta: VentaEntity): Long

    @Delete
    suspend fun delete(venta: VentaEntity)
}

@Dao
interface InsumoDao {
    @Query("SELECT * FROM insumos ORDER BY fechaCompra DESC, id DESC")
    fun observeAll(): Flow<List<InsumoEntity>>

    @Query("SELECT * FROM insumos ORDER BY fechaCompra DESC")
    suspend fun getAll(): List<InsumoEntity>

    @Query("SELECT * FROM insumos WHERE id = :id")
    suspend fun getById(id: Long): InsumoEntity?

    @Query("SELECT * FROM insumos WHERE fechaCompra >= :desdeMillis AND fechaCompra < :hastaMillis ORDER BY fechaCompra")
    suspend fun getEntre(desdeMillis: Long, hastaMillis: Long): List<InsumoEntity>

    @Insert
    suspend fun insert(insumo: InsumoEntity): Long

    @Update
    suspend fun update(insumo: InsumoEntity)

    @Delete
    suspend fun delete(insumo: InsumoEntity)
}
