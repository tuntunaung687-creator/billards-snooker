package com.cornerpocket.pos.util

import com.cornerpocket.pos.data.BillEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WebhookSync {
    suspend fun pushBillToGoogleSheets(webhookUrl: String, bill: BillEntity): Boolean {
        if (webhookUrl.isBlank() || !webhookUrl.startsWith("http")) return false
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(webhookUrl.trim())
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    doOutput = true
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                val payload = JSONObject().apply {
                    put("action", "ADD_BILL")
                    put("billNo", bill.billNo)
                    put("tableName", bill.tableName)
                    put("durationMinutes", bill.durationMinutes)
                    put("tableFee", bill.tableFee)
                    put("markerName", bill.markerName)
                    put("markerFee", bill.markerFee)
                    put("fbTotal", bill.fbTotal)
                    put("discount", bill.discount)
                    put("grandTotal", bill.grandTotal)
                    put("paymentMethod", bill.paymentMethod)
                    put("closedAt", sdf.format(Date(bill.closedAtMillis)))
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }
                val code = conn.responseCode
                conn.disconnect()
                code in 200..399
            } catch (_: Exception) {
                false
            }
        }
    }
}
