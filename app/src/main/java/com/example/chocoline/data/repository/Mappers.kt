package com.example.chocoline.data.repository

import com.example.chocoline.data.local.entity.InsumoEntity
import com.example.chocoline.data.local.entity.JornadaEntity
import com.example.chocoline.data.local.entity.ProductoEntity
import com.example.chocoline.data.local.entity.SaborEntity
import com.example.chocoline.data.local.entity.VentaEntity
import com.example.chocoline.domain.Insumo
import com.example.chocoline.domain.Jornada
import com.example.chocoline.domain.Producto
import com.example.chocoline.domain.Sabor
import com.example.chocoline.domain.TipoInsumo
import com.example.chocoline.domain.VentaDetalle

fun ProductoEntity.toDomain() = Producto(id = id, nombre = nombre)

fun SaborEntity.toDomain() = Sabor(
    id = id,
    productoId = productoId,
    nombre = nombre,
    precioVentaCents = precioVentaCents,
    costoUnitarioCents = costoUnitarioCents,
    activo = activo,
)

fun JornadaEntity.toDomain() = Jornada(id = id, fecha = fecha)

fun InsumoEntity.toDomain() = Insumo(
    id = id,
    nombre = nombre,
    costoTotalCents = costoTotalCents,
    fechaCompra = fechaCompra,
    unidadesRinde = unidadesRinde,
    tipo = runCatching { TipoInsumo.valueOf(tipo) }.getOrDefault(TipoInsumo.VARIABLE),
    productoId = productoId,
)

fun Insumo.toEntity() = InsumoEntity(
    id = id,
    nombre = nombre,
    costoTotalCents = costoTotalCents,
    fechaCompra = fechaCompra,
    unidadesRinde = unidadesRinde,
    tipo = tipo.name,
    productoId = productoId,
)

fun VentaEntity.toDetalle(
    saborNombre: String,
    productoNombre: String,
    costoUnitarioCents: Long,
) = VentaDetalle(
    id = id,
    saborId = saborId,
    saborNombre = saborNombre,
    productoNombre = productoNombre,
    precioCents = precioCents,
    costoUnitarioCents = costoUnitarioCents,
    fechaHora = fechaHora,
)
