package com.cornerpocket.pos.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

object BillingEngine {
    fun calculateElapsedMinutes(startTimeMillis: Long, nowMillis: Long): Int {
        if (startTimeMillis <= 0L || nowMillis <= startTimeMillis) return 0
        val diffMillis = nowMillis - startTimeMillis
        return ceil(diffMillis / 60_000.0).toInt()
    }

    fun calculateTableFee(
        elapsedMinutes: Int,
        hourlyRate: Int,
        minChargeMinutes: Int
    ): Int {
        if (elapsedMinutes <= 0) return 0
        val billableMinutes = max(elapsedMinutes, minChargeMinutes)
        val raw = (billableMinutes / 60.0) * hourlyRate
        return (ceil(raw / 100.0) * 100).toInt()
    }

    fun calculateMarkerFee(
        elapsedMinutes: Int,
        markerName: String,
        markerFeePerHour: Int
    ): Int {
        if (markerName.isBlank() || elapsedMinutes <= 0) return 0
        val raw = (elapsedMinutes / 60.0) * markerFeePerHour
        return (ceil(raw / 100.0) * 100).toInt()
    }

    fun formatDuration(totalMinutes: Int): String {
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return String.format(Locale.US, "%02dh %02dm", h, m)
    }

    fun formatLiveStopwatch(startTimeMillis: Long, nowMillis: Long): String {
        if (startTimeMillis <= 0L || nowMillis <= startTimeMillis) return "00:00:00"
        val totalSec = (nowMillis - startTimeMillis) / 1000L
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun formatMmk(amount: Int): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        return "${nf.format(amount)} Ks"
    }
}
