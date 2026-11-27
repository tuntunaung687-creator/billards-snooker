package com.cornerpocket.pos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "billiard_tables")
data class BilliardTableEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val tableType: String,
    val hourlyRate: Int,
    val isOccupied: Boolean = false,
    val startTimeMillis: Long = 0L,
    val markerName: String = "",
    val markerFeePerHour: Int = 1000,
    val customerNote: String = ""
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val price: Int,
    val stock: Int
)

@Entity(tableName = "table_orders")
data class TableOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tableId: Int,
    val productId: Int,
    val productName: String,
    val unitPrice: Int,
    val quantity: Int
)

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val billNo: String,
    val tableName: String,
    val durationMinutes: Int,
    val tableFee: Int,
    val markerName: String,
    val markerFee: Int,
    val fbTotal: Int,
    val discount: Int,
    val grandTotal: Int,
    val paymentMethod: String,
    val closedAtMillis: Long,
    val syncedToCloud: Boolean = false
)
