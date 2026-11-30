package com.nintech.budgment.data.repository

import com.nintech.budgment.data.local.dao.AccountDao
import com.nintech.budgment.data.local.entity.AccountEntity
import com.nintech.budgment.data.model.AccountType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AccountRepositoryTest {

    private class FakeAccountDao(initialBalance: Long) : AccountDao {
        private var account = account(balanceCache = initialBalance)
        var writes = 0
            private set

        override suspend fun insert(account: AccountEntity) {
            this.account = account
        }

        override suspend fun update(account: AccountEntity) {
            this.account = account
        }

        override suspend fun getById(id: String): AccountEntity? = account.takeIf { it.id == id }

        override fun observeAccounts(userId: String): Flow<List<AccountEntity>> = flowOf(listOf(account))
        override fun observeAllAccounts(userId: String): Flow<List<AccountEntity>> = flowOf(listOf(account))

        override suspend fun softDelete(id: String, deletedAt: Long) {
            account = account.copy(deletedAt = deletedAt)
        }

        override suspend fun updateBalanceCache(id: String, newBalance: Long, updatedAt: Long) {
            writes++
            account = account.copy(balanceCache = newBalance, updatedAt = updatedAt)
        }

        fun balance(): Long = account.balanceCache
    }

    companion object {
        private fun account(balanceCache: Long) = AccountEntity(
            id = "account", userId = "user", name = "Efectivo",
            accountType = AccountType.CASH, currency = "MXN", balanceCache = balanceCache
        )
    }

    @Test
    fun `un gasto dentro del saldo lo actualiza`() = runBlocking {
        val dao = FakeAccountDao(initialBalance = 5_000)
        AccountRepositoryImpl(dao).adjustBalance("account", -2_000)
        assertEquals(3_000L, dao.balance())
        assertEquals(1, dao.writes)
    }

    @Test
    fun `un gasto mayor que el saldo no escribe`() {
        val dao = FakeAccountDao(initialBalance = 5_000)
        assertThrows(InsufficientFundsException::class.java) {
            runBlocking { AccountRepositoryImpl(dao).adjustBalance("account", -5_001) }
        }
        assertEquals(5_000L, dao.balance())
        assertEquals(0, dao.writes)
    }

    @Test
    fun `el saldo exacto se permite`() = runBlocking {
        val dao = FakeAccountDao(initialBalance = 5_000)
        AccountRepositoryImpl(dao).adjustBalance("account", -5_000)
        assertEquals(0L, dao.balance())
    }

    @Test
    fun `un ingreso siempre entra`() = runBlocking {
        val dao = FakeAccountDao(initialBalance = 0)
        AccountRepositoryImpl(dao).adjustBalance("account", 1_000)
        assertEquals(1_000L, dao.balance())
    }
}
