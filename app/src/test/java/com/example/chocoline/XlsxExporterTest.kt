package com.example.chocoline.export

import com.example.chocoline.domain.Insumo
import com.example.chocoline.domain.ReportePeriodo
import com.example.chocoline.domain.TipoInsumo
import com.example.chocoline.domain.TotalSaborPeriodo
import com.example.chocoline.domain.VentaDetalle
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

class XlsxExporterTest {
    @Test
    fun generaArchivoConTresHojas() {
        val reporte = ReportePeriodo(
            desde = "2026-08-01",
            hasta = "2026-08-18",
            ventas = listOf(
                VentaDetalle(1, 1, "Maní", "Chocoteja", 350, 120, 1_000L),
            ),
            insumos = listOf(
                Insumo(1, "Cobertura", 2000, 1_000L, 20, TipoInsumo.VARIABLE, 1),
            ),
            porSabor = listOf(
                TotalSaborPeriodo(1, "Maní", "Chocoteja", 1, 350, 230),
            ),
            tendencia = emptyList(),
        )
        val bytes = ByteArrayOutputStream().use { out ->
            XlsxExporter.write(reporte, out)
            out.toByteArray()
        }
        val names = mutableListOf<String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                names += entry.name
                entry = zip.nextEntry
            }
        }
        assertTrue(names.contains("xl/worksheets/sheet1.xml"))
        assertTrue(names.contains("xl/worksheets/sheet2.xml"))
        assertTrue(names.contains("xl/worksheets/sheet3.xml"))
        assertTrue(names.contains("xl/workbook.xml"))
    }
}
