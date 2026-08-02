package com.smartcaffe.smartcaffe.core.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

object ReceiptPrinterHelper {

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-0000-0000-00805F9B34FB")

    /**
     * Prints receipt using Android's native PrintManager system.
     * This supports system thermal printer services, Bluetooth/Wi-Fi printers, and saving as PDF.
     */
    fun printViaSystem(context: Context, receipt: ReceiptData, jobName: String = "Struk_SmartCafe") {
        val htmlContent = generateHtmlReceipt(receipt)
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null) {
                    val printAdapter = webView.createPrintDocumentAdapter(jobName)
                    val printAttributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A6)
                        .setMinMargins(PrintAttributes.Margins(0, 0, 0, 0))
                        .build()
                    printManager.print(jobName, printAdapter, printAttributes)
                }
            }
        }
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }

    /**
     * Gets paired Bluetooth devices (thermal printers).
     */
    @SuppressLint("MissingPermission")
    fun getPairedBluetoothDevices(context: Context): List<BluetoothDevice> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return emptyList()
            }
        }
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter() ?: return emptyList()
        if (!bluetoothAdapter.isEnabled) return emptyList()
        return bluetoothAdapter.bondedDevices?.toList() ?: emptyList()
    }

    /**
     * Direct print to a paired Bluetooth thermal printer via ESC/POS commands.
     */
    @SuppressLint("MissingPermission")
    fun printViaBluetooth(
        context: Context,
        device: BluetoothDevice,
        receipt: ReceiptData,
        onResult: (success: Boolean, message: String) -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                onResult(false, "Izin Bluetooth tidak diberikan")
                return
            }
        }

        CoroutineScope(Dispatchers.IO).launch {
            var socket: BluetoothSocket? = null
            try {
                socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                socket.connect()

                val bytes = EscPosBuilder.buildReceiptBytes(receipt)
                val outputStream = socket.outputStream
                outputStream.write(bytes)
                outputStream.flush()

                withContext(Dispatchers.Main) {
                    val deviceName = try { device.name ?: device.address } catch (e: Exception) { "Printer" }
                    onResult(true, "Berhasil mencetak ke $deviceName")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Gagal mencetak: ${e.localizedMessage ?: "Koneksi printer terputus"}")
                }
            } finally {
                try {
                    socket?.close()
                } catch (_: Exception) {}
            }
        }
    }

    /**
     * Generates responsive HTML receipt document formatted for thermal receipt printing.
     */
    fun generateHtmlReceipt(receipt: ReceiptData): String {
        val itemsHtml = receipt.items.joinToString("") { item ->
            """
            <tr>
                <td colspan="2" class="item-name">${escapeHtml(item.name)}</td>
            </tr>
            <tr class="item-row">
                <td class="item-qty">&nbsp;&nbsp;${item.quantity} x ${formatAmount(item.price)}</td>
                <td class="item-subtotal">${formatAmount(item.subtotal)}</td>
            </tr>
            """.trimIndent()
        }

        val customerRow = if (receipt.customerName.isNotBlank()) {
            "<tr><td>Pelanggan:</td><td class='text-right'>${escapeHtml(receipt.customerName)}</td></tr>"
        } else ""

        val tableRow = if (receipt.tableName.isNotBlank()) {
            "<tr><td>Meja:</td><td class='text-right'>${escapeHtml(receipt.tableName)} (${escapeHtml(receipt.orderType)})</td></tr>"
        } else ""

        val discountRow = if (receipt.discount > 0) {
            "<tr><td>Diskon:</td><td class='text-right'>-${formatAmount(receipt.discount)}</td></tr>"
        } else ""

        val taxRow = if (receipt.tax > 0) {
            "<tr><td>Pajak:</td><td class='text-right'>${formatAmount(receipt.tax)}</td></tr>"
        } else ""

        val serviceRow = if (receipt.serviceCharge > 0) {
            "<tr><td>Service Charge:</td><td class='text-right'>${formatAmount(receipt.serviceCharge)}</td></tr>"
        } else ""

        val paymentDetails = if (receipt.paidAmount > 0) {
            """
            <tr><td>Bayar (${receipt.paymentMethod}):</td><td class='text-right'>${formatAmount(receipt.paidAmount)}</td></tr>
            <tr><td>Kembali:</td><td class='text-right'>${formatAmount(receipt.changeAmount)}</td></tr>
            """.trimIndent()
        } else {
            "<tr><td>Metode Bayar:</td><td class='text-right'>${receipt.paymentMethod}</td></tr>"
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        font-family: 'Courier New', Courier, monospace;
                        width: 280px;
                        margin: 0 auto;
                        padding: 10px;
                        color: #000000;
                        background: #ffffff;
                        font-size: 12px;
                    }
                    .text-center { text-align: center; }
                    .text-right { text-align: right; }
                    .bold { font-weight: bold; }
                    .title { font-size: 16px; font-weight: bold; margin-bottom: 2px; }
                    .subtitle { font-size: 10px; margin-bottom: 8px; }
                    .divider { border-top: 1px dashed #000; margin: 8px 0; }
                    table { width: 100%; border-collapse: collapse; }
                    td { vertical-align: top; padding: 2px 0; }
                    .item-name { font-weight: bold; }
                    .item-qty { font-size: 11px; }
                    .item-subtotal { text-align: right; font-weight: bold; }
                    .grand-total { font-size: 14px; font-weight: bold; }
                    .footer { font-size: 10px; margin-top: 15px; }
                </style>
            </head>
            <body>
                <div class="text-center">
                    <div class="title">${escapeHtml(receipt.storeName)}</div>
                    <div class="subtitle">${escapeHtml(receipt.storeAddress)}</div>
                    <div class="subtitle">${escapeHtml(receipt.storePhone)}</div>
                </div>
                
                <div class="divider"></div>
                
                <table>
                    <tr><td>No. Inv:</td><td class="text-right bold">${escapeHtml(receipt.transactionNumber)}</td></tr>
                    <tr><td>Waktu:</td><td class="text-right">${escapeHtml(receipt.date)} ${escapeHtml(receipt.time)}</td></tr>
                    <tr><td>Kasir:</td><td class="text-right">${escapeHtml(receipt.cashierName)}</td></tr>
                    $customerRow
                    $tableRow
                </table>
                
                <div class="divider"></div>
                
                <table>
                    $itemsHtml
                </table>
                
                <div class="divider"></div>
                
                <table>
                    <tr><td>Subtotal:</td><td class="text-right">${formatAmount(receipt.subtotal)}</td></tr>
                    $discountRow
                    $taxRow
                    $serviceRow
                </table>
                
                <div class="divider"></div>
                
                <table>
                    <tr class="grand-total">
                        <td>TOTAL:</td>
                        <td class="text-right">${formatAmount(receipt.grandTotal)}</td>
                    </tr>
                    $paymentDetails
                </table>
                
                <div class="divider"></div>
                
                <div class="text-center footer">
                    <p>${escapeHtml(receipt.footerNotes)}</p>
                    <p class="bold">Powered by Smart Cafe POS</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun escapeHtml(str: String): String {
        return str.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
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
