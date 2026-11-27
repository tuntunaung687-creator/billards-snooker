package com.cornerpocket.pos.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cornerpocket.pos.data.BillEntity
import com.cornerpocket.pos.ui.theme.*
import com.cornerpocket.pos.util.BillingEngine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ReportsAnalyticsScreen(bills: List<BillEntity>) {
    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val todayBills = bills.filter { it.closedAtMillis >= todayStart }
    val todayTotal = todayBills.sumOf { it.grandTotal }
    val allTimeTotal = bills.sumOf { it.grandTotal }
    val totalMarkerPay = bills.sumOf { it.markerFee }

    val markerBreakdown = remember(bills) {
        bills.filter { it.markerName.isNotBlank() && it.markerFee > 0 }
            .groupBy { it.markerName }
            .mapValues { entry -> entry.value.sumOf { it.markerFee } }
    }

    val sdf = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("လုပ်ငန်းဝင်ငွေနှင့် လချုပ်စာရင်း", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    title = "ယနေ့ဝင်ငွေ (${todayBills.size} ဘေလ်)",
                    value = BillingEngine.formatMmk(todayTotal),
                    accent = EmeraldGlow,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "စုစုပေါင်း ဝင်ငွေ",
                    value = BillingEngine.formatMmk(allTimeTotal),
                    accent = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (markerBreakdown.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Marker ကြေး ရှင်းတမ်း (စုစုပေါင်း: ${BillingEngine.formatMmk(totalMarkerPay)})",
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        markerBreakdown.forEach { (name, fee) ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(name, color = TextPrimary, fontSize = 13.sp)
                                Text(BillingEngine.formatMmk(fee), color = EmeraldGlow, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("ပိတ်သိမ်းပြီးသော ဘေလ်များ (${bills.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        items(bills, key = { it.id }) { bill ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${bill.tableName} • ${bill.billNo}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "${sdf.format(Date(bill.closedAtMillis))} • ${BillingEngine.formatDuration(bill.durationMinutes)} • ${bill.paymentMethod}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(BillingEngine.formatMmk(bill.grandTotal), color = EmeraldGlow, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        if (bill.syncedToCloud) {
                            Text("Cloud Synced", color = GoldAccent, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = TextSecondary, fontSize = 11.sp)
            Text(value, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
    }
}
