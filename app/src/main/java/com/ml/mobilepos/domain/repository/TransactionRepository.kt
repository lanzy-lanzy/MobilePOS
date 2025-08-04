package com.ml.mobilepos.domain.repository

import com.ml.mobilepos.data.database.entities.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    suspend fun getTransactionById(id: String): Transaction?
    suspend fun insertTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>>
    fun getTodaysTransactions(): Flow<List<Transaction>>
    suspend fun getTotalSalesAmount(): Double
    suspend fun getTotalSalesAmountByDateRange(startDate: Long, endDate: Long): Double
}