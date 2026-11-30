package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.PosDatabase
import com.example.data.model.PrinterSettingEntity
import com.example.data.model.Product
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionItemEntity
import com.example.data.model.TransactionWithItems
import com.example.data.repository.CartItem
import com.example.data.repository.PosRepository
import com.example.printer.BluetoothPrinterManager
import com.example.printer.BtDeviceItem
import com.example.printer.EscPosHelper
import com.example.printer.PrinterStatus
import com.example.util.BackupRestoreHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import com.example.ui.theme.AppThemeColor
import com.example.ui.theme.AppFontColorTheme
import java.util.Calendar

enum class FontSizeTheme(
    val key: String,
    val title: String,
    val scaleFactor: Float,
    val subtitle: String
) {
    SMALL("small", "Kecil", 0.88f, "Kompak & muat banyak informasi"),
    MEDIUM("medium", "Sedang", 1.0f, "Standar & proporsional (Bawaan)"),
    LARGE("large", "Besar", 1.15f, "Tulisan besar, jelas & mudah dibaca");

    companion object {
        fun fromKey(key: String?): FontSizeTheme {
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MEDIUM
        }
    }
}

enum class ScreenTab {
    DASHBOARD,
    CASHIER,
    REPORT,
    PRODUCTS,
    SETTINGS,
    PRINTER_SETTINGS,
    RECEIPT_PREVIEW
}

enum class ReportPeriod {
    HARIAN,
    MINGGUAN,
    BULANAN
}

data class CartState(
    val customerName: String = "",
    val items: List<CartItem> = emptyList(),
    val discount: Long = 0,
    val shippingFee: Long = 0,
    val paymentAmount: Long = 0,
    val paymentMethod: String = "Tunai",
    val notes: String = ""
) {
    val subtotal: Long get() = items.sumOf { it.product.sellingPrice * it.quantity }
    val total: Long get() = maxOf(0L, subtotal - discount + shippingFee)
    val change: Long get() = maxOf(0L, paymentAmount - total)
    val isPaymentSufficient: Boolean get() = paymentAmount >= total && total > 0
    val totalItemsCount: Int get() = items.sumOf { it.quantity }
}

data class DashboardSummary(
    val todayRevenue: Long = 0,
    val todayTransactionCount: Int = 0,
    val todayItemsSold: Int = 0,
    val todayProfit: Long = 0,
    val topSellingProducts: List<Pair<String, Int>> = emptyList(),
    val last7DaysSales: List<Pair<String, Long>> = emptyList()
)

data class ReportSummary(
    val totalRevenue: Long = 0,
    val totalShippingFee: Long = 0,
    val transactionCount: Int = 0,
    val totalItemsSold: Int = 0,
    val estimatedProfit: Long = 0,
    val averageTransaction: Long = 0,
    val chartData: List<Pair<String, Long>> = emptyList(),
    val transactions: List<TransactionWithItems> = emptyList()
)


class PosViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PosDatabase.getInstance(application)
    val repository = PosRepository(
        database = database,
        productDao = database.productDao(),
        transactionDao = database.transactionDao(),
        printerSettingDao = database.printerSettingDao()
    )

    val printerManager = BluetoothPrinterManager(application)

    // Active Screen Tab
    private val _currentScreen = MutableStateFlow(ScreenTab.DASHBOARD)
    val currentScreen: StateFlow<ScreenTab> = _currentScreen.asStateFlow()

    // Last completed transaction for receipt preview
    private val _currentReceiptTransaction = MutableStateFlow<TransactionWithItems?>(null)
    val currentReceiptTransaction: StateFlow<TransactionWithItems?> = _currentReceiptTransaction.asStateFlow()

    // UI Events (Snackbar / Toast / Alerts)
    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent: SharedFlow<String> = _uiEvent.asSharedFlow()

    // Products State
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Category Management with SharedPreferences persistence & Room reactive synchronization
    private val prefs = application.getSharedPreferences("pos_app_prefs", Context.MODE_PRIVATE)

    private fun loadCustomCategories(): Set<String> {
        val raw = prefs.getString("custom_categories_json", null)
        if (raw.isNullOrBlank()) return setOf("Makanan", "Minuman", "Sembako", "Snack")
        return try {
            val arr = JSONArray(raw)
            val set = mutableSetOf<String>()
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotBlank()) set.add(item)
            }
            if (set.isEmpty()) setOf("Makanan", "Minuman", "Sembako", "Snack") else set
        } catch (e: Exception) {
            setOf("Makanan", "Minuman", "Sembako", "Snack")
        }
    }

    private fun loadDeletedCategories(): Set<String> {
        val raw = prefs.getString("deleted_categories_json", null)
        if (raw.isNullOrBlank()) return emptySet()
        return try {
            val arr = JSONArray(raw)
            val set = mutableSetOf<String>()
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotBlank()) set.add(item)
            }
            set
        } catch (e: Exception) {
            emptySet()
        }
    }

    private fun saveCustomCategories(categories: Set<String>) {
        val arr = JSONArray()
        categories.forEach { arr.put(it) }
        prefs.edit().putString("custom_categories_json", arr.toString()).apply()
    }

    private fun saveDeletedCategories(categories: Set<String>) {
        val arr = JSONArray()
        categories.forEach { arr.put(it) }
        prefs.edit().putString("deleted_categories_json", arr.toString()).apply()
    }

    private val _customCategories = MutableStateFlow<Set<String>>(loadCustomCategories())
    private val _deletedCategories = MutableStateFlow<Set<String>>(loadDeletedCategories())

    val allCategories: StateFlow<List<String>> = combine(
        repository.allCategories,
        _customCategories,
        _deletedCategories
    ) { dbCats, customCats, deletedCats ->
        val defaultList = listOf("Makanan", "Minuman", "Sembako", "Snack")
        val combined = (defaultList + customCats + dbCats).distinct()
            .filter { it.isNotBlank() && !deletedCats.contains(it) }
        if (combined.isEmpty()) listOf("Umum") else combined
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("Makanan", "Minuman", "Sembako", "Snack"))

    fun addCategory(categoryName: String): Boolean {
        val trimmed = categoryName.trim()
        if (trimmed.isBlank()) {
            viewModelScope.launch {
                _uiEvent.emit("Nama kategori tidak boleh kosong")
            }
            return false
        }
        val current = allCategories.value
        if (current.any { it.equals(trimmed, ignoreCase = true) }) {
            viewModelScope.launch {
                _uiEvent.emit("Kategori '$trimmed' sudah ada")
            }
            return false
        }

        val updatedCustom = _customCategories.value + trimmed
        val updatedDeleted = _deletedCategories.value.filterNot { it.equals(trimmed, ignoreCase = true) }.toSet()
        _customCategories.value = updatedCustom
        _deletedCategories.value = updatedDeleted
        saveCustomCategories(updatedCustom)
        saveDeletedCategories(updatedDeleted)

        viewModelScope.launch {
            _uiEvent.emit("Kategori '$trimmed' berhasil ditambahkan")
        }
        return true
    }

    fun deleteCategory(categoryName: String) {
        val trimmed = categoryName.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            // 1. Delete all products belonging to this category in database
            repository.deleteProductsByCategory(trimmed)

            // 2. Remove any items in active cart that belonged to this category
            val filteredItems = _cartState.value.items.filterNot { it.product.category.equals(trimmed, ignoreCase = true) }
            _cartState.value = _cartState.value.copy(items = filteredItems)

            // 3. Update category state so it disappears from all category lists & cashier menu
            val updatedCustom = _customCategories.value.filterNot { it.equals(trimmed, ignoreCase = true) }.toSet()
            val updatedDeleted = _deletedCategories.value + trimmed
            _customCategories.value = updatedCustom
            _deletedCategories.value = updatedDeleted
            saveCustomCategories(updatedCustom)
            saveDeletedCategories(updatedDeleted)

            // If selected filter was this category, clear filter
            if (_selectedCategoryFilter.value?.equals(trimmed, ignoreCase = true) == true) {
                _selectedCategoryFilter.value = null
            }

            _uiEvent.emit("Kategori '$trimmed' dan seluruh barang di dalamnya berhasil dihapus")
        }
    }

    private val _productSearchQuery = MutableStateFlow("")
    val productSearchQuery: StateFlow<String> = _productSearchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    // Cart State
    private val _cartState = MutableStateFlow(CartState())
    val cartState: StateFlow<CartState> = _cartState.asStateFlow()

    // Transactions list
    val allTransactions: StateFlow<List<TransactionWithItems>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Printer settings
    val printerSetting: StateFlow<PrinterSettingEntity?> = repository.printerSetting
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val printerStatus: StateFlow<PrinterStatus> = printerManager.printerStatus
    val isScanningPrinter: StateFlow<Boolean> = printerManager.isScanning
    val discoveredPrinters: StateFlow<List<BtDeviceItem>> = printerManager.discoveredDevices

    // Reports period filter
    private val _reportPeriod = MutableStateFlow(ReportPeriod.HARIAN)
    val reportPeriod: StateFlow<ReportPeriod> = _reportPeriod.asStateFlow()

    private val _reportSelectedDate = MutableStateFlow(System.currentTimeMillis())
    val reportSelectedDate: StateFlow<Long> = _reportSelectedDate.asStateFlow()

    // Font Size Theme State with SharedPreferences persistence
    private val _fontSizeTheme = MutableStateFlow(
        FontSizeTheme.fromKey(prefs.getString("font_size_theme", FontSizeTheme.MEDIUM.key))
    )
    val fontSizeTheme: StateFlow<FontSizeTheme> = _fontSizeTheme.asStateFlow()

    fun setFontSizeTheme(theme: FontSizeTheme) {
        _fontSizeTheme.value = theme
        prefs.edit().putString("font_size_theme", theme.key).apply()
        viewModelScope.launch {
            _uiEvent.emit("Ukuran font diubah ke: ${theme.title}")
        }
    }

    // App Theme Color State with SharedPreferences persistence
    private val _appThemeColor = MutableStateFlow(
        AppThemeColor.fromKey(prefs.getString("app_theme_color", AppThemeColor.EMERALD.key))
    )
    val appThemeColor: StateFlow<AppThemeColor> = _appThemeColor.asStateFlow()

    fun setAppThemeColor(theme: AppThemeColor) {
        _appThemeColor.value = theme
        prefs.edit().putString("app_theme_color", theme.key).apply()
        viewModelScope.launch {
            _uiEvent.emit("Warna tema diubah ke: ${theme.title}")
        }
    }

    // App Font Color Theme State with SharedPreferences persistence
    private val _appFontColorTheme = MutableStateFlow(
        AppFontColorTheme.fromKey(prefs.getString("app_font_color_theme", AppFontColorTheme.HARMONIZED.key))
    )
    val appFontColorTheme: StateFlow<AppFontColorTheme> = _appFontColorTheme.asStateFlow()

    fun setAppFontColorTheme(theme: AppFontColorTheme) {
        _appFontColorTheme.value = theme
        prefs.edit().putString("app_font_color_theme", theme.key).apply()
        viewModelScope.launch {
            _uiEvent.emit("Warna font diubah ke: ${theme.title}")
        }
    }

    // Product Sales Map for sorting top-selling products at cashier
    val productSalesMap: StateFlow<Map<Long, Int>> = allTransactions.map { trxs ->
        val salesMap = mutableMapOf<Long, Int>()
        for (trx in trxs) {
            for (item in trx.items) {
                val pid = item.productId
                if (pid != null) {
                    salesMap[pid] = (salesMap[pid] ?: 0) + item.quantity
                }
            }
        }
        salesMap
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())



    // Dashboard metrics derived state
    val dashboardSummary: StateFlow<DashboardSummary> = allTransactions.combine(_cartState) { transactions, _ ->
        calculateDashboardSummary(transactions)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())


    init {
        viewModelScope.launch {
            repository.ensureDefaultProductsExist(application)
        }
    }

    fun navigateTo(screen: ScreenTab) {
        _currentScreen.value = screen
    }

    fun setProductSearchQuery(query: String) {
        _productSearchQuery.value = query
    }

    fun setSelectedCategoryFilter(category: String?) {
        _selectedCategoryFilter.value = category
    }

    // CART OPERATIONS
    fun addToCart(product: Product) {
        val currentItems = _cartState.value.items.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.product.id == product.id }
        if (existingIndex >= 0) {
            val item = currentItems[existingIndex]
            currentItems[existingIndex] = item.copy(quantity = item.quantity + 1)
        } else {
            currentItems.add(CartItem(product = product, quantity = 1))
        }
        _cartState.value = _cartState.value.copy(items = currentItems)
    }

    fun updateCartItemQuantity(productId: Long, delta: Int) {
        val currentItems = _cartState.value.items.toMutableList()
        val index = currentItems.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            val newQty = currentItems[index].quantity + delta
            if (newQty <= 0) {
                currentItems.removeAt(index)
            } else {
                currentItems[index] = currentItems[index].copy(quantity = newQty)
            }
            _cartState.value = _cartState.value.copy(items = currentItems)
        }
    }

    fun removeFromCart(productId: Long) {
        val currentItems = _cartState.value.items.filterNot { it.product.id == productId }
        _cartState.value = _cartState.value.copy(items = currentItems)
    }

    fun clearCart() {
        _cartState.value = CartState()
    }

    fun setCustomerName(name: String) {
        _cartState.value = _cartState.value.copy(customerName = name)
    }

    fun setDiscount(amount: Long) {
        _cartState.value = _cartState.value.copy(discount = maxOf(0L, amount))
    }

    fun setShippingFee(fee: Long) {
        _cartState.value = _cartState.value.copy(shippingFee = maxOf(0L, fee))
    }

    fun setPaymentAmount(amount: Long) {
        _cartState.value = _cartState.value.copy(paymentAmount = maxOf(0L, amount))
    }

    fun setPaymentMethod(method: String) {
        _cartState.value = _cartState.value.copy(paymentMethod = method)
    }

    fun setNotes(notes: String) {
        _cartState.value = _cartState.value.copy(notes = notes)
    }

    fun setExactPayment() {
        val total = _cartState.value.total
        _cartState.value = _cartState.value.copy(paymentAmount = total)
    }

    // PROCESS TRANSACTION
    fun processPayment() {
        val cart = _cartState.value
        if (cart.items.isEmpty()) {
            emitMessage("Keranjang belanja masih kosong!")
            return
        }
        if (cart.paymentAmount < cart.total) {
            emitMessage("Uang pembayaran kurang dari total belanja!")
            return
        }

        viewModelScope.launch {
            try {
                val savedTransaction = repository.processTransaction(
                    customerName = cart.customerName,
                    subtotal = cart.subtotal,
                    discount = cart.discount,
                    shippingFee = cart.shippingFee,
                    total = cart.total,
                    payment = cart.paymentAmount,
                    change = cart.change,
                    paymentMethod = cart.paymentMethod,
                    notes = cart.notes,
                    items = cart.items
                )

                _currentReceiptTransaction.value = savedTransaction
                _cartState.value = CartState() // Reset cart
                _currentScreen.value = ScreenTab.RECEIPT_PREVIEW
                emitMessage("Transaksi berhasil disimpan!")
            } catch (e: Exception) {
                emitMessage("Gagal memproses transaksi: ${e.localizedMessage}")
            }
        }
    }

    fun openReceiptForTransaction(trxWithItems: TransactionWithItems) {
        _currentReceiptTransaction.value = trxWithItems
        _currentScreen.value = ScreenTab.RECEIPT_PREVIEW
    }

    fun deleteTransaction(trxWithItems: TransactionWithItems, restoreStock: Boolean = true) {
        deleteTransaction(trxWithItems.transaction.id, restoreStock)
    }

    // PRODUCT CRUD
    fun saveProduct(
        id: Long = 0,
        name: String,
        sellingPrice: Long,
        costPrice: Long,
        stock: Int,
        unit: String,
        category: String
    ) {
        if (name.isBlank()) {
            emitMessage("Nama barang wajib diisi!")
            return
        }
        if (sellingPrice < 0) {
            emitMessage("Harga jual tidak boleh negatif!")
            return
        }

        viewModelScope.launch {
            try {
                if (id == 0L) {
                    val availableId = repository.getNextAvailableProductId()
                    val newProduct = Product(
                        id = availableId,
                        name = name.trim(),
                        sellingPrice = sellingPrice,
                        costPrice = costPrice,
                        stock = maxOf(0, stock),
                        unit = unit.ifBlank { "Pcs" },
                        category = category.ifBlank { "Makanan" }
                    )
                    repository.insertProduct(newProduct)
                    emitMessage("Barang '${newProduct.name}' (ID: #$availableId) berhasil ditambahkan!")
                } else {
                    val updatedProduct = Product(
                        id = id,
                        name = name.trim(),
                        sellingPrice = sellingPrice,
                        costPrice = costPrice,
                        stock = maxOf(0, stock),
                        unit = unit.ifBlank { "Pcs" },
                        category = category.ifBlank { "Makanan" },
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.updateProduct(updatedProduct)
                    emitMessage("Barang '${updatedProduct.name}' berhasil diperbarui!")
                }
            } catch (e: Exception) {
                emitMessage("Gagal menyimpan barang: ${e.localizedMessage}")
            }
        }
    }

    suspend fun getNextAvailableProductId(): Long = repository.getNextAvailableProductId()

    fun deleteProduct(product: Product) {
        removeFromCart(product.id)
        viewModelScope.launch {
            try {
                repository.deleteProductById(product.id)
                emitMessage("Barang '${product.name}' berhasil dihapus dari database.")
            } catch (e: Exception) {
                emitMessage("Gagal menghapus barang: ${e.localizedMessage}")
            }
        }
    }

    fun quickAddStock(productId: Long, quantity: Int) {
        viewModelScope.launch {
            try {
                repository.addStock(productId, quantity)
                emitMessage("Stok berhasil ditambahkan (+$quantity)")
            } catch (e: Exception) {
                emitMessage("Gagal menambah stok: ${e.localizedMessage}")
            }
        }
    }

    // REPORT OPERATIONS
    fun setReportPeriod(period: ReportPeriod) {
        _reportPeriod.value = period
    }

    fun setReportSelectedDate(date: Long) {
        _reportSelectedDate.value = date
    }

    fun calculateReportSummary(transactions: List<TransactionWithItems>): ReportSummary {
        val cal = Calendar.getInstance()
        cal.timeInMillis = _reportSelectedDate.value

        val filtered = when (_reportPeriod.value) {
            ReportPeriod.HARIAN -> {
                val startDay = cal.apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val endDay = cal.apply {
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                    set(Calendar.MILLISECOND, 999)
                }.timeInMillis
                transactions.filter { it.transaction.transactionDate in startDay..endDay }
            }
            ReportPeriod.MINGGUAN -> {
                cal.firstDayOfWeek = Calendar.MONDAY
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val startWeek = cal.timeInMillis

                cal.add(Calendar.DAY_OF_YEAR, 6)
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                cal.set(Calendar.SECOND, 59)
                val endWeek = cal.timeInMillis
                transactions.filter { it.transaction.transactionDate in startWeek..endWeek }
            }
            ReportPeriod.BULANAN -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                val startMonth = cal.timeInMillis

                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                cal.set(Calendar.SECOND, 59)
                val endMonth = cal.timeInMillis
                transactions.filter { it.transaction.transactionDate in startMonth..endMonth }
            }
        }

        val totalRevenue = filtered.sumOf { it.transaction.total }
        val totalShippingFee = filtered.sumOf { it.transaction.shippingFee }
        val trxCount = filtered.size
        val totalItemsSold = filtered.sumOf { it.items.sumOf { item -> item.quantity } }
        val totalCost = filtered.sumOf { it.items.sumOf { item -> item.costPrice * item.quantity } }
        val estimatedProfit = totalRevenue - totalCost
        val average = if (trxCount > 0) totalRevenue / trxCount else 0L

        // Generate chart data based on period
        val chartData = when (_reportPeriod.value) {
            ReportPeriod.HARIAN -> {
                // Breakdown by hour blocks (06:00, 09:00, 12:00, 15:00, 18:00, 21:00)
                val hourSlots = listOf(
                    "06-09" to (6..8),
                    "09-12" to (9..11),
                    "12-15" to (12..14),
                    "15-18" to (15..17),
                    "18-21" to (18..20),
                    "21-24" to (21..23)
                )
                hourSlots.map { (label, range) ->
                    val sum = filtered.filter {
                        val hCal = Calendar.getInstance().apply { timeInMillis = it.transaction.transactionDate }
                        hCal.get(Calendar.HOUR_OF_DAY) in range
                    }.sumOf { it.transaction.total }
                    label to sum
                }
            }
            ReportPeriod.MINGGUAN -> {
                val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                val dayMap = mapOf(
                    Calendar.MONDAY to "Sen",
                    Calendar.TUESDAY to "Sel",
                    Calendar.WEDNESDAY to "Rab",
                    Calendar.THURSDAY to "Kam",
                    Calendar.FRIDAY to "Jum",
                    Calendar.SATURDAY to "Sab",
                    Calendar.SUNDAY to "Min"
                )
                days.map { dayLabel ->
                    val sum = filtered.filter {
                        val dCal = Calendar.getInstance().apply { timeInMillis = it.transaction.transactionDate }
                        dayMap[dCal.get(Calendar.DAY_OF_WEEK)] == dayLabel
                    }.sumOf { it.transaction.total }
                    dayLabel to sum
                }
            }
            ReportPeriod.BULANAN -> {
                // Split month into 4 weekly buckets (W1, W2, W3, W4)
                listOf("Mgg 1", "Mgg 2", "Mgg 3", "Mgg 4").mapIndexed { idx, label ->
                    val range = when (idx) {
                        0 -> 1..7
                        1 -> 8..14
                        2 -> 15..21
                        else -> 22..31
                    }
                    val sum = filtered.filter {
                        val dCal = Calendar.getInstance().apply { timeInMillis = it.transaction.transactionDate }
                        dCal.get(Calendar.DAY_OF_MONTH) in range
                    }.sumOf { it.transaction.total }
                    label to sum
                }
            }
        }

        return ReportSummary(
            totalRevenue = totalRevenue,
            totalShippingFee = totalShippingFee,
            transactionCount = trxCount,
            totalItemsSold = totalItemsSold,
            estimatedProfit = estimatedProfit,
            averageTransaction = average,
            chartData = chartData,
            transactions = filtered
        )
    }

    private fun calculateDashboardSummary(transactions: List<TransactionWithItems>): DashboardSummary {
        val cal = Calendar.getInstance()
        val startToday = cal.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val endToday = cal.apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        val todayTrx = transactions.filter { it.transaction.transactionDate in startToday..endToday }
        val revenue = todayTrx.sumOf { it.transaction.total }
        val itemsSold = todayTrx.sumOf { it.items.sumOf { i -> i.quantity } }
        val cost = todayTrx.sumOf { it.items.sumOf { i -> i.costPrice * i.quantity } }
        val profit = revenue - cost

        // Top selling products overall or today
        val productCounts = mutableMapOf<String, Int>()
        for (t in transactions) {
            for (item in t.items) {
                productCounts[item.productName] = (productCounts[item.productName] ?: 0) + item.quantity
            }
        }
        val topSelling = productCounts.toList().sortedByDescending { it.second }.take(5)

        // 7-day sales breakdown
        val last7Days = mutableListOf<Pair<String, Long>>()
        val dayFmt = java.text.SimpleDateFormat("EEE", java.util.Locale("id", "ID"))
        for (i in 6 downTo 0) {
            val dCal = Calendar.getInstance()
            dCal.add(Calendar.DAY_OF_YEAR, -i)
            val dStart = dCal.apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val dEnd = dCal.apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis

            val dayTotal = transactions.filter { it.transaction.transactionDate in dStart..dEnd }
                .sumOf { it.transaction.total }
            last7Days.add(dayFmt.format(java.util.Date(dStart)) to dayTotal)
        }

        return DashboardSummary(
            todayRevenue = revenue,
            todayTransactionCount = todayTrx.size,
            todayItemsSold = itemsSold,
            todayProfit = profit,
            topSellingProducts = topSelling,
            last7DaysSales = last7Days
        )
    }

    // PRINTER ACTIONS
    fun startScanPrinters() {
        printerManager.startScan()
    }

    fun stopScanPrinters() {
        printerManager.stopScan()
    }

    fun connectPrinter(device: BtDeviceItem) {
        viewModelScope.launch {
            val success = printerManager.connect(device.address, device.name)
            if (success) {
                val currentSetting = repository.getPrinterSettingDirect()
                val updated = currentSetting.copy(
                    printerName = device.name,
                    printerAddress = device.address,
                    isConnected = true
                )
                repository.updatePrinterSetting(updated)
                emitMessage("Berhasil terhubung ke ${device.name}")
            } else {
                emitMessage("Gagal terhubung ke ${device.name}")
            }
        }
    }

    fun disconnectPrinter() {
        printerManager.disconnect()
        viewModelScope.launch {
            val currentSetting = repository.getPrinterSettingDirect()
            repository.updatePrinterSetting(currentSetting.copy(isConnected = false))
            emitMessage("Printer terputus")
        }
    }

    fun testPrint() {
        viewModelScope.launch {
            val setting = repository.getPrinterSettingDirect()
            val bytes = EscPosHelper.buildTestReceiptBytes(setting)
            val result = printerManager.printBytes(bytes, setting.printerAddress, setting.printerName)
            result.onSuccess {
                emitMessage("Test cetak struk berhasil dikirim!")
            }.onFailure {
                emitMessage("Gagal mencetak: ${it.localizedMessage}")
            }
        }
    }

    fun printCurrentReceipt() {
        val trx = _currentReceiptTransaction.value ?: return
        viewModelScope.launch {
            val setting = repository.getPrinterSettingDirect()
            val bytes = EscPosHelper.buildReceiptBytes(trx, setting)
            val result = printerManager.printBytes(bytes, setting.printerAddress, setting.printerName)
            result.onSuccess {
                emitMessage("Struk berhasil dicetak!")
            }.onFailure {
                emitMessage("Gagal cetak printer: ${it.localizedMessage}. Silakan hubungkan printer Bluetooth.")
            }
        }
    }

    /**
     * Delete a transaction and optionally restore product inventory stock
     */
    fun deleteTransaction(transactionId: Long, restoreStock: Boolean = true) {
        viewModelScope.launch {
            try {
                repository.deleteTransactionWithStockRestore(transactionId, restoreStock)
                if (_currentReceiptTransaction.value?.transaction?.id == transactionId) {
                    _currentReceiptTransaction.value = null
                }
                emitMessage(
                    if (restoreStock) "Transaksi berhasil dihapus & stok barang telah dikembalikan."
                    else "Transaksi berhasil dihapus."
                )
            } catch (e: Exception) {
                emitMessage("Gagal menghapus transaksi: ${e.localizedMessage}")
            }
        }
    }

    fun updateStoreAndPrinterSettings(
        storeName: String,
        storeDescription: String,
        storeAddress: String,
        storePhone: String,
        footerMessage: String,
        paperSize: Int,
        storeLogoUri: String?,
        storeLogoPreset: String
    ) {
        viewModelScope.launch {
            try {
                val current = repository.getPrinterSettingDirect()
                val updated = current.copy(
                    storeName = storeName.ifBlank { "KEDAI MAMA AFNAN" },
                    storeDescription = storeDescription.ifBlank { "Makanan Lezat & Sembako Murah Berkualitas" },
                    storeAddress = storeAddress,
                    storePhone = storePhone,
                    footerMessage = footerMessage.ifBlank { "Terima kasih sudah belanja di Kedai Mama Afnan" },
                    paperSize = paperSize,
                    storeLogoUri = storeLogoUri,
                    storeLogoPreset = storeLogoPreset
                )
                repository.updatePrinterSetting(updated)
                emitMessage("Pengaturan toko & printer berhasil diperbarui!")
            } catch (e: Exception) {
                emitMessage("Gagal menyimpan pengaturan: ${e.localizedMessage}")
            }
        }
    }

    fun updateStoreLogo(logoUri: String?, logoPreset: String) {
        viewModelScope.launch {
            try {
                val current = repository.getPrinterSettingDirect()
                val updated = current.copy(
                    storeLogoUri = logoUri,
                    storeLogoPreset = logoPreset
                )
                repository.updatePrinterSetting(updated)
                emitMessage("Logo toko berhasil diperbarui!")
            } catch (e: Exception) {
                emitMessage("Gagal mengubah logo: ${e.localizedMessage}")
            }
        }
    }

    fun updatePrinterSetting(
        paperSize: Int,
        storeName: String,
        storeAddress: String,
        storePhone: String,
        footerMessage: String
    ) {
        viewModelScope.launch {
            val current = repository.getPrinterSettingDirect()
            val updated = current.copy(
                paperSize = paperSize,
                storeName = storeName.ifBlank { "KEDAI MAMA AFNAN" },
                storeAddress = storeAddress,
                storePhone = storePhone,
                footerMessage = footerMessage.ifBlank { "Terima kasih sudah belanja di Kedai Mama Afnan" }
            )
            repository.updatePrinterSetting(updated)
            emitMessage("Pengaturan printer & toko tersimpan")
        }
    }

    // ==========================================
    // BACKUP & RESTORE KESELURUHAN DATA
    // (Barang, Stok, Kategori, Riwayat Transaksi Penjualan untuk Laporan Harian, Mingguan, Bulanan, serta Pengaturan Toko)
    // ==========================================

    suspend fun generateCompleteBackupJson(): String = withContext(Dispatchers.IO) {
        val products = repository.getAllProductsDirect()
        val trxs = repository.getAllTransactionsDirect()
        val items = repository.getAllItemsDirect()
        val printerSetting = repository.getPrinterSettingDirect()
        val customCats = _customCategories.value
        val deletedCats = _deletedCategories.value

        BackupRestoreHelper.createJsonBackup(
            products = products,
            transactions = trxs,
            items = items,
            customCategories = customCats,
            deletedCategories = deletedCats,
            printerSetting = printerSetting
        )
    }

    fun shareBackup(context: Context) {
        viewModelScope.launch {
            try {
                val json = generateCompleteBackupJson()
                BackupRestoreHelper.shareBackupFile(context, json)
            } catch (e: Exception) {
                emitMessage("Gagal membuat file backup: ${e.localizedMessage}")
            }
        }
    }

    fun saveBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val json = generateCompleteBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                        writer.write(json)
                        writer.flush()
                    }
                }
                emitMessage("File backup berhasil disimpan ke perangkat!")
            } catch (e: Exception) {
                emitMessage("Gagal menyimpan backup ke perangkat: ${e.localizedMessage}")
            }
        }
    }

    fun restoreBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader(Charsets.UTF_8).readText()
                } ?: throw IllegalArgumentException("Tidak dapat membaca file backup yang dipilih.")

                restoreBackupFromJson(jsonString)
            } catch (e: Exception) {
                emitMessage("Gagal membaca file backup: ${e.localizedMessage}")
            }
        }
    }

    fun restoreBackupFromJson(jsonString: String) {
        viewModelScope.launch {
            try {
                val trimmed = jsonString.trim()
                if (trimmed.isBlank()) {
                    emitMessage("Data backup kosong atau belum dipilih!")
                    return@launch
                }

                val backupData = BackupRestoreHelper.parseJsonBackup(trimmed)
                if (backupData.products.isEmpty() && backupData.transactions.isEmpty() && backupData.customCategories.isEmpty()) {
                    emitMessage("File backup tidak berisi barang atau transaksi yang valid.")
                    return@launch
                }

                // 1. Pulihkan Database Room (Barang, Transaksi, Item, dan Pengaturan Toko) secara transaksional
                repository.restoreDatabase(
                    products = backupData.products,
                    transactions = backupData.transactions,
                    items = backupData.items,
                    printerSetting = backupData.printerSetting
                )

                // 2. Pulihkan Kategori Barang (Kategori khusus, kategori bawaan, dan kategori dari produk)
                val defaultCats = setOf("Makanan", "Minuman", "Sembako", "Snack")
                val productCategories = backupData.products.map { it.category }.filter { it.isNotBlank() }.toSet()
                val restoredCustom = (backupData.customCategories + (productCategories - defaultCats))
                    .filterNot { backupData.deletedCategories.contains(it) }
                    .toSet()

                _customCategories.value = restoredCustom
                _deletedCategories.value = backupData.deletedCategories
                saveCustomCategories(restoredCustom)
                saveDeletedCategories(backupData.deletedCategories)

                // 3. Reset keranjang aktif dan filter agar sinkron dengan data baru
                _cartState.value = CartState()
                _selectedCategoryFilter.value = null

                // 4. Pesan sukses yang jelas dan informatif
                val msg = buildString {
                    append("Data berhasil dipulihkan! ")
                    append("(${backupData.products.size} barang, ")
                    append("${backupData.transactions.size} transaksi penjualan, ")
                    append("${restoredCustom.size + 4 - backupData.deletedCategories.size} kategori). ")
                    append("Laporan harian, mingguan, dan bulanan aktif kembali.")
                }
                emitMessage(msg)
            } catch (e: Exception) {
                emitMessage("Gagal memulihkan backup: ${e.localizedMessage}")
            }
        }
    }

    fun exportTransactionsToCsv(context: Context) {
        viewModelScope.launch {
            try {
                val trxs = allTransactions.value
                if (trxs.isEmpty()) {
                    emitMessage("Belum ada data transaksi untuk diekspor.")
                    return@launch
                }
                val csvContent = BackupRestoreHelper.exportTransactionsToCsv(trxs)
                BackupRestoreHelper.shareCsvFile(context, csvContent)
                emitMessage("Laporan transaksi CSV berhasil diekspor!")
            } catch (e: Exception) {
                emitMessage("Gagal mengekspor CSV: ${e.localizedMessage}")
            }
        }
    }

    private fun emitMessage(msg: String) {
        viewModelScope.launch {
            _uiEvent.emit(msg)
        }
    }

    override fun onCleared() {
        super.onCleared()
        printerManager.cleanup()
    }
}
