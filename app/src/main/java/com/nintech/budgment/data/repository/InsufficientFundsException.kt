package com.nintech.budgment.data.repository

/**
 * Un movimiento dejaría una cuenta con saldo negativo. Los repositorios lanzan esta excepción
 * dentro de su transacción para que no se guarde ni el movimiento ni el cambio de saldo.
 */
class InsufficientFundsException : IllegalStateException("Saldo insuficiente")
