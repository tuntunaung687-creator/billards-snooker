package com.cornerpocket.pos.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TableDao {
    @Query("SELECT * FROM billiard_tables ORDER BY id ASC")
    fun observeTables(): Flow<List<BilliardTableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTable(table: BilliardTableEntity)

    @Update
    suspend fun updateTable(table: BilliardTableEntity)

    @Delete
    suspend fun deleteTable(table: BilliardTableEntity)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY category ASC, name ASC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM table_orders")
    fun observeAllOrders(): Flow<List<TableOrderEntity>>

    @Query("SELECT * FROM table_orders WHERE tableId = :tableId")
    suspend fun getOrdersForTable(tableId: Int): List<TableOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: TableOrderEntity)

    @Update
    suspend fun updateOrder(order: TableOrderEntity)

    @Delete
    suspend fun deleteOrder(order: TableOrderEntity)

    @Query("DELETE FROM table_orders WHERE tableId = :tableId")
    suspend fun clearOrdersForTable(tableId: Int)
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills ORDER BY closedAtMillis DESC")
    fun observeBills(): Flow<List<BillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity)
}
