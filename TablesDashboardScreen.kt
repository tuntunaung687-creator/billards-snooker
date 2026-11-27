package com.cornerpocket.pos.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cornerpocket.pos.data.BilliardTableEntity
import com.cornerpocket.pos.data.PosSettings
import com.cornerpocket.pos.data.TableOrderEntity
import com.cornerpocket.pos.ui.theme.*
import com.cornerpocket.pos.util.BillingEngine

@Composable
fun TablesDashboardScreen(
    tables: List<BilliardTableEntity>,
    allOrders: List<TableOrderEntity>,
    settings: PosSettings,
    nowMillis: Long,
    onSelectTable: (BilliardTableEntity) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 165.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(tables, key = { it.id }) { table ->
            val tableOrders = allOrders.filter { it.tableId == table.id }
            val fbTotal = tableOrders.sumOf { it.unitPrice * it.quantity }
            val elapsedMin = if (table.isOccupied) {
                BillingEngine.calculateElapsedMinutes(table.startTimeMillis, nowMillis)
            } else 0
            val tableFee = if (table.isOccupied) {
                BillingEngine.calculateTableFee(elapsedMin, table.hourlyRate, settings.minChargeMinutes)
            } else 0
            val markerFee = if (table.isOccupied) {
                BillingEngine.calculateMarkerFee(elapsedMin, table.markerName, table.markerFeePerHour)
            } else 0
            val currentTotal = tableFee + markerFee + fbTotal

            val cardBorder = if (table.isOccupied) EmeraldPrimary else BorderSubtle
            val cardBg = if (table.isOccupied) Color(0xFF102A22) else SurfaceCard

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectTable(table) },
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = BorderStroke(if (table.isOccupied) 1.5.dp else 1.dp, cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = table.name,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (table.isOccupied) EmeraldPrimary.copy(alpha = 0.2f) else SurfaceElevated
                        ) {
                            Text(
                                text = if (table.isOccupied) "IN PLAY" else "FREE",
                                color = if (table.isOccupied) EmeraldGlow else TextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = "${table.tableType} • ${BillingEngine.formatMmk(table.hourlyRate)}/hr",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    if (table.isOccupied) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = BillingEngine.formatLiveStopwatch(table.startTimeMillis, nowMillis),
                                color = GoldAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp
                            )
                        }

                        if (table.markerName.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = EmeraldGlow,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Marker: ${table.markerName}",
                                    color = EmeraldGlow,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        HorizontalDivider(color = BorderSubtle)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ကျသင့်ငွေ", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                text = BillingEngine.formatMmk(currentTotal),
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    } else {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onSelectTable(table) },
                            modifier = Modifier.fillMaxWidth().height(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("စားပွဲဖွင့်မည်", color = EmeraldGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
