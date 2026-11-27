package com.cornerpocket.pos.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cornerpocket.pos.data.*
import com.cornerpocket.pos.ui.theme.*
import com.cornerpocket.pos.util.BillingEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TableDetailScreen(
    table: BilliardTableEntity,
    allTables: List<BilliardTableEntity>,
    products: List<ProductEntity>,
    orders: List<TableOrderEntity>,
    settings: PosSettings,
    nowMillis: Long,
    onBack: () -> Unit,
    onStartSession: (marker: String, note: String) -> Unit,
    onChangeMarker: (marker: String) -> Unit,
    onAddProduct: (ProductEntity) -> Unit,
    onDecreaseOrder: (TableOrderEntity) -> Unit,
    onTransferTable: (BilliardTableEntity) -> Unit,
    onCheckout: (discount: Int, paymentMethod: String, printReceipt: Boolean) -> Unit
) {
    val markers = remember(settings.markersList) {
        settings.markersList.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    var selectedMarker by remember(table.id, table.markerName) { mutableStateOf(table.markerName) }
    var noteText by remember(table.id) { mutableStateOf(table.customerNote) }
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }

    val elapsedMin = if (table.isOccupied) BillingEngine.calculateElapsedMinutes(table.startTimeMillis, nowMillis) else 0
    val tableFee = if (table.isOccupied) BillingEngine.calculateTableFee(elapsedMin, table.hourlyRate, settings.minChargeMinutes) else 0
    val markerFee = if (table.isOccupied) BillingEngine.calculateMarkerFee(elapsedMin, table.markerName, table.markerFeePerHour) else 0
    val fbTotal = orders.sumOf { it.unitPrice * it.quantity }
    val subTotal = tableFee + markerFee + fbTotal

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        Text(table.name, color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("${table.tableType} • ${BillingEngine.formatMmk(table.hourlyRate)}/hr", color = TextSecondary, fontSize = 12.sp)
                    }
                }
                if (table.isOccupied) {
                    OutlinedButton(
                        onClick = { showTransferDialog = true },
                        border = BorderStroke(1.dp, GoldAccent),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("စားပွဲပြောင်း", color = GoldAccent, fontSize = 12.sp)
                    }
                }
            }
        }

        if (!table.isOccupied) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Marker (ဒိုင်/စားပွဲထိုး) ရွေးချယ်ရန်", color = EmeraldGlow, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedMarker.isBlank(),
                                    onClick = { selectedMarker = "" },
                                    label = { Text("Marker မယူပါ") }
                                )
                            }
                            items(markers) { m ->
                                FilterChip(
                                    selected = selectedMarker == m,
                                    onClick = { selectedMarker = m },
                                    label = { Text(m) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text("မှတ်ချက် / ကစားသူအမည် (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Button(
                            onClick = { onStartSession(selectedMarker, noteText) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ObsidionBg)
                            Spacer(Modifier.width(6.dp))
                            Text("အချိန်စတင်မှတ်မည် (START)", color = ObsidionBg, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                    }
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.5.dp, EmeraldPrimary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("ကစားချိန် (LIVE)", color = TextSecondary, fontSize = 11.sp)
                                Text(
                                    text = BillingEngine.formatLiveStopwatch(table.startTimeMillis, nowMillis),
                                    color = GoldAccent,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 28.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("စုစုပေါင်း ကျသင့်ငွေ", color = TextSecondary, fontSize = 11.sp)
                                Text(
                                    text = BillingEngine.formatMmk(subTotal),
                                    color = EmeraldGlow,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp
                                )
                            }
                        }

                        HorizontalDivider(color = BorderSubtle)

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("စားပွဲကြေး ($elapsedMin မိနစ်)", color = TextSecondary, fontSize = 13.sp)
                            Text(BillingEngine.formatMmk(tableFee), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Marker (${table.markerName.ifBlank { "မရှိ" }})", color = TextSecondary, fontSize = 13.sp)
                            Text(BillingEngine.formatMmk(markerFee), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("အစားအသောက် & ပစ္စည်း", color = TextSecondary, fontSize = 13.sp)
                            Text(BillingEngine.formatMmk(fbTotal), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                AssistChip(
                                    onClick = { onChangeMarker("") },
                                    label = { Text("No Marker", fontSize = 11.sp) }
                                )
                            }
                            items(markers) { m ->
                                AssistChip(
                                    onClick = { onChangeMarker(m) },
                                    label = { Text(m, fontSize = 11.sp) }
                                )
                            }
                        }

                        Button(
                            onClick = { showCheckoutSheet = true },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                        ) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = ObsidionBg)
                            Spacer(Modifier.width(8.dp))
                            Text("ဘေလ်ရှင်းမည် (CHECKOUT)", color = ObsidionBg, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                    }
                }
            }

            if (orders.isNotEmpty()) {
                item {
                    Text("မှာယူထားသော စာရင်း (${orders.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                items(orders, key = { it.id }) { ord ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(ord.productName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${BillingEngine.formatMmk(ord.unitPrice)} x ${ord.quantity}", color = TextSecondary, fontSize = 12.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    BillingEngine.formatMmk(ord.unitPrice * ord.quantity),
                                    color = EmeraldGlow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                IconButton(onClick = { onDecreaseOrder(ord) }) {
                                    Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Remove", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("အအေး / မုန့် / ပစ္စည်း ထပ်ထည့်ရန်", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            items(products, key = { it.id }) { prod ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onAddProduct(prod) },
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(prod.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("${prod.category} • လက်ကျန်: ${prod.stock}", color = TextSecondary, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(BillingEngine.formatMmk(prod.price), color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Rounded.AddCircle, contentDescription = "Add", tint = EmeraldPrimary)
                        }
                    }
                }
            }
        }
    }

    if (showCheckoutSheet) {
        var discountStr by remember { mutableStateOf("0") }
        var payMethod by remember { mutableStateOf("Cash") }
        var printReceipt by remember { mutableStateOf(settings.printerMac.isNotBlank()) }
        val discountVal = discountStr.toIntOrNull() ?: 0
        val finalTotal = (subTotal - discountVal).coerceAtLeast(0)

        AlertDialog(
            onDismissRequest = { showCheckoutSheet = false },
            containerColor = SurfaceCard,
            title = { Text("${table.name} - ဘေလ်ပိတ်မည်", color = GoldAccent, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("စုစုပေါင်း: ${BillingEngine.formatMmk(subTotal)}", color = TextPrimary, fontSize = 14.sp)
                    OutlinedTextField(
                        value = discountStr,
                        onValueChange = { discountStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Discount (လျှော့ဈေး Ks)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("ငွေပေးချေမှုပုံစံ", color = TextSecondary, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Cash", "KBZPay", "WavePay").forEach { method ->
                            FilterChip(
                                selected = payMethod == method,
                                onClick = { payMethod = method },
                                label = { Text(method, fontSize = 12.sp) }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = printReceipt, onCheckedChange = { printReceipt = it })
                        Text("Bluetooth Printer ဖြင့် ပြေစာထုတ်မည်", color = TextPrimary, fontSize = 12.sp)
                    }
                    HorizontalDivider(color = BorderSubtle)
                    Text(
                        "ရှင်းရမည့်ငွေ: ${BillingEngine.formatMmk(finalTotal)}",
                        color = EmeraldGlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCheckoutSheet = false
                        onCheckout(discountVal, payMethod, printReceipt)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("အတည်ပြုမည်", color = ObsidionBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutSheet = false }) {
                    Text("မလုပ်တော့ပါ", color = TextSecondary)
                }
            }
        )
    }

    if (showTransferDialog) {
        val freeTables = allTables.filter { !it.isOccupied && it.id != table.id }
        AlertDialog(
            onDismissRequest = { showTransferDialog = false },
            containerColor = SurfaceCard,
            title = { Text("ဘယ်စားပွဲသို့ ပြောင်းမလဲ?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                if (freeTables.isEmpty()) {
                    Text("လွတ်နေသော စားပွဲမရှိပါ", color = TextSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        freeTables.forEach { target ->
                            Button(
                                onClick = {
                                    showTransferDialog = false
                                    onTransferTable(target)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated)
                            ) {
                                Text("${target.name} (${target.tableType})", color = EmeraldGlow)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showTransferDialog = false }) {
                    Text("ပိတ်မည်", color = TextSecondary)
                }
            }
        )
    }
}
