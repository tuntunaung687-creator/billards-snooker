package com.cornerpocket.pos.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cornerpocket.pos.data.BilliardTableEntity
import com.cornerpocket.pos.ui.theme.*
import com.cornerpocket.pos.util.BillingEngine
import kotlinx.coroutines.flow.collectLatest

enum class NavTab(val label: String) {
    TABLES("စားပွဲများ"),
    MENU("မီနူး & စတော့"),
    REPORTS("လချုပ် / ဝင်ငွေ"),
    SETTINGS("ဆက်တင်")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosApp(vm: PosViewModel = viewModel()) {
    val tables by vm.tables.collectAsState()
    val products by vm.products.collectAsState()
    val allOrders by vm.allOrders.collectAsState()
    val bills by vm.bills.collectAsState()
    val settings by vm.settings.collectAsState()
    val nowMillis by vm.nowMillis.collectAsState()

    var currentTab by remember { mutableStateOf(NavTab.TABLES) }
    var selectedTableId by remember { mutableStateOf<Int?>(null) }
    var receiptDialogText by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.toastMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeTablesCount = tables.count { it.isOccupied }
    val liveRunningRevenue = tables.filter { it.isOccupied }.sumOf { t ->
        val min = BillingEngine.calculateElapsedMinutes(t.startTimeMillis, nowMillis)
        val tFee = BillingEngine.calculateTableFee(min, t.hourlyRate, settings.minChargeMinutes)
        val mFee = BillingEngine.calculateMarkerFee(min, t.markerName, t.markerFeePerHour)
        val fb = allOrders.filter { it.tableId == t.id }.sumOf { it.unitPrice * it.quantity }
        tFee + mFee + fb
    }

    Scaffold(
        containerColor = ObsidionBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0B241D), ObsidionBg)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = settings.clubName,
                            color = EmeraldGlow,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = settings.clubSubtitle,
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Surface(
                        color = SurfaceElevated,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "LIVE: $activeTablesCount / ${tables.size} စားပွဲ",
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = BillingEngine.formatMmk(liveRunningRevenue),
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceCard,
                contentColor = TextPrimary,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == NavTab.TABLES,
                    onClick = {
                        selectedTableId = null
                        currentTab = NavTab.TABLES
                    },
                    icon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
                    label = { Text(NavTab.TABLES.label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ObsidionBg,
                        selectedTextColor = EmeraldGlow,
                        indicatorColor = EmeraldPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.MENU,
                    onClick = {
                        selectedTableId = null
                        currentTab = NavTab.MENU
                    },
                    icon = { Icon(Icons.Rounded.LocalCafe, contentDescription = null) },
                    label = { Text(NavTab.MENU.label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ObsidionBg,
                        selectedTextColor = EmeraldGlow,
                        indicatorColor = EmeraldPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.REPORTS,
                    onClick = {
                        selectedTableId = null
                        currentTab = NavTab.REPORTS
                    },
                    icon = { Icon(Icons.Rounded.Insights, contentDescription = null) },
                    label = { Text(NavTab.REPORTS.label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ObsidionBg,
                        selectedTextColor = EmeraldGlow,
                        indicatorColor = EmeraldPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.SETTINGS,
                    onClick = {
                        selectedTableId = null
                        currentTab = NavTab.SETTINGS
                    },
                    icon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                    label = { Text(NavTab.SETTINGS.label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ObsidionBg,
                        selectedTextColor = EmeraldGlow,
                        indicatorColor = EmeraldPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val selectedTable: BilliardTableEntity? = tables.find { it.id == selectedTableId }
            if (selectedTable != null) {
                TableDetailScreen(
                    table = selectedTable,
                    allTables = tables,
                    products = products,
                    orders = allOrders.filter { it.tableId == selectedTable.id },
                    settings = settings,
                    nowMillis = nowMillis,
                    onBack = { selectedTableId = null },
                    onStartSession = { marker, note -> vm.startTableSession(selectedTable, marker, note) },
                    onChangeMarker = { marker -> vm.updateTableMarker(selectedTable, marker) },
                    onAddProduct = { prod -> vm.addProductToTable(selectedTable.id, prod) },
                    onDecreaseOrder = { ord -> vm.decreaseOrderQuantity(ord) },
                    onTransferTable = { target ->
                        vm.transferTable(selectedTable, target)
                        selectedTableId = target.id
                    },
                    onCheckout = { discount, payMethod, shouldPrint ->
                        vm.checkoutTable(selectedTable, discount, payMethod, shouldPrint) { receipt ->
                            selectedTableId = null
                            receiptDialogText = receipt
                        }
                    }
                )
            } else {
                when (currentTab) {
                    NavTab.TABLES -> TablesDashboardScreen(
                        tables = tables,
                        allOrders = allOrders,
                        settings = settings,
                        nowMillis = nowMillis,
                        onSelectTable = { selectedTableId = it.id }
                    )
                    NavTab.MENU -> MenuInventoryScreen(
                        products = products,
                        onSaveProduct = { vm.addOrUpdateProduct(it) },
                        onDeleteProduct = { vm.deleteProduct(it) }
                    )
                    NavTab.REPORTS -> ReportsAnalyticsScreen(
                        bills = bills
                    )
                    NavTab.SETTINGS -> SettingsClubScreen(
                        settings = settings,
                        tables = tables,
                        onSaveSettings = { vm.saveSettings(it) },
                        onSaveTable = { vm.addOrUpdateTable(it) },
                        onDeleteTable = { vm.deleteTable(it) }
                    )
                }
            }
        }
    }

    if (receiptDialogText != null) {
        AlertDialog(
            onDismissRequest = { receiptDialogText = null },
            containerColor = SurfaceCard,
            title = { Text("ဘေလ်ပြေစာ (Receipt)", color = EmeraldGlow, fontWeight = FontWeight.Bold) },
            text = {
                Surface(
                    color = ObsidionBg,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = receiptDialogText ?: "",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { receiptDialogText = null },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("ပိတ်မည်", color = ObsidionBg, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
