package com.ml.mobilepos.data.repository

import com.ml.mobilepos.data.database.dao.TransactionDao
import com.ml.mobilepos.data.database.entities.Transaction
import com.ml.mobilepos.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions()
    }

    override suspend fun getTransactionById(id: String): Transaction? {
        return try {
            transactionDao.getTransactionById(id)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun insertTransaction(transaction: Transaction) {
        try {
            val transactionWithTimestamp = transaction.copy(
                timestamp = System.currentTimeMillis()
            )
            transactionDao.insertTransaction(transactionWithTimestamp)
        } catch (e: Exception) {
            throw Exception("Failed to insert transaction: ${e.message}")
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        try {
            transactionDao.deleteTransaction(transaction)
        } catch (e: Exception) {
            throw Exception("Failed to delete transaction: ${e.message}")
        }
    }

    override fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByDateRange(startDate, endDate)
    }

    override fun getTodaysTransactions(): Flow<List<Transaction>> {
        val todayStart = getTodayStartTimestamp()
        val todayEnd = getTodayEndTimestamp()
        return transactionDao.getTransactionsByDateRange(todayStart, todayEnd)
    }

    override suspend fun getTotalSalesAmount(): Double {
        return try {
            transactionDao.getTotalSalesAmount() ?: 0.0
        } catch (e: Exception) {
            0.0
        }
    }

    override suspend fun getTotalSalesAmountByDateRange(startDate: Long, endDate: Long): Double {
        return try {
            transactionDao.getTotalSalesAmountByDateRange(startDate, endDate) ?: 0.0
        } catch (e: Exception) {
            0.0
        }
    }

    private fun getTodayStartTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getTodayEndTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}