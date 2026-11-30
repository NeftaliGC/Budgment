package com.nintech.budgment.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BalancePolicyTest {

    @Test
    fun `un gasto exacto deja el saldo en cero`() {
        assertTrue(BalancePolicy.canApply(5_000, -5_000))
        assertEquals(0L, BalancePolicy.resulting(5_000, -5_000))
    }

    @Test
    fun `un centavo por encima del saldo se rechaza`() {
        assertFalse(BalancePolicy.canApply(5_000, -5_001))
        assertNull(BalancePolicy.resulting(5_000, -5_001))
    }

    @Test
    fun `los ingresos siempre se permiten`() {
        assertTrue(BalancePolicy.canApply(0, 1))
        assertEquals(1L, BalancePolicy.resulting(0, 1))
    }

    @Test
    fun `sin saldo no se puede gastar`() {
        assertFalse(BalancePolicy.canApply(0, -1))
    }

    @Test
    fun `editar un gasto permite gastar el importe que se libera`() {
        // El saldo ya incluye el gasto anterior de 100: al revertirlo quedan 1_000.
        val disponible = 900L - (-100L)
        assertEquals(1_000L, disponible)
        assertEquals(50L, BalancePolicy.resulting(disponible, -950))
    }

    @Test
    fun `el importe minimo no desborda`() {
        assertFalse(BalancePolicy.canApply(Long.MAX_VALUE, Long.MIN_VALUE))
    }
}
