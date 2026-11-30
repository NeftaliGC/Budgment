package com.nintech.budgment.data.repository

import androidx.room.withTransaction
import com.nintech.budgment.data.local.BudgmentDatabase
import com.nintech.budgment.data.local.dao.TransactionDao
import com.nintech.budgment.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

interface TransactionRepository {
    fun observeTransactions(userId: String): Flow<List<TransactionEntity>>
    suspend fun getTransaction(id: String): TransactionEntity?
    /** [transactionId]: quien necesita conocer el id de antemano (p. ej. para adjuntarle fotos) lo elige. */
    suspend fun createTransaction(
        userId: String, accountId: String, categoryId: String, amount: Long, description: String?, date: Long,
        transactionId: String = UUID.randomUUID().toString()
    )
    suspend fun updateTransaction(transaction: TransactionEntity, accountId: String, categoryId: String, amount: Long, description: String?, date: Long)
    suspend fun deleteTransaction(id: String)
    suspend fun restoreTransaction(id: String)
}

class TransactionRepositoryImpl @Inject constructor(
    private val database: BudgmentDatabase,
    private val transactionDao: TransactionDao,
    private val accountRepository: AccountRepository
) : TransactionRepository {

    override fun observeTransactions(userId: String): Flow<List<TransactionEntity>> =
        transactionDao.observeByUser(userId)

    override suspend fun getTransaction(id: String): TransactionEntity? =
        transactionDao.getById(id)

    override suspend fun createTransaction(
        userId: String, accountId: String, categoryId: String, amount: Long, description: String?, date: Long,
        transactionId: String
    ) = database.withTransaction {
        transactionDao.insert(
            TransactionEntity(
                id = transactionId,
                userId = userId,
                accountId = accountId,
                categoryId = categoryId,
                amount = amount,
                description = description,
                date = date
            )
        )
        // Si el gasto no cabe, adjustBalance lanza y la transacción descarta el movimiento.
        accountRepository.adjustBalance(accountId, amount)
    }

    override suspend fun updateTransaction(
        transaction: TransactionEntity, accountId: String, categoryId: String, amount: Long, description: String?, date: Long
    ) = database.withTransaction {
        // Revierte el efecto en la cuenta original y aplica el nuevo en la cuenta (nueva o misma).
        // Si va a la misma cuenta, el importe antiguo se libera antes de comprobar el nuevo.
        accountRepository.adjustBalance(transaction.accountId, -transaction.amount)
        accountRepository.adjustBalance(accountId, amount)

        transactionDao.update(
            transaction.copy(
                accountId = accountId,
                categoryId = categoryId,
                amount = amount,
                description = description,
                date = date,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun deleteTransaction(id: String) = database.withTransaction {
        val transaction = transactionDao.getById(id) ?: return@withTransaction
        accountRepository.adjustBalance(transaction.accountId, -transaction.amount)
        transactionDao.softDelete(id)
    }

    override suspend fun restoreTransaction(id: String) = database.withTransaction {
        val transaction = transactionDao.getById(id) ?: return@withTransaction
        if (transaction.deletedAt == null) return@withTransaction
        transactionDao.restore(id)
        accountRepository.adjustBalance(transaction.accountId, transaction.amount)
    }
}
