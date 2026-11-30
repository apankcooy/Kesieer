package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.database.PosDatabase
import com.example.data.dao.PrinterSettingDao
import com.example.data.dao.ProductDao
import com.example.data.dao.TransactionDao
import com.example.data.model.PrinterSettingEntity
import com.example.data.model.Product
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionItemEntity
import com.example.data.model.TransactionWithItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PosRepository(
    private val database: PosDatabase,
    private val productDao: ProductDao,
    private val transactionDao: TransactionDao,
    private val printerSettingDao: PrinterSettingDao
) {
    // Products
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val allCategories: Flow<List<String>> = productDao.getAllCategories()

    fun searchProducts(query: String): Flow<List<Product>> = productDao.searchProducts(query)

    fun getProductsByCategory(category: String): Flow<List<Product>> = productDao.getProductsByCategory(category)

    suspend fun insertProduct(product: Product): Long = withContext(Dispatchers.IO) {
        val productWithId = if (product.id <= 0) {
            val nextId = getNextAvailableProductId()
            product.copy(id = nextId)
        } else {
            product
        }
        productDao.insertProduct(productWithId)
    }

    suspend fun updateProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.updateProduct(product.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.deleteProduct(product)
    }

    suspend fun deleteProductById(id: Long) = withContext(Dispatchers.IO) {
        productDao.deleteProductById(id)
    }

    suspend fun reassignCategory(oldCategory: String, newCategory: String) = withContext(Dispatchers.IO) {
        productDao.reassignCategory(oldCategory, newCategory)
    }

    suspend fun deleteProductsByCategory(category: String) = withContext(Dispatchers.IO) {
        productDao.deleteProductsByCategory(category)
    }

    suspend fun getNextAvailableProductId(): Long = withContext(Dispatchers.IO) {
        val existingIds = productDao.getAllProductIds()
        var candidate: Long = 1L
        for (id in existingIds) {
            if (id == candidate) {
                candidate++
            } else if (id > candidate) {
                break
            }
        }
        candidate
    }

    suspend fun addStock(id: Long, quantity: Int) = withContext(Dispatchers.IO) {
        productDao.addStock(id, quantity)
    }

    suspend fun ensureDefaultProductsExist(context: android.content.Context) = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences("pos_app_prefs", android.content.Context.MODE_PRIVATE)
        val hasInitialized = prefs.getBoolean("has_initialized_products", false)
        if (!hasInitialized) {
            val count = productDao.getProductCount()
            if (count == 0) {
                val now = System.currentTimeMillis()
                val sampleProducts = listOf(
                    Product(name = "Nasi Goreng Spesial Mama", sellingPrice = 18000, costPrice = 11000, stock = 50, unit = "Porsi", category = "Makanan", createdAt = now, updatedAt = now),
                    Product(name = "Ayam Geprek Sambal Bawang", sellingPrice = 17000, costPrice = 10500, stock = 40, unit = "Porsi", category = "Makanan", createdAt = now, updatedAt = now),
                    Product(name = "Mie Goreng / Rebus Telur", sellingPrice = 13000, costPrice = 7500, stock = 60, unit = "Porsi", category = "Makanan", createdAt = now, updatedAt = now),
                    Product(name = "Nasi Uduk Komplit", sellingPrice = 15000, costPrice = 9000, stock = 35, unit = "Porsi", category = "Makanan", createdAt = now, updatedAt = now),
                    Product(name = "Es Teh Manis Segar", sellingPrice = 5000, costPrice = 2000, stock = 100, unit = "Cup", category = "Minuman", createdAt = now, updatedAt = now),
                    Product(name = "Es Jeruk Peras", sellingPrice = 7000, costPrice = 3500, stock = 80, unit = "Cup", category = "Minuman", createdAt = now, updatedAt = now),
                    Product(name = "Kopi Susu Aren Mama", sellingPrice = 12000, costPrice = 6000, stock = 50, unit = "Cup", category = "Minuman", createdAt = now, updatedAt = now),
                    Product(name = "Air Mineral 600ml", sellingPrice = 4000, costPrice = 2500, stock = 90, unit = "Btl", category = "Minuman", createdAt = now, updatedAt = now),
                    Product(name = "Beras Premium Ramos 5kg", sellingPrice = 72000, costPrice = 64000, stock = 25, unit = "Karung", category = "Sembako", createdAt = now, updatedAt = now),
                    Product(name = "Minyak Goreng Refill 1L", sellingPrice = 18500, costPrice = 16000, stock = 45, unit = "Pch", category = "Sembako", createdAt = now, updatedAt = now),
                    Product(name = "Gula Pasir Kristal 1kg", sellingPrice = 17500, costPrice = 15000, stock = 40, unit = "Kg", category = "Sembako", createdAt = now, updatedAt = now),
                    Product(name = "Telur Ayam Negeri 1kg", sellingPrice = 29000, costPrice = 25500, stock = 30, unit = "Kg", category = "Sembako", createdAt = now, updatedAt = now),
                    Product(name = "Kerupuk Kaleng Renyah", sellingPrice = 2000, costPrice = 1000, stock = 120, unit = "Pcs", category = "Snack", createdAt = now, updatedAt = now),
                    Product(name = "Gorengan Bakwan / Tahu (3 pcs)", sellingPrice = 5000, costPrice = 2500, stock = 50, unit = "Porsi", category = "Snack", createdAt = now, updatedAt = now)
                )
                productDao.insertAll(sampleProducts)
            }
            prefs.edit().putBoolean("has_initialized_products", true).apply()
        }
    }

    // Transactions
    val allTransactions: Flow<List<TransactionWithItems>> = transactionDao.getAllTransactionsWithItems()

    fun getTransactionById(id: Long): Flow<TransactionWithItems?> = transactionDao.getTransactionWithItemsById(id)

    suspend fun getTransactionByIdDirect(id: Long): TransactionWithItems? = withContext(Dispatchers.IO) {
        transactionDao.getTransactionWithItemsByIdDirect(id)
    }

    fun getTransactionsBetween(startTime: Long, endTime: Long): Flow<List<TransactionWithItems>> =
        transactionDao.getTransactionsBetween(startTime, endTime)

    /**
     * Process and commit sale transaction atomically with stock reduction.
     */
    suspend fun processTransaction(
        customerName: String,
        subtotal: Long,
        discount: Long,
        shippingFee: Long,
        total: Long,
        payment: Long,
        change: Long,
        paymentMethod: String,
        notes: String,
        items: List<CartItem>
    ): TransactionWithItems = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault())
        val trxNumber = "TRX-${dateFormat.format(Date(now))}"

        val entity = TransactionEntity(
            transactionNumber = trxNumber,
            customerName = customerName.ifBlank { "Pelanggan Umum" },
            transactionDate = now,
            subtotal = subtotal,
            discount = discount,
            shippingFee = shippingFee,
            total = total,
            payment = payment,
            change = change,
            paymentMethod = paymentMethod,
            notes = notes
        )

        val trxId = transactionDao.insertTransaction(entity)

        val itemEntities = items.map { cartItem ->
            // Reduce stock for products that have an id
            cartItem.product.id.let { pId ->
                if (pId > 0) {
                    productDao.reduceStock(pId, cartItem.quantity, now)
                }
            }
            TransactionItemEntity(
                transactionId = trxId,
                productId = if (cartItem.product.id > 0) cartItem.product.id else null,
                productName = cartItem.product.name,
                costPrice = cartItem.product.costPrice,
                price = cartItem.product.sellingPrice,
                quantity = cartItem.quantity,
                subtotal = cartItem.product.sellingPrice * cartItem.quantity,
                unit = cartItem.product.unit
            )
        }

        transactionDao.insertTransactionItems(itemEntities)

        TransactionWithItems(
            transaction = entity.copy(id = trxId),
            items = itemEntities
        )
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) {
        deleteTransactionWithStockRestore(transaction.id, restoreStock = true)
    }

    /**
     * Delete transaction and optionally restore inventory stock for all products sold.
     */
    suspend fun deleteTransactionWithStockRestore(
        transactionId: Long,
        restoreStock: Boolean = true
    ) = withContext(Dispatchers.IO) {
        val items = transactionDao.getItemsForTransaction(transactionId)
        val now = System.currentTimeMillis()

        if (restoreStock) {
            for (item in items) {
                val prodId = item.productId
                if (prodId != null && prodId > 0) {
                    productDao.addStock(prodId, item.quantity, now)
                }
            }
        }

        transactionDao.deleteTransactionItemsByTransactionId(transactionId)
        transactionDao.deleteTransactionById(transactionId)
    }

    // Printer settings
    val printerSetting: Flow<PrinterSettingEntity?> = printerSettingDao.getPrinterSetting()

    suspend fun updatePrinterSetting(setting: PrinterSettingEntity) = withContext(Dispatchers.IO) {
        printerSettingDao.insertOrUpdate(setting)
    }

    suspend fun getPrinterSettingDirect(): PrinterSettingEntity = withContext(Dispatchers.IO) {
        printerSettingDao.getPrinterSettingDirect() ?: PrinterSettingEntity()
    }

    // Backup & Restore
    suspend fun getAllProductsDirect(): List<Product> = withContext(Dispatchers.IO) {
        productDao.getAllProductsDirect()
    }

    suspend fun getAllTransactionsDirect(): List<TransactionEntity> = withContext(Dispatchers.IO) {
        transactionDao.getAllTransactionsDirect()
    }

    suspend fun getAllItemsDirect(): List<TransactionItemEntity> = withContext(Dispatchers.IO) {
        transactionDao.getAllItemsDirect()
    }

    suspend fun restoreDatabase(
        products: List<Product>,
        transactions: List<TransactionEntity>,
        items: List<TransactionItemEntity>,
        printerSetting: PrinterSettingEntity? = null
    ) = withContext(Dispatchers.IO) {
        database.withTransaction {
            transactionDao.deleteAllTransactionItems()
            transactionDao.deleteAllTransactions()
            productDao.deleteAllProducts()

            if (products.isNotEmpty()) {
                productDao.insertAll(products)
            }

            // Map old transaction IDs or transaction numbers to the newly inserted transaction IDs
            val trxIdMap = mutableMapOf<Long, Long>()
            val trxNumberMap = mutableMapOf<String, Long>()

            for (trx in transactions) {
                val newId = transactionDao.insertTransaction(trx)
                val effectiveId = if (newId > 0) newId else trx.id
                if (trx.id > 0) {
                    trxIdMap[trx.id] = effectiveId
                }
                if (trx.transactionNumber.isNotBlank()) {
                    trxNumberMap[trx.transactionNumber] = effectiveId
                }
            }

            if (items.isNotEmpty()) {
                val adjustedItems = items.map { item ->
                    val resolvedTrxId = trxIdMap[item.transactionId] ?: item.transactionId
                    item.copy(id = 0, transactionId = resolvedTrxId)
                }
                transactionDao.insertTransactionItems(adjustedItems)
            }

            if (printerSetting != null) {
                printerSettingDao.insertOrUpdate(printerSetting.copy(id = 1))
            }
        }
    }
}

data class CartItem(
    val product: Product,
    var quantity: Int
)
