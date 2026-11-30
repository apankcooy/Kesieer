package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.PrinterSettingDao
import com.example.data.dao.ProductDao
import com.example.data.dao.TransactionDao
import com.example.data.model.PrinterSettingEntity
import com.example.data.model.Product
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionItemEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Product::class,
        TransactionEntity::class,
        TransactionItemEntity::class,
        PrinterSettingEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PosDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun transactionDao(): TransactionDao
    abstract fun printerSettingDao(): PrinterSettingDao

    companion object {
        @Volatile
        private var INSTANCE: PosDatabase? = null

        fun getInstance(context: Context): PosDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PosDatabase::class.java,
                    "kedai_mama_afnan_pos.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Seed initial products and printer settings asynchronously
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getInstance(context)
                                database.seedInitialData()
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun seedInitialData() {
        val now = System.currentTimeMillis()
        val sampleProducts = listOf(
            // Makanan
            Product(
                name = "Nasi Goreng Spesial Mama",
                sellingPrice = 18000,
                costPrice = 11000,
                stock = 50,
                unit = "Porsi",
                category = "Makanan",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Ayam Geprek Sambal Bawang",
                sellingPrice = 17000,
                costPrice = 10500,
                stock = 40,
                unit = "Porsi",
                category = "Makanan",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Mie Goreng / Rebus Telur",
                sellingPrice = 13000,
                costPrice = 7500,
                stock = 60,
                unit = "Porsi",
                category = "Makanan",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Nasi Uduk Komplit",
                sellingPrice = 15000,
                costPrice = 9000,
                stock = 35,
                unit = "Porsi",
                category = "Makanan",
                createdAt = now,
                updatedAt = now
            ),

            // Minuman
            Product(
                name = "Es Teh Manis Segar",
                sellingPrice = 5000,
                costPrice = 2000,
                stock = 100,
                unit = "Cup",
                category = "Minuman",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Es Jeruk Peras",
                sellingPrice = 7000,
                costPrice = 3500,
                stock = 80,
                unit = "Cup",
                category = "Minuman",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Kopi Susu Aren Mama",
                sellingPrice = 12000,
                costPrice = 6000,
                stock = 50,
                unit = "Cup",
                category = "Minuman",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Air Mineral 600ml",
                sellingPrice = 4000,
                costPrice = 2500,
                stock = 90,
                unit = "Btl",
                category = "Minuman",
                createdAt = now,
                updatedAt = now
            ),

            // Sembako
            Product(
                name = "Beras Premium Ramos 5kg",
                sellingPrice = 72000,
                costPrice = 64000,
                stock = 25,
                unit = "Karung",
                category = "Sembako",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Minyak Goreng Refill 1L",
                sellingPrice = 18500,
                costPrice = 16000,
                stock = 45,
                unit = "Pch",
                category = "Sembako",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Gula Pasir Kristal 1kg",
                sellingPrice = 17500,
                costPrice = 15000,
                stock = 40,
                unit = "Kg",
                category = "Sembako",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Telur Ayam Negeri 1kg",
                sellingPrice = 29000,
                costPrice = 25500,
                stock = 30,
                unit = "Kg",
                category = "Sembako",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Tepung Terigu Segitiga 1kg",
                sellingPrice = 12500,
                costPrice = 10500,
                stock = 35,
                unit = "Bks",
                category = "Sembako",
                createdAt = now,
                updatedAt = now
            ),

            // Snack & Lainnya
            Product(
                name = "Kerupuk Kaleng Renyah",
                sellingPrice = 2000,
                costPrice = 1000,
                stock = 120,
                unit = "Pcs",
                category = "Snack",
                createdAt = now,
                updatedAt = now
            ),
            Product(
                name = "Gorengan Bakwan / Tahu (3 pcs)",
                sellingPrice = 5000,
                costPrice = 2500,
                stock = 50,
                unit = "Porsi",
                category = "Snack",
                createdAt = now,
                updatedAt = now
            )
        )

        productDao().insertAll(sampleProducts)

        // Seed initial printer settings
        val initialPrinterSetting = PrinterSettingEntity(
            id = 1,
            printerName = null,
            printerAddress = null,
            paperSize = 58,
            isConnected = false,
            storeName = "KEDAI MAMA AFNAN",
            storeAddress = "Spesial Makanan & Sembako Murah",
            storePhone = "0812-3456-7890",
            footerMessage = "Terima kasih sudah belanja di Kedai Mama Afnan"
        )
        printerSettingDao().insertOrUpdate(initialPrinterSetting)
    }
}
