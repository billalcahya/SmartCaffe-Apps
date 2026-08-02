package com.smartcaffe.smartcaffe.core.printer

import java.io.ByteArrayOutputStream
import java.text.NumberFormat
import java.util.Locale

class EscPosBuilder {
    private val output = ByteArrayOutputStream()

    fun init(): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x40)) // ESC @ Init
        return this
    }

    fun alignCenter(): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x61, 0x01)) // ESC a 1
        return this
    }

    fun alignLeft(): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x61, 0x00)) // ESC a 0
        return this
    }

    fun alignRight(): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x61, 0x02)) // ESC a 2
        return this
    }

    fun boldOn(): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x45, 0x01)) // ESC E 1
        return this
    }

    fun boldOff(): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x45, 0x00)) // ESC E 0
        return this
    }

    fun doubleSize(): EscPosBuilder {
        output.write(byteArrayOf(0x1D, 0x21, 0x11)) // GS ! 0x11 (double width & height)
        return this
    }

    fun normalSize(): EscPosBuilder {
        output.write(byteArrayOf(0x1D, 0x21, 0x00)) // GS ! 0x00
        return this
    }

    fun text(str: String): EscPosBuilder {
        try {
            output.write(str.toByteArray(charset("GBK")))
        } catch (e: Exception) {
            output.write(str.toByteArray(Charsets.UTF_8))
        }
        return this
    }

    fun line(str: String = ""): EscPosBuilder {
        text(str + "\n")
        return this
    }

    fun divider(width: Int = 32): EscPosBuilder {
        line("-".repeat(width))
        return this
    }

    fun rowTwoColumn(leftText: String, rightText: String, width: Int = 32): EscPosBuilder {
        val totalSpace = width - leftText.length - rightText.length
        val spaces = if (totalSpace > 0) " ".repeat(totalSpace) else " "
        line(leftText + spaces + rightText)
        return this
    }

    fun feedLines(count: Int = 3): EscPosBuilder {
        output.write(byteArrayOf(0x1B, 0x64, count.toByte())) // ESC d n
        return this
    }

    fun cutPaper(): EscPosBuilder {
        output.write(byteArrayOf(0x1D, 0x56, 0x00)) // GS V 0
        return this
    }

    fun toByteArray(): ByteArray = output.toByteArray()

    companion object {
        fun buildReceiptBytes(receipt: ReceiptData, width: Int = 32): ByteArray {
            val builder = EscPosBuilder()
            builder.init()

            // Header
            builder.alignCenter()
                .boldOn()
                .doubleSize()
                .line(receipt.storeName)
                .normalSize()
                .boldOff()
                .line(receipt.storeAddress)
                .line(receipt.storePhone)
                .divider(width)

            // Order Metadata
            builder.alignLeft()
                .line("No. Inv : ${receipt.transactionNumber}")
                .line("Waktu   : ${receipt.date} ${receipt.time}")
                .line("Kasir   : ${receipt.cashierName}")
            if (receipt.customerName.isNotBlank()) {
                builder.line("Pelanggan: ${receipt.customerName}")
            }
            if (receipt.tableName.isNotBlank()) {
                builder.line("Meja    : ${receipt.tableName} (${receipt.orderType})")
            }
            builder.divider(width)

            // Items
            receipt.items.forEach { item ->
                builder.line(item.name)
                val qtyPriceStr = "  ${item.quantity} x ${formatAmount(item.price)}"
                val subtotalStr = formatAmount(item.subtotal)
                builder.rowTwoColumn(qtyPriceStr, subtotalStr, width)
            }
            builder.divider(width)

            // Totals
            builder.rowTwoColumn("Subtotal", formatAmount(receipt.subtotal), width)
            if (receipt.discount > 0) {
                builder.rowTwoColumn("Diskon", "-${formatAmount(receipt.discount)}", width)
            }
            if (receipt.tax > 0) {
                builder.rowTwoColumn("Pajak", formatAmount(receipt.tax), width)
            }
            if (receipt.serviceCharge > 0) {
                builder.rowTwoColumn("Service", formatAmount(receipt.serviceCharge), width)
            }
            builder.divider(width)

            builder.boldOn()
                .rowTwoColumn("TOTAL", formatAmount(receipt.grandTotal), width)
                .boldOff()

            if (receipt.paidAmount > 0) {
                builder.rowTwoColumn("Bayar (${receipt.paymentMethod})", formatAmount(receipt.paidAmount), width)
                builder.rowTwoColumn("Kembali", formatAmount(receipt.changeAmount), width)
            } else {
                builder.rowTwoColumn("Pembayaran", receipt.paymentMethod, width)
            }

            builder.divider(width)

            // Footer
            builder.alignCenter()
                .line(receipt.footerNotes)
                .line("Powered by Smart Cafe POS")
                .feedLines(3)
                .cutPaper()

            return builder.toByteArray()
        }

        private fun formatAmount(amount: Double): String {
            return try {
                val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                format.maximumFractionDigits = 0
                format.format(amount)
            } catch (e: Exception) {
                "Rp${amount.toLong()}"
            }
        }
    }
}
