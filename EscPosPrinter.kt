package com.cornerpocket.pos.print

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import com.cornerpocket.pos.data.BillEntity
import com.cornerpocket.pos.data.TableOrderEntity
import com.cornerpocket.pos.util.BillingEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object EscPosPrinter {
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun buildReceiptText(
        clubName: String,
        clubSubtitle: String,
        bill: BillEntity,
        orders: List<TableOrderEntity>
    ): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("================================")
        sb.appendLine(clubName.uppercase())
        sb.appendLine(clubSubtitle)
        sb.appendLine("================================")
        sb.appendLine("Bill No : ${bill.billNo}")
        sb.appendLine("Table   : ${bill.tableName}")
        sb.appendLine("Date    : ${sdf.format(Date(bill.closedAtMillis))}")
        if (bill.markerName.isNotBlank()) {
            sb.appendLine("Marker  : ${bill.markerName}")
        }
        sb.appendLine("--------------------------------")
        sb.appendLine("Table Time (${BillingEngine.formatDuration(bill.durationMinutes)})")
        sb.appendLine("  Table Fee : ${BillingEngine.formatMmk(bill.tableFee)}")
        if (bill.markerFee > 0) {
            sb.appendLine("  Marker Fee: ${BillingEngine.formatMmk(bill.markerFee)}")
        }
        if (orders.isNotEmpty()) {
            sb.appendLine("--------------------------------")
            sb.appendLine("F&B / ITEMS:")
            orders.forEach { item ->
                sb.appendLine("  ${item.productName} x${item.quantity} = ${BillingEngine.formatMmk(item.unitPrice * item.quantity)}")
            }
        }
        sb.appendLine("--------------------------------")
        if (bill.discount > 0) {
            sb.appendLine("Discount    : -${BillingEngine.formatMmk(bill.discount)}")
        }
        sb.appendLine("GRAND TOTAL : ${BillingEngine.formatMmk(bill.grandTotal)}")
        sb.appendLine("Payment     : ${bill.paymentMethod}")
        sb.appendLine("================================")
        sb.appendLine("Thank you for playing with us!")
        sb.appendLine("\n\n")
        return sb.toString()
    }

    @SuppressLint("MissingPermission")
    suspend fun printViaBluetooth(
        context: Context,
        macAddress: String,
        receiptText: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (macAddress.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Printer MAC address not configured"))
            }
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter: BluetoothAdapter? = bm?.adapter
            if (adapter == null || !adapter.isEnabled) {
                return@withContext Result.failure(IllegalStateException("Bluetooth is turned off"))
            }
            val device = adapter.getRemoteDevice(macAddress.trim())
            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()
            socket.outputStream.use { out ->
                out.write(byteArrayOf(0x1B, 0x40))
                out.write(receiptText.toByteArray(Charsets.UTF_8))
                out.flush()
            }
            socket.close()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
