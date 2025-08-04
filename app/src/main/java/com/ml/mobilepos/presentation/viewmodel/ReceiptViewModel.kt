package com.ml.mobilepos.presentation.viewmodel

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ml.mobilepos.domain.model.Receipt
import com.ml.mobilepos.domain.repository.TransactionRepository
import com.ml.mobilepos.util.ReceiptGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class ReceiptUiState(
    val isLoading: Boolean = false,
    val receipt: Receipt? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val pdfFilePath: String? = null
)

@HiltViewModel
class ReceiptViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val receiptGenerator: ReceiptGenerator
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ReceiptUiState())
    val uiState: StateFlow<ReceiptUiState> = _uiState.asStateFlow()
    
    fun loadReceipt(transactionId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )
            
            try {
                val transaction = transactionRepository.getTransactionById(transactionId)
                if (transaction != null) {
                    val receipt = receiptGenerator.generateReceipt(transaction)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        receipt = receipt,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Transaction not found"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load receipt: ${e.message}"
                )
            }
        }
    }
    
    fun generatePdfReceipt() {
        val receipt = _uiState.value.receipt ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val result = receiptGenerator.generatePdfReceipt(receipt)
                result.fold(
                    onSuccess = { filePath ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            pdfFilePath = filePath,
                            successMessage = "PDF receipt generated successfully"
                        )
                    },
                    onFailure = { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Failed to generate PDF: ${exception.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to generate PDF: ${e.message}"
                )
            }
        }
    }
    
    fun shareReceipt(context: Context) {
        val receipt = _uiState.value.receipt ?: return
        
        viewModelScope.launch {
            try {
                // First generate PDF if not already generated
                val pdfPath = _uiState.value.pdfFilePath ?: run {
                    val result = receiptGenerator.generatePdfReceipt(receipt)
                    result.getOrNull()
                }
                
                if (pdfPath != null) {
                    shareFile(context, pdfPath)
                } else {
                    // Fallback to sharing text receipt
                    shareTextReceipt(context, receipt)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to share receipt: ${e.message}"
                )
            }
        }
    }
    
    private fun shareFile(context: Context, filePath: String) {
        try {
            val file = File(filePath)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Receipt - ${_uiState.value.receipt?.transactionId}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            val chooserIntent = Intent.createChooser(shareIntent, "Share Receipt")
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooserIntent)
            
        } catch (e: Exception) {
            // Fallback to text sharing
            _uiState.value.receipt?.let { receipt ->
                shareTextReceipt(context, receipt)
            }
        }
    }
    
    private fun shareTextReceipt(context: Context, receipt: Receipt) {
        try {
            val receiptText = receiptGenerator.generateReceiptText(receipt)
            
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, receiptText)
                putExtra(Intent.EXTRA_SUBJECT, "Receipt - ${receipt.transactionId}")
            }
            
            val chooserIntent = Intent.createChooser(shareIntent, "Share Receipt")
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooserIntent)
            
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = "Failed to share receipt: ${e.message}"
            )
        }
    }
    
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}