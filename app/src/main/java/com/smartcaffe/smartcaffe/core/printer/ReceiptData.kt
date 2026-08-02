package com.smartcaffe.smartcaffe.core.printer

import com.smartcaffe.smartcaffe.feature.transaction.domain.model.Transaction
import com.smartcaffe.smartcaffe.feature.transaction.presentation.pos.CompletedTransactionSummary

data class ReceiptItem(
    val name: String,
    val quantity: Int,
    val price: Double,
    val subtotal: Double
)

data class ReceiptData(
    val storeName: String = "SMART CAFE",
    val storeAddress: String = "Jl. Coffee Boulevard No. 88, Jakarta",
    val storePhone: String = "Telp: (021) 555-0199",
    val transactionNumber: String = "",
    val date: String = "",
    val time: String = "",
    val cashierName: String = "Kasir",
    val customerName: String = "",
    val tableName: String = "",
    val orderType: String = "",
    val items: List<ReceiptItem> = emptyList(),
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val tax: Double = 0.0,
    val serviceCharge: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paymentMethod: String = "CASH",
    val paidAmount: Double = 0.0,
    val changeAmount: Double = 0.0,
    val footerNotes: String = "Terima kasih atas kunjungan Anda!"
) {
    companion object {
        fun fromTransaction(transaction: Transaction, cashierName: String = "Kasir"): ReceiptData {
            val items = transaction.items.map {
                ReceiptItem(
                    name = it.productName,
                    quantity = it.quantity,
                    price = it.price,
                    subtotal = it.subtotal
                )
            }
            return ReceiptData(
                transactionNumber = transaction.transactionNumber.ifBlank { transaction.id },
                date = if (transaction.createdAt.length >= 10) transaction.createdAt.take(10) else "",
                time = if (transaction.createdAt.length >= 16) transaction.createdAt.substring(11, 16) else "",
                cashierName = cashierName,
                items = items,
                subtotal = transaction.totalAmount,
                grandTotal = transaction.totalAmount,
                paymentMethod = transaction.paymentMethod?.uppercase() ?: "CASH"
            )
        }

        fun fromCompletedSummary(summary: CompletedTransactionSummary): ReceiptData {
            val items = summary.items.map {
                ReceiptItem(
                    name = it.productName,
                    quantity = it.quantity,
                    price = it.price,
                    subtotal = it.subtotal
                )
            }
            return ReceiptData(
                transactionNumber = summary.invoiceNumber,
                date = summary.date,
                time = summary.time,
                cashierName = summary.cashierName,
                customerName = summary.customerName,
                tableName = summary.tableName,
                orderType = summary.orderType,
                items = items,
                subtotal = summary.subtotal,
                discount = summary.discount,
                tax = summary.tax,
                serviceCharge = summary.serviceCharge,
                grandTotal = summary.grandTotal,
                paymentMethod = summary.paymentMethod,
                paidAmount = summary.paidAmount,
                changeAmount = summary.changeAmount
            )
        }
    }
}
