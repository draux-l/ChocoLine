package com.example.chocoline.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.chocoline.data.local.dao.InsumoDao
import com.example.chocoline.data.local.dao.JornadaDao
import com.example.chocoline.data.local.dao.ProductoDao
import com.example.chocoline.data.local.dao.SaborDao
import com.example.chocoline.data.local.dao.StockDiaDao
import com.example.chocoline.data.local.dao.VentaDao
import com.example.chocoline.data.local.entity.InsumoEntity
import com.example.chocoline.data.local.entity.JornadaEntity
import com.example.chocoline.data.local.entity.ProductoEntity
import com.example.chocoline.data.local.entity.SaborEntity
import com.example.chocoline.data.local.entity.StockDiaEntity
import com.example.chocoline.data.local.entity.VentaEntity

@Database(
    entities = [
        ProductoEntity::class,
        SaborEntity::class,
        JornadaEntity::class,
        StockDiaEntity::class,
        VentaEntity::class,
        InsumoEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ChocoLineDatabase : RoomDatabase() {
    abstract fun productoDao(): ProductoDao
    abstract fun saborDao(): SaborDao
    abstract fun jornadaDao(): JornadaDao
    abstract fun stockDiaDao(): StockDiaDao
    abstract fun ventaDao(): VentaDao
    abstract fun insumoDao(): InsumoDao
}
