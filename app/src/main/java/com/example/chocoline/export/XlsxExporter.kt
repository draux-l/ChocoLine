package com.example.chocoline.export

import com.example.chocoline.domain.Money
import com.example.chocoline.domain.ReportePeriodo
import com.example.chocoline.domain.TipoInsumo
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object XlsxExporter {
    fun write(reporte: ReportePeriodo, output: OutputStream) {
        ZipOutputStream(output).use { zip ->
            writeEntry(zip, "[Content_Types].xml", contentTypes())
            writeEntry(zip, "_rels/.rels", rels())
            writeEntry(zip, "xl/workbook.xml", workbook())
            writeEntry(zip, "xl/_rels/workbook.xml.rels", workbookRels())
            writeEntry(zip, "xl/worksheets/sheet1.xml", sheetVentas(reporte))
            writeEntry(zip, "xl/worksheets/sheet2.xml", sheetCostos(reporte))
            writeEntry(zip, "xl/worksheets/sheet3.xml", sheetGanancias(reporte))
        }
    }

    private fun sheetVentas(reporte: ReportePeriodo): String {
        val rows = mutableListOf(
            listOf("Fecha/hora", "Producto", "Sabor", "Precio (S/)"),
        )
        reporte.ventas.forEach { venta ->
            rows += listOf(
                com.example.chocoline.domain.Fechas.formatearFechaHora(venta.fechaHora),
                venta.productoNombre,
                venta.saborNombre,
                Money.centsToInput(venta.precioCents),
            )
        }
        return worksheet(rows)
    }

    private fun sheetCostos(reporte: ReportePeriodo): String {
        val rows = mutableListOf(
            listOf("Fecha compra", "Insumo", "Tipo", "Costo total (S/)", "Unidades que rinde", "Costo unitario (S/)"),
        )
        reporte.insumos.forEach { insumo ->
            rows += listOf(
                com.example.chocoline.domain.Fechas.formatearFechaHora(insumo.fechaCompra),
                insumo.nombre,
                if (insumo.tipo == TipoInsumo.VARIABLE) "Variable" else "Fijo / operativo",
                Money.centsToInput(insumo.costoTotalCents),
                insumo.unidadesRinde.toString(),
                Money.centsToInput(insumo.costoUnitarioEstimadoCents),
            )
        }
        return worksheet(rows)
    }

    private fun sheetGanancias(reporte: ReportePeriodo): String {
        val rows = mutableListOf(
            listOf("Resumen", "Valor"),
            listOf("Desde", reporte.desde),
            listOf("Hasta", reporte.hasta),
            listOf("Unidades vendidas", reporte.totalVendidos.toString()),
            listOf("Ingresos (S/)", Money.centsToInput(reporte.ingresosCents)),
            listOf("Costos variables (S/)", Money.centsToInput(reporte.costosVariablesCents)),
            listOf("Costos fijos (S/)", Money.centsToInput(reporte.costosFijosCents)),
            listOf("Ganancia neta (S/)", Money.centsToInput(reporte.gananciaNetaCents)),
            listOf("", ""),
            listOf("Producto", "Sabor", "Vendidos", "Ingresos (S/)", "Ganancia (S/)"),
        )
        reporte.porSabor.forEach { item ->
            rows += listOf(
                item.productoNombre,
                item.saborNombre,
                item.vendidos.toString(),
                Money.centsToInput(item.ingresosCents),
                Money.centsToInput(item.gananciaCents),
            )
        }
        return worksheet(rows)
    }

    private fun worksheet(rows: List<List<String>>): String {
        val body = buildString {
            rows.forEachIndexed { index, cols ->
                append("""<row r="${index + 1}">""")
                cols.forEachIndexed { col, value ->
                    val ref = cellRef(index + 1, col)
                    append("""<c r="$ref" t="inlineStr"><is><t xml:space="preserve">${escape(value)}</t></is></c>""")
                }
                append("</row>")
            }
        }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>$body</sheetData>
</worksheet>"""
    }

    private fun cellRef(row: Int, col: Int): String {
        val letter = buildString {
            var c = col
            do {
                insert(0, ('A'.code + c % 26).toChar())
                c = c / 26 - 1
            } while (c >= 0)
        }
        return "$letter$row"
    }

    private fun contentTypes() = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet3.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

    private fun rels() = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private fun workbook() = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Ventas" sheetId="1" r:id="rId1"/>
    <sheet name="Costos" sheetId="2" r:id="rId2"/>
    <sheet name="Ganancias" sheetId="3" r:id="rId3"/>
  </sheets>
</workbook>"""

    private fun workbookRels() = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet3.xml"/>
</Relationships>"""

    private fun writeEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun escape(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
