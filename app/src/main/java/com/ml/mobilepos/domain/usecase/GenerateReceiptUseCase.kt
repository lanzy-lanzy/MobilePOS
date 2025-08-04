package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.domain.model.Receipt
import com.ml.mobilepos.domain.repository.TransactionRepository
import com.ml.mobilepos.util.ReceiptGenerator
import javax.inject.Inject

class GenerateReceiptUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val receiptGenerator: ReceiptGenerator
) {
    
    /**
     * Generates a receipt for a given transaction ID
     */
    suspend operator fun invoke(transactionId: String): Result<Receipt> {
        return try {
            val transaction = transactionRepository.getTransactionById(transactionId)
            if (transaction != null) {
                val receipt = receiptGenerator.generateReceipt(transaction)
                Result.success(receipt)
            } else {
                Result.failure(Exception("Transaction not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Generates a PDF receipt for a given transaction ID
     */
    suspend fun generatePdfReceipt(transactionId: String): Result<String> {
        return try {
            val transaction = transactionRepository.getTransactionById(transactionId)
            if (transaction != null) {
                val receipt = receiptGenerator.generateReceipt(transaction)
                receiptGenerator.generatePdfReceipt(receipt)
            } else {
                Result.failure(Exception("Transaction not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Generates receipt text for a given transaction ID
     */
    suspend fun generateReceiptText(transactionId: String): Result<String> {
        return try {
            val transaction = transactionRepository.getTransactionById(transactionId)
            if (transaction != null) {
                val receipt = receiptGenerator.generateReceipt(transaction)
                val receiptText = receiptGenerator.generateReceiptText(receipt)
                Result.success(receiptText)
            } else {
                Result.failure(Exception("Transaction not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}