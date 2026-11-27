package com.cornerpocket.pos.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cornerpocket.pos.data.BilliardTableEntity
import com.cornerpocket.pos.data.PosSettings
import com.cornerpocket.pos.ui.theme.*
import com.cornerpocket.pos.util.BillingEngine

@Composable
fun SettingsClubScreen(
    settings: PosSettings,
    tables: List<BilliardTableEntity>,
    onSaveSettings: (PosSettings) -> Unit,
    onSaveTable: (BilliardTableEntity) -> Unit,
    onDeleteTable: (BilliardTableEntity) -> Unit
) {
    var clubName by remember(settings) { mutableStateOf(settings.clubName) }
    var clubSub by remember(settings) { mutableStateOf(settings.clubSubtitle) }
    var markers by remember(settings) { mutableStateOf(settings.markersList) }
    var webhook by remember(settings) { mutableStateOf(settings.webhookUrl) }
    var printerMac by remember(settings) { mutableStateOf(settings.printerMac) }
    var minMinStr by remember(settings) { mutableStateOf(settings.minChargeMinutes.toString()) }

    var showAddTable by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("ဆိုင်နှင့် စနစ်ဆက်တင်များ", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = clubName, onValueChange = { clubName = it }, label = { Text("ဆိုင်အမည်") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = clubSub, onValueChange = { clubSub = it }, label = { Text("လိပ်စာ / ဖုန်းနံပါတ်") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = markers, onValueChange = { markers = it }, label = { Text("Marker အမည်များ (ကော်မာခံရေးပါ)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = minMinStr,
                        onValueChange = { minMinStr = it.filter { c -> c.isDigit() } },
                        label = { Text("အနည်းဆုံး တွက်ချက်မည့် မိနစ် (Min Charge)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = webhook,
                        onValueChange = { webhook = it },
                        label = { Text("Google Apps Script Webhook URL (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = printerMac,
                        onValueChange = { printerMac = it },
                        label = { Text("Bluetooth Thermal Printer MAC") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveSettings(
                                PosSettings(
                                    clubName = clubName.trim(),
                                    clubSubtitle = clubSub.trim(),
                                    markersList = markers.trim(),
                                    webhookUrl = webhook.trim(),
                                    minChargeMinutes = minMinStr.toIntOrNull() ?: 15,
                                    printerMac = printerMac.trim()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("Settings သိမ်းဆည်းမည်", color = ObsidionBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("စားပွဲများ စီမံရန် (${tables.size})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                FilledTonalButton(onClick = { showAddTable = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("စားပွဲသစ်ထည့်")
                }
            }
        }

        items(tables, key = { it.id }) { t ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(t.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${t.tableType} • ${BillingEngine.formatMmk(t.hourlyRate)}/hr", color = TextSecondary, fontSize = 12.sp)
                    }
                    IconButton(onClick = { onDeleteTable(t) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                    }
                }
            }
        }
    }

    if (showAddTable) {
        var tName by remember { mutableStateOf("Table 0${tables.size + 1}") }
        var tType by remember { mutableStateOf("Snooker 10ft") }
        var tRate by remember { mutableStateOf("5000") }
        var mRate by remember { mutableStateOf("1000") }

        AlertDialog(
            onDismissRequest = { showAddTable = false },
            containerColor = SurfaceCard,
            title = { Text("စားပွဲအသစ် ထည့်မည်", color = EmeraldGlow) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tName, onValueChange = { tName = it }, label = { Text("စားပွဲအမည်") })
                    OutlinedTextField(value = tType, onValueChange = { tType = it }, label = { Text("အမျိုးအစား (Snooker 10ft / Pool 9ft)") })
                    OutlinedTextField(value = tRate, onValueChange = { tRate = it.filter { c -> c.isDigit() } }, label = { Text("၁ နာရီ နှုန်းထား (Ks)") })
                    OutlinedTextField(value = mRate, onValueChange = { mRate = it.filter { c -> c.isDigit() } }, label = { Text("Marker ၁ နာရီ နှုန်းထား (Ks)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tName.isNotBlank()) {
                            onSaveTable(
                                BilliardTableEntity(
                                    name = tName.trim(),
                                    tableType = tType.trim(),
                                    hourlyRate = tRate.toIntOrNull() ?: 4000,
                                    markerFeePerHour = mRate.toIntOrNull() ?: 1000
                                )
                            )
                            showAddTable = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("ထည့်မည်", color = ObsidionBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTable = false }) { Text("ပိတ်မည်", color = TextSecondary) }
            }
        )
    }
}
