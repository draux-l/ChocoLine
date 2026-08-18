package com.example.chocoline.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test
    fun parseaSolesConPuntoYComa() {
        assertEquals(350L, Money.parseSoles("3.50"))
        assertEquals(350L, Money.parseSoles("3,50"))
        assertEquals(200L, Money.parseSoles("S/ 2.00"))
        assertEquals(0L, Money.parseSoles("0"))
        assertNull(Money.parseSoles(""))
        assertNull(Money.parseSoles("abc"))
        assertNull(Money.parseSoles("-1"))
    }

    @Test
    fun formateaConPrefijoSoles() {
        val texto = Money.format(350)
        assertTrue(texto.startsWith("S/"))
        assertTrue(texto.contains("3"))
        assertTrue(texto.contains("50"))
    }

    private fun assertTrue(condition: Boolean) {
        org.junit.Assert.assertTrue(condition)
    }
}
