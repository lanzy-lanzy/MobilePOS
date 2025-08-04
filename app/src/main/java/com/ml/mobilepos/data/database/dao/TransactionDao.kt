package com.ml.mobilepos.data.database.dao

import androidx.room.*
import com.ml.mobilepos.data.database.entities.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: String): Transaction?
    
    @Query("SELECT * FROM transactions WHERE timestamp BETWEEN :startDate AND :endDate ORDER BY timestamp DESC")
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE DATE(timestamp/1000, 'unixepoch') = DATE(:date/1000, 'unixepoch') ORDER BY timestamp DESC")
    fun getTransactionsByDate(date: Long): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int = 50): Flow<List<Transaction>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<Transaction>)
    
    @Update
    suspend fun updateTransaction(transaction: Transaction)
    
    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
    
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: String)
    
    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun getTransactionCount(): Int
    
    @Query("SELECT SUM(totalAmount) FROM transactions")
    suspend fun getTotalSalesAmount(): Double?
    
    @Query("SELECT SUM(totalAmount) FROM transactions WHERE timestamp BETWEEN :startDate AND :endDate")
    suspend fun getTotalSalesAmountByDateRange(startDate: Long, endDate: Long): Double?
    
    @Query("SELECT SUM(totalAmount) FROM transactions WHERE DATE(timestamp/1000, 'unixepoch') = DATE(:date/1000, 'unixepoch')")
    suspend fun getTotalSalesAmountByDate(date: Long): Double?
    
    @Query("SELECT COUNT(*) FROM transactions WHERE DATE(timestamp/1000, 'unixepoch') = DATE(:date/1000, 'unixepoch')")
    suspend fun getTransactionCountByDate(date: Long): Int
    
    @Query("SELECT AVG(totalAmount) FROM transactions")
    suspend fun getAverageSaleAmount(): Double?
}