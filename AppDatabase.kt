package com.cornerpocket.pos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BilliardTableEntity::class,
        ProductEntity::class,
        TableOrderEntity::class,
        BillEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tableDao(): TableDao
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao
    abstract fun billDao(): BillDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "corner_pocket_pos_clean.db"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val tableDao = database.tableDao()
                    val productDao = database.productDao()

                    tableDao.insertTable(BilliardTableEntity(name = "Table 01", tableType = "Snooker 12ft", hourlyRate = 6000, markerFeePerHour = 1500))
                    tableDao.insertTable(BilliardTableEntity(name = "Table 02", tableType = "Snooker 10ft", hourlyRate = 5000, markerFeePerHour = 1000))
                    tableDao.insertTable(BilliardTableEntity(name = "Table 03", tableType = "Snooker 10ft", hourlyRate = 5000, markerFeePerHour = 1000))
                    tableDao.insertTable(BilliardTableEntity(name = "Table 04", tableType = "Pool 9ft VIP", hourlyRate = 4000, markerFeePerHour = 1000))
                    tableDao.insertTable(BilliardTableEntity(name = "Table 05", tableType = "Pool 9ft", hourlyRate = 3500, markerFeePerHour = 1000))
                    tableDao.insertTable(BilliardTableEntity(name = "Table 06", tableType = "Pool 9ft", hourlyRate = 3500, markerFeePerHour = 1000))

                    productDao.insertProduct(ProductEntity(name = "Red Bull / Shark", category = "Drinks", price = 2500, stock = 48))
                    productDao.insertProduct(ProductEntity(name = "Purified Water 1L", category = "Drinks", price = 800, stock = 100))
                    productDao.insertProduct(ProductEntity(name = "Iced Americano", category = "Drinks", price = 3000, stock = 30))
                    productDao.insertProduct(ProductEntity(name = "Coca-Cola / Sprite", category = "Drinks", price = 1500, stock = 60))
                    productDao.insertProduct(ProductEntity(name = "Fried Chicken & Fries", category = "Snacks", price = 6500, stock = 20))
                    productDao.insertProduct(ProductEntity(name = "Sunflower Seeds", category = "Snacks", price = 1500, stock = 40))
                    productDao.insertProduct(ProductEntity(name = "Master Chalk", category = "Gear", price = 1500, stock = 35))
                    productDao.insertProduct(ProductEntity(name = "Cue Glove", category = "Gear", price = 5000, stock = 15))
                }
            }
        }
    }
}
