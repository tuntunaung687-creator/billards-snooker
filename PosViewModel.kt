package com.cornerpocket.pos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cornerpocket.pos.data.*
import com.cornerpocket.pos.print.EscPosPrinter
import com.cornerpocket.pos.util.BillingEngine
import com.cornerpocket.pos.util.WebhookSync
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PosViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val tableDao = db.tableDao()
    private val productDao = db.productDao()
    private val orderDao = db.orderDao()
    private val billDao = db.billDao()
    private val settingsStore = SettingsStore(application)

    val tables: StateFlow<List<BilliardTableEntity>> = tableDao.observeTables()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<ProductEntity>> = productDao.observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<TableOrderEntity>> = orderDao.observeAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bills: StateFlow<List<BillEntity>> = billDao.observeBills()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<PosSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PosSettings())

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    fun startTableSession(table: BilliardTableEntity, markerName: String, note: String) {
        viewModelScope.launch {
            tableDao.updateTable(
                table.copy(
                    isOccupied = true,
                    startTimeMillis = System.currentTimeMillis(),
                    markerName = markerName.trim(),
                    customerNote = note.trim()
                )
            )
            _toastMessage.emit("${table.name} စတင်ဖွင့်လှစ်လိုက်ပါပြီ")
        }
    }

    fun updateTableMarker(table: BilliardTableEntity, markerName: String) {
        viewModelScope.launch {
            tableDao.updateTable(table.copy(markerName = markerName.trim()))
        }
    }

    fun addProductToTable(tableId: Int, product: ProductEntity) {
        viewModelScope.launch {
            val currentOrders = orderDao.getOrdersForTable(tableId)
            val existing = currentOrders.find { it.productId == product.id }
            if (existing != null) {
                orderDao.updateOrder(existing.copy(quantity = existing.quantity + 1))
            } else {
                orderDao.insertOrder(
                    TableOrderEntity(
                        tableId = tableId,
                        productId = product.id,
                        productName = product.name,
                        unitPrice = product.price,
                        quantity = 1
                    )
                )
            }
            if (product.stock > 0) {
                productDao.updateProduct(product.copy(stock = product.stock - 1))
            }
        }
    }

    fun decreaseOrderQuantity(order: TableOrderEntity) {
        viewModelScope.launch {
            if (order.quantity > 1) {
                orderDao.updateOrder(order.copy(quantity = order.quantity - 1))
            } else {
                orderDao.deleteOrder(order)
            }
        }
    }

    fun transferTable(fromTable: BilliardTableEntity, toTable: BilliardTableEntity) {
        viewModelScope.launch {
            if (!fromTable.isOccupied || toTable.isOccupied) return@launch
            val orders = orderDao.getOrdersForTable(fromTable.id)
            orders.forEach { order ->
                orderDao.insertOrder(order.copy(id = 0, tableId = toTable.id))
            }
            orderDao.clearOrdersForTable(fromTable.id)

            tableDao.updateTable(
                toTable.copy(
                    isOccupied = true,
                    startTimeMillis = fromTable.startTimeMillis,
                    markerName = fromTable.markerName,
                    customerNote = fromTable.customerNote
                )
            )
            tableDao.updateTable(
                fromTable.copy(
                    isOccupied = false,
                    startTimeMillis = 0L,
                    markerName = "",
                    customerNote = ""
                )
            )
            _toastMessage.emit("${fromTable.name} မှ ${toTable.name} သို့ ပြောင်းရွှေ့ပြီးပါပြီ")
        }
    }

    fun checkoutTable(
        table: BilliardTableEntity,
        discount: Int,
        paymentMethod: String,
        printReceipt: Boolean,
        onCompleted: (String) -> Unit
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val currentSettings = settings.value
            val elapsedMin = BillingEngine.calculateElapsedMinutes(table.startTimeMillis, now)
            val tableFee = BillingEngine.calculateTableFee(elapsedMin, table.hourlyRate, currentSettings.minChargeMinutes)
            val markerFee = BillingEngine.calculateMarkerFee(elapsedMin, table.markerName, table.markerFeePerHour)
            val orders = orderDao.getOrdersForTable(table.id)
            val fbTotal = orders.sumOf { it.unitPrice * it.quantity }
            val grandTotal = (tableFee + markerFee + fbTotal - discount).coerceAtLeast(0)

            val billNo = "CP-" + SimpleDateFormat("yyMMdd-HHmmss", Locale.US).format(Date(now))
            val bill = BillEntity(
                billNo = billNo,
                tableName = table.name,
                durationMinutes = elapsedMin,
                tableFee = tableFee,
                markerName = table.markerName,
                markerFee = markerFee,
                fbTotal = fbTotal,
                discount = discount,
                grandTotal = grandTotal,
                paymentMethod = paymentMethod,
                closedAtMillis = now
            )

            val synced = WebhookSync.pushBillToGoogleSheets(currentSettings.webhookUrl, bill)
            billDao.insertBill(bill.copy(syncedToCloud = synced))

            val receiptPreview = EscPosPrinter.buildReceiptText(
                clubName = currentSettings.clubName,
                clubSubtitle = currentSettings.clubSubtitle,
                bill = bill,
                orders = orders
            )

            if (printReceipt && currentSettings.printerMac.isNotBlank()) {
                EscPosPrinter.printViaBluetooth(getApplication(), currentSettings.printerMac, receiptPreview)
            }

            orderDao.clearOrdersForTable(table.id)
            tableDao.updateTable(
                table.copy(
                    isOccupied = false,
                    startTimeMillis = 0L,
                    markerName = "",
                    customerNote = ""
                )
            )
            _toastMessage.emit("ဘေလ်သိမ်းဆည်းပြီးပါပြီ (${BillingEngine.formatMmk(grandTotal)})")
            onCompleted(receiptPreview)
        }
    }

    fun addOrUpdateTable(table: BilliardTableEntity) {
        viewModelScope.launch {
            if (table.id == 0) tableDao.insertTable(table) else tableDao.updateTable(table)
            _toastMessage.emit("စားပွဲအချက်အလက် သိမ်းဆည်းပြီးပါပြီ")
        }
    }

    fun deleteTable(table: BilliardTableEntity) {
        viewModelScope.launch {
            if (!table.isOccupied) {
                tableDao.deleteTable(table)
                _toastMessage.emit("စားပွဲဖျက်ပြီးပါပြီ")
            } else {
                _toastMessage.emit("ကစားနေဆဲစားပွဲကို ဖျက်၍မရပါ")
            }
        }
    }

    fun addOrUpdateProduct(product: ProductEntity) {
        viewModelScope.launch {
            if (product.id == 0) productDao.insertProduct(product) else productDao.updateProduct(product)
            _toastMessage.emit("ပစ္စည်းစာရင်း သိမ်းဆည်းပြီးပါပြီ")
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            productDao.deleteProduct(product)
            _toastMessage.emit("ပစ္စည်းဖျက်ပြီးပါပြီ")
        }
    }

    fun saveSettings(newSettings: PosSettings) {
        viewModelScope.launch {
            settingsStore.saveSettings(newSettings)
            _toastMessage.emit("Settings သိမ်းဆည်းပြီးပါပြီ")
        }
    }
}
