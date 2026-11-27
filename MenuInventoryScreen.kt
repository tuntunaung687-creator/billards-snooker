package com.cornerpocket.pos.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cornerpocket.pos.data.ProductEntity
import com.cornerpocket.pos.ui.theme.*
import com.cornerpocket.pos.util.BillingEngine

@Composable
fun MenuInventoryScreen(
    products: List<ProductEntity>,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit
) {
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidionBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProduct = null
                    showDialog = true
                },
                containerColor = EmeraldPrimary,
                contentColor = ObsidionBg
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Product")
            }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("အစားအသောက်နှင့် စတော့စာရင်း", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            items(products, key = { it.id }) { prod ->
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                "${prod.category} • လက်ကျန်: ${prod.stock} ခု",
                                color = if (prod.stock <= 5) CrimsonAlert else TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            BillingEngine.formatMmk(prod.price),
                            color = GoldAccent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        IconButton(onClick = {
                            editingProduct = prod
                            showDialog = true
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = EmeraldGlow)
                        }
                        IconButton(onClick = { onDeleteProduct(prod) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var name by remember { mutableStateOf(editingProduct?.name ?: "") }
        var category by remember { mutableStateOf(editingProduct?.category ?: "Drinks") }
        var priceStr by remember { mutableStateOf(editingProduct?.price?.toString() ?: "2000") }
        var stockStr by remember { mutableStateOf(editingProduct?.stock?.toString() ?: "20") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = SurfaceCard,
            title = { Text(if (editingProduct == null) "ပစ္စည်းအသစ်ထည့်မည်" else "ပစ္စည်းပြင်ဆင်မည်", color = EmeraldGlow) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ပစ္စည်းအမည်") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Drinks", "Snacks", "Gear").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 11.sp) })
                        }
                    }
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it.filter { c -> c.isDigit() } },
                        label = { Text("ဈေးနှုန်း (Ks)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = stockStr,
                        onValueChange = { stockStr = it.filter { c -> c.isDigit() } },
                        label = { Text("လက်ကျန်အရေအတွက်") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveProduct(
                                ProductEntity(
                                    id = editingProduct?.id ?: 0,
                                    name = name.trim(),
                                    category = category,
                                    price = priceStr.toIntOrNull() ?: 0,
                                    stock = stockStr.toIntOrNull() ?: 0
                                )
                            )
                            showDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("သိမ်းမည်", color = ObsidionBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("ပိတ်မည်", color = TextSecondary) }
            }
        )
    }
}
