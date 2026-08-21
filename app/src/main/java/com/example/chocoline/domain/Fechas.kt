package com.example.chocoline.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Fechas {
    private val localePe = Locale.forLanguageTag("es-PE")

    fun hoy(timeZone: TimeZone = TimeZone.getDefault()): String = formatear(Date(), timeZone)

    fun formatear(date: Date, timeZone: TimeZone = TimeZone.getDefault()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", localePe)
        fmt.timeZone = timeZone
        return fmt.format(date)
    }

    fun mostrarLarga(fecha: String, timeZone: TimeZone = TimeZone.getDefault()): String {
        val date = parse(fecha, timeZone) ?: return fecha
        val fmt = SimpleDateFormat("EEEE d 'de' MMMM", localePe)
        fmt.timeZone = timeZone
        val texto = fmt.format(date)
        return texto.replaceFirstChar { if (it.isLowerCase()) it.titlecase(localePe) else it.toString() }
    }

    fun parse(fecha: String, timeZone: TimeZone = TimeZone.getDefault()): Date? {
        val fmt = SimpleDateFormat("yyyy-MM-dd", localePe)
        fmt.timeZone = timeZone
        fmt.isLenient = false
        return runCatching { fmt.parse(fecha) }.getOrNull()
    }

    fun inicioMillis(fecha: String, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = calendar(fecha, timeZone)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun finExclusivoMillis(fecha: String, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = calendar(fecha, timeZone)
        cal.add(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun sumarDias(fecha: String, dias: Int, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = calendar(fecha, timeZone)
        cal.add(Calendar.DAY_OF_MONTH, dias)
        return formatear(cal.time, timeZone)
    }

    fun inicioSemana(fecha: String, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = calendar(fecha, timeZone)
        cal.firstDayOfWeek = Calendar.MONDAY
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val offset = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_MONTH, -offset)
        return formatear(cal.time, timeZone)
    }

    fun inicioMes(fecha: String, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = calendar(fecha, timeZone)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return formatear(cal.time, timeZone)
    }

    fun formatearHora(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val fmt = SimpleDateFormat("HH:mm", localePe)
        fmt.timeZone = timeZone
        return fmt.format(Date(millis))
    }

    fun formatearFechaHora(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", localePe)
        fmt.timeZone = timeZone
        return fmt.format(Date(millis))
    }

    private fun calendar(fecha: String, timeZone: TimeZone): Calendar {
        val date = parse(fecha, timeZone) ?: Date()
        return Calendar.getInstance(timeZone, localePe).apply { time = date }
    }
}

enum class TipoPeriodo {
    DIA,
    SEMANA,
    MES,
}
