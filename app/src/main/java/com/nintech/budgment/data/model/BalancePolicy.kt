package com.nintech.budgment.data.model

/**
 * Un gasto (delta negativo) solo cabe si deja el saldo en cero o por encima. Los ingresos
 * siempre se permiten. Se compara por resta para no desbordar con importes muy grandes.
 *
 * TODO: al implementar cuentas de crédito, aplicar aquí su límite en lugar del cero.
 */
object BalancePolicy {
    fun canApply(balance: Long, delta: Long): Boolean =
        delta >= 0 || (delta != Long.MIN_VALUE && balance >= -delta)

    /** Saldo resultante, o null si el gasto no cabe en el saldo disponible. */
    fun resulting(balance: Long, delta: Long): Long? =
        if (canApply(balance, delta)) balance + delta else null
}
