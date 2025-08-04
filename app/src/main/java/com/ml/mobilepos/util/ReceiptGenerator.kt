package com.ml.mobilepos.util

import android.content.Context
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.property.TextAlignment
import com.itextpdf.layout.property.UnitValue
import com.ml.mobilepos.data.database.entities.Transaction
import com.ml.mobilepos.domain.model.Receipt
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReceiptGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    private val businessName = "Jetzl Motorparts"
    private val businessAddress = "123 Main Street, City, State"
    private val businessPhone = "+1 (555) 123-4567"
    
    /**
     * Generates a receipt object from a transaction
     */
    fun generateReceipt(transaction: Transaction): Receipt {
        return Receipt(
            transactionId = transaction.id,
            businessName = businessName,
            businessAddress = businessAddress,
            businessPhone = businessPhone,
            items = transaction.items,
            totalAmount = transaction.totalAmount,
            timestamp = transaction.timestamp,
            formattedDate = dateFormat.format(Date(transaction.timestamp))
        )
    }
    
    /**
     * Generates a formatted receipt text for display
     */
    fun generateReceiptText(receipt: Receipt): String {
        val builder = StringBuilder()
        
        // Header
        builder.appendLine("=" * 40)
        builder.appendLine(receipt.businessName.center(40))
        builder.appendLine(receipt.businessAddress.center(40))
        builder.appendLine(receipt.businessPhone.center(40))
        builder.appendLine("=" * 40)
        builder.appendLine()
        
        // Transaction details
        builder.appendLine("Transaction ID: ${receipt.transactionId}")
        builder.appendLine("Date: ${receipt.formattedDate}")
        builder.appendLine()
        builder.appendLine("-" * 40)
        
        // Items
        builder.appendLine("ITEM".padEnd(20) + "QTY".padEnd(5) + "PRICE".padEnd(8) + "TOTAL")
        builder.appendLine("-" * 40)
        
        receipt.items.forEach { item ->
            val itemName = if (item.itemName.length > 18) {
                item.itemName.substring(0, 18) + ".."
            } else {
                item.itemName
            }
            
            builder.appendLine(
                itemName.padEnd(20) +
                item.quantity.toString().padEnd(5) +
                String.format("%.2f", item.price).padEnd(8) +
                String.format("%.2f", item.subtotal)
            )
        }
        
        builder.appendLine("-" * 40)
        builder.appendLine("TOTAL: ".padStart(35) + String.format("%.2f", receipt.totalAmount))
        builder.appendLine("=" * 40)
        builder.appendLine()
        builder.appendLine("Thank you for your business!")
        builder.appendLine("=" * 40)
        
        return builder.toString()
    }
    
    /**
     * Generates a PDF receipt and saves it to internal storage
     */
    suspend fun generatePdfReceipt(receipt: Receipt): Result<String> {
        return try {
            val fileName = "receipt_${receipt.transactionId}_${System.currentTimeMillis()}.pdf"
            val receiptsDir = File(context.filesDir, "receipts")
            if (!receiptsDir.exists()) {
                receiptsDir.mkdirs()
            }
            
            val pdfFile = File(receiptsDir, fileName)
            val pdfWriter = PdfWriter(FileOutputStream(pdfFile))
            val pdfDocument = PdfDocument(pdfWriter)
            val document = Document(pdfDocument)
            
            // Header
            document.add(
                Paragraph(receipt.businessName)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(18f)
                    .setBold()
            )
            
            document.add(
                Paragraph(receipt.businessAddress)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(12f)
            )
            
            document.add(
                Paragraph(receipt.businessPhone)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(12f)
            )
            
            document.add(Paragraph("\n"))
            
            // Transaction details
            document.add(
                Paragraph("Transaction ID: ${receipt.transactionId}")
                    .setFontSize(10f)
            )
            
            document.add(
                Paragraph("Date: ${receipt.formattedDate}")
                    .setFontSize(10f)
            )
            
            document.add(Paragraph("\n"))
            
            // Items table
            val table = Table(UnitValue.createPercentArray(floatArrayOf(40f, 15f, 20f, 25f)))
            table.setWidth(UnitValue.createPercentValue(100f))
            
            // Table headers
            table.addHeaderCell("Item")
            table.addHeaderCell("Qty")
            table.addHeaderCell("Price")
            table.addHeaderCell("Total")
            
            // Table rows
            receipt.items.forEach { item ->
                table.addCell(item.itemName)
                table.addCell(item.quantity.toString())
                table.addCell(String.format("%.2f", item.price))
                table.addCell(String.format("%.2f", item.subtotal))
            }
            
            document.add(table)
            document.add(Paragraph("\n"))
            
            // Total
            document.add(
                Paragraph("TOTAL: ${String.format("%.2f", receipt.totalAmount)}")
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontSize(14f)
                    .setBold()
            )
            
            document.add(Paragraph("\n"))
            document.add(
                Paragraph("Thank you for your business!")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(12f)
            )
            
            document.close()
            
            Result.success(pdfFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Gets all generated receipt files
     */
    fun getReceiptFiles(): List<File> {
        val receiptsDir = File(context.filesDir, "receipts")
        return if (receiptsDir.exists()) {
            receiptsDir.listFiles()?.toList() ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    /**
     * Deletes a receipt file
     */
    fun deleteReceiptFile(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            file.delete()
        } catch (e: Exception) {
            false
        }
    }
    
    private fun String.center(width: Int): String {
        if (this.length >= width) return this
        val padding = (width - this.length) / 2
        return " ".repeat(padding) + this + " ".repeat(width - this.length - padding)
    }
    
    private operator fun String.times(n: Int): String = this.repeat(n)
}