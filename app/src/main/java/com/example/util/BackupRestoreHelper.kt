package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.data.model.PrinterSettingEntity
import com.example.data.model.Product
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionItemEntity
import com.example.data.model.TransactionWithItems
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupRestoreHelper {

    data class BackupData(
        val version: Int = 2,
        val backupDate: Long = System.currentTimeMillis(),
        val products: List<Product> = emptyList(),
        val transactions: List<TransactionEntity> = emptyList(),
        val items: List<TransactionItemEntity> = emptyList(),
        val customCategories: Set<String> = emptySet(),
        val deletedCategories: Set<String> = emptySet(),
        val printerSetting: PrinterSettingEntity? = null,
        val summaryNote: String = ""
    )

    fun createJsonBackup(
        products: List<Product>,
        transactions: List<TransactionEntity>,
        items: List<TransactionItemEntity>,
        customCategories: Set<String> = emptySet(),
        deletedCategories: Set<String> = emptySet(),
        printerSetting: PrinterSettingEntity? = null
    ): String {
        val root = JSONObject()
        root.put("app", "Kedai Mama Afnan POS")
        root.put("version", 2)
        val now = System.currentTimeMillis()
        root.put("timestamp", now)
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("id", "ID")).format(Date(now))
        root.put("backupDateFormatted", dateStr)

        // 1. Snapshot Ringkasan / Metadata Keseluruhan (Pendapatan & Inventaris)
        val summaryObj = JSONObject()
        summaryObj.put("totalProducts", products.size)
        summaryObj.put("totalTransactions", transactions.size)
        summaryObj.put("totalTransactionItems", items.size)

        val defaultCats = listOf("Makanan", "Minuman", "Sembako", "Snack")
        val activeCats = (defaultCats + customCategories + products.map { it.category })
            .distinct()
            .filter { it.isNotBlank() && !deletedCategories.contains(it) }
        summaryObj.put("totalCategories", activeCats.size)

        val totalRevenue = transactions.sumOf { it.total }
        val totalCost = items.sumOf { it.costPrice * it.quantity }
        val totalProfit = totalRevenue - totalCost
        summaryObj.put("totalRevenue", totalRevenue)
        summaryObj.put("totalProfit", totalProfit)
        summaryObj.put(
            "description",
            "Cadangan Lengkap: Seluruh data Barang, Stok, Kategori, Riwayat Transaksi Penjualan (Laporan Harian, Mingguan, Bulanan), serta Pengaturan Toko."
        )
        root.put("summary", summaryObj)

        // 2. Kategori Barang (Custom, Terhapus, & Seluruh Kategori Aktif)
        val catObj = JSONObject()
        val customArr = JSONArray()
        customCategories.forEach { customArr.put(it) }
        catObj.put("custom", customArr)

        val deletedArr = JSONArray()
        deletedCategories.forEach { deletedArr.put(it) }
        catObj.put("deleted", deletedArr)

        val allActiveArr = JSONArray()
        activeCats.forEach { allActiveArr.put(it) }
        catObj.put("allActive", allActiveArr)
        root.put("categories", catObj)

        // 3. Pengaturan Printer & Profil Toko
        if (printerSetting != null) {
            val psObj = JSONObject()
            psObj.put("storeName", printerSetting.storeName)
            psObj.put("storeDescription", printerSetting.storeDescription)
            psObj.put("storeAddress", printerSetting.storeAddress)
            psObj.put("storePhone", printerSetting.storePhone)
            psObj.put("footerMessage", printerSetting.footerMessage)
            psObj.put("printerName", printerSetting.printerName ?: "")
            psObj.put("printerAddress", printerSetting.printerAddress ?: "")
            psObj.put("paperSize", printerSetting.paperSize)
            psObj.put("isConnected", printerSetting.isConnected)
            psObj.put("storeLogoPreset", printerSetting.storeLogoPreset)
            psObj.put("storeLogoUri", printerSetting.storeLogoUri ?: "")
            root.put("printerSetting", psObj)
        }

        // 4. Seluruh Data Barang Beserta Kategorinya
        val productsArray = JSONArray()
        for (p in products) {
            val pObj = JSONObject()
            pObj.put("id", p.id)
            pObj.put("name", p.name)
            pObj.put("sellingPrice", p.sellingPrice)
            pObj.put("costPrice", p.costPrice)
            pObj.put("stock", p.stock)
            pObj.put("unit", p.unit)
            pObj.put("category", p.category)
            pObj.put("createdAt", p.createdAt)
            pObj.put("updatedAt", p.updatedAt)
            productsArray.put(pObj)
        }
        root.put("products", productsArray)

        // 5. Seluruh Transaksi Penjualan (Lengkap dengan Timestamp untuk Pendapatan Harian, Mingguan, Bulanan)
        val trxArray = JSONArray()
        for (t in transactions) {
            val tObj = JSONObject()
            tObj.put("id", t.id)
            tObj.put("transactionNumber", t.transactionNumber)
            tObj.put("customerName", t.customerName)
            tObj.put("transactionDate", t.transactionDate)
            tObj.put("subtotal", t.subtotal)
            tObj.put("discount", t.discount)
            tObj.put("shippingFee", t.shippingFee)
            tObj.put("total", t.total)
            tObj.put("payment", t.payment)
            tObj.put("change", t.change)
            tObj.put("paymentMethod", t.paymentMethod)
            tObj.put("notes", t.notes)
            trxArray.put(tObj)
        }
        root.put("transactions", trxArray)

        // 6. Rincian Item Penjualan per Transaksi
        val itemsArray = JSONArray()
        for (i in items) {
            val iObj = JSONObject()
            iObj.put("id", i.id)
            iObj.put("transactionId", i.transactionId)
            if (i.productId != null) iObj.put("productId", i.productId)
            iObj.put("productName", i.productName)
            iObj.put("costPrice", i.costPrice)
            iObj.put("price", i.price)
            iObj.put("quantity", i.quantity)
            iObj.put("subtotal", i.subtotal)
            iObj.put("unit", i.unit)
            itemsArray.put(iObj)
        }
        root.put("items", itemsArray)

        return root.toString(2)
    }

    /**
     * Resilient and tolerant JSON parser for restoring data.
     * Handles UTF-8 BOM, Markdown code blocks, loose key names, and nested items.
     */
    fun parseJsonBackup(jsonString: String): BackupData {
        var cleaned = jsonString.trim()
        if (cleaned.startsWith("\uFEFF")) {
            cleaned = cleaned.substring(1).trim()
        }
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.removePrefix("```json").removePrefix("```").trim()
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.removeSuffix("```").trim()
            }
        }

        val root = JSONObject(cleaned)

        // 1. Parse Kategori
        val customCats = mutableSetOf<String>()
        val deletedCats = mutableSetOf<String>()
        val catObj = root.optJSONObject("categories")
        if (catObj != null) {
            val customArr = catObj.optJSONArray("custom")
            if (customArr != null) {
                for (i in 0 until customArr.length()) {
                    val cat = customArr.optString(i, "").trim()
                    if (cat.isNotBlank()) customCats.add(cat)
                }
            }
            val deletedArr = catObj.optJSONArray("deleted")
            if (deletedArr != null) {
                for (i in 0 until deletedArr.length()) {
                    val cat = deletedArr.optString(i, "").trim()
                    if (cat.isNotBlank()) deletedCats.add(cat)
                }
            }
            val activeArr = catObj.optJSONArray("allActive")
            if (activeArr != null) {
                for (i in 0 until activeArr.length()) {
                    val cat = activeArr.optString(i, "").trim()
                    if (cat.isNotBlank()) customCats.add(cat)
                }
            }
        } else {
            val flatCatArr = root.optJSONArray("categories")
            if (flatCatArr != null) {
                for (i in 0 until flatCatArr.length()) {
                    val cat = flatCatArr.optString(i, "").trim()
                    if (cat.isNotBlank()) customCats.add(cat)
                }
            }
        }

        // 2. Parse Pengaturan Toko & Printer
        var parsedPrinterSetting: PrinterSettingEntity? = null
        val printerObj = root.optJSONObject("printerSetting") ?: root.optJSONObject("printer_setting") ?: root.optJSONObject("store")
        if (printerObj != null) {
            parsedPrinterSetting = PrinterSettingEntity(
                id = 1,
                storeName = printerObj.optStringSafe("storeName", "store_name", "nama_toko", default = "KEDAI MAMA AFNAN"),
                storeDescription = printerObj.optStringSafe("storeDescription", "store_description", "deskripsi", default = "Makanan Lezat & Sembako Murah Berkualitas"),
                storeAddress = printerObj.optStringSafe("storeAddress", "store_address", "alamat", default = "Jl. Raya Utama No. 12, Indonesia"),
                storePhone = printerObj.optStringSafe("storePhone", "store_phone", "telepon", "telp", default = "0812-3456-7890"),
                footerMessage = printerObj.optStringSafe("footerMessage", "footer_message", "receiptFooter", "receipt_footer", "footer", default = "Terima kasih sudah belanja di Kedai Mama Afnan"),
                printerName = printerObj.optStringSafe("printerName", "printer_name").ifBlank { null },
                printerAddress = printerObj.optStringSafe("printerAddress", "printer_address").ifBlank { null },
                paperSize = printerObj.optIntSafe("paperSize", "paper_size", "paperWidth", "paper_width", default = 58),
                isConnected = if (printerObj.has("isConnected")) printerObj.optBoolean("isConnected", false) else printerObj.optBoolean("is_connected", false),
                storeLogoPreset = printerObj.optStringSafe("storeLogoPreset", "store_logo_preset", default = "storefront"),
                storeLogoUri = printerObj.optStringSafe("storeLogoUri", "store_logo_uri").ifBlank { null }
            )
        }

        // 3. Parse Barang (Products)
        val productsList = mutableListOf<Product>()
        val productsArray = root.optJSONArray("products") ?: root.optJSONArray("barang") ?: JSONArray()
        for (i in 0 until productsArray.length()) {
            val obj = productsArray.optJSONObject(i) ?: continue
            val name = obj.optStringSafe("name", "productName", "nama", "nama_barang")
            if (name.isBlank()) continue

            val category = obj.optStringSafe("category", "kategori", default = "Makanan").trim()
            if (category.isNotBlank() && category !in listOf("Makanan", "Minuman", "Sembako", "Snack")) {
                customCats.add(category)
            }

            productsList.add(
                Product(
                    id = obj.optLongSafe("id", "product_id", default = 0L),
                    name = name,
                    sellingPrice = obj.optLongSafe("sellingPrice", "selling_price", "price", "harga", "harga_jual", default = 0L),
                    costPrice = obj.optLongSafe("costPrice", "cost_price", "modal", "harga_modal", default = 0L),
                    stock = obj.optIntSafe("stock", "stok", "quantity", default = 0),
                    unit = obj.optStringSafe("unit", "satuan", default = "Pcs"),
                    category = category.ifBlank { "Makanan" },
                    createdAt = obj.optLongSafe("createdAt", "created_at", default = System.currentTimeMillis()),
                    updatedAt = obj.optLongSafe("updatedAt", "updated_at", default = System.currentTimeMillis())
                )
            )
        }

        // 4. Parse Transaksi & Item Terkait
        val trxList = mutableListOf<TransactionEntity>()
        val itemsList = mutableListOf<TransactionItemEntity>()

        val trxArray = root.optJSONArray("transactions") ?: root.optJSONArray("transaksi") ?: JSONArray()
        for (i in 0 until trxArray.length()) {
            val obj = trxArray.optJSONObject(i) ?: continue
            val trxNum = obj.optStringSafe("transactionNumber", "transaction_number", "trx_number", "no_transaksi", "invoice", default = "TRX-${System.currentTimeMillis()}-$i")
            val trxId = obj.optLongSafe("id", default = (i + 1).toLong())
            val subtotal = obj.optLongSafe("subtotal", "sub_total", default = 0L)
            val total = obj.optLongSafe("total", "grand_total", default = subtotal)
            val payment = obj.optLongSafe("payment", "bayar", "dibayar", default = total)
            val change = obj.optLongSafe("change", "kembalian", default = maxOf(0L, payment - total))

            trxList.add(
                TransactionEntity(
                    id = trxId,
                    transactionNumber = trxNum,
                    customerName = obj.optStringSafe("customerName", "customer_name", "pelanggan", "nama_pelanggan", default = "Pelanggan Umum"),
                    transactionDate = obj.optLongSafe("transactionDate", "transaction_date", "timestamp", "date", "tanggal", default = System.currentTimeMillis()),
                    subtotal = subtotal,
                    discount = obj.optLongSafe("discount", "diskon", default = 0L),
                    shippingFee = obj.optLongSafe("shippingFee", "shipping_fee", "ongkir", default = 0L),
                    total = total,
                    payment = payment,
                    change = change,
                    paymentMethod = obj.optStringSafe("paymentMethod", "payment_method", "metode_bayar", default = "Tunai"),
                    notes = obj.optStringSafe("notes", "catatan", default = "")
                )
            )

            // Extract nested items if transaction contains them
            val nestedItems = obj.optJSONArray("items") ?: obj.optJSONArray("item")
            if (nestedItems != null) {
                for (j in 0 until nestedItems.length()) {
                    val itemObj = nestedItems.optJSONObject(j) ?: continue
                    val itemName = itemObj.optStringSafe("productName", "product_name", "name", "nama", default = "Barang")
                    val price = itemObj.optLongSafe("price", "sellingPrice", "selling_price", "harga", default = 0L)
                    val qty = itemObj.optIntSafe("quantity", "qty", "jumlah", default = 1)
                    val itemSub = itemObj.optLongSafe("subtotal", "sub_total", default = price * qty)

                    itemsList.add(
                        TransactionItemEntity(
                            id = itemObj.optLongSafe("id", default = 0L),
                            transactionId = trxId,
                            productId = if (itemObj.has("productId") || itemObj.has("product_id")) itemObj.optLongSafe("productId", "product_id") else null,
                            productName = itemName,
                            costPrice = itemObj.optLongSafe("costPrice", "cost_price", "modal", default = 0L),
                            price = price,
                            quantity = qty,
                            subtotal = itemSub,
                            unit = itemObj.optStringSafe("unit", "satuan", default = "Pcs")
                        )
                    )
                }
            }
        }

        // 5. Parse Separate Root Items Array (if itemsList is still empty or additional)
        val rootItemsArray = root.optJSONArray("items") ?: root.optJSONArray("transaction_items")
        if (rootItemsArray != null && rootItemsArray.length() > 0) {
            for (i in 0 until rootItemsArray.length()) {
                val itemObj = rootItemsArray.optJSONObject(i) ?: continue
                val itemName = itemObj.optStringSafe("productName", "product_name", "name", "nama", default = "Barang")
                val price = itemObj.optLongSafe("price", "sellingPrice", "harga", default = 0L)
                val qty = itemObj.optIntSafe("quantity", "qty", "jumlah", default = 1)
                val itemSub = itemObj.optLongSafe("subtotal", "sub_total", default = price * qty)

                itemsList.add(
                    TransactionItemEntity(
                        id = itemObj.optLongSafe("id", default = 0L),
                        transactionId = itemObj.optLongSafe("transactionId", "transaction_id", default = 0L),
                        productId = if (itemObj.has("productId") || itemObj.has("product_id")) itemObj.optLongSafe("productId", "product_id") else null,
                        productName = itemName,
                        costPrice = itemObj.optLongSafe("costPrice", "cost_price", "modal", default = 0L),
                        price = price,
                        quantity = qty,
                        subtotal = itemSub,
                        unit = itemObj.optStringSafe("unit", "satuan", default = "Pcs")
                    )
                )
            }
        }

        return BackupData(
            version = root.optInt("version", 2),
            backupDate = root.optLongSafe("timestamp", default = System.currentTimeMillis()),
            products = productsList,
            transactions = trxList,
            items = itemsList,
            customCategories = customCats,
            deletedCategories = deletedCats,
            printerSetting = parsedPrinterSetting,
            summaryNote = root.optJSONObject("summary")?.optString("description") ?: ""
        )
    }

    private fun JSONObject.optLongSafe(vararg keys: String, default: Long = 0L): Long {
        for (key in keys) {
            if (has(key) && !isNull(key)) {
                val v = opt(key) ?: continue
                return when (v) {
                    is Number -> v.toLong()
                    is String -> v.replace(".", "").replace(",", "").trim().toLongOrNull() ?: default
                    else -> default
                }
            }
        }
        return default
    }

    private fun JSONObject.optIntSafe(vararg keys: String, default: Int = 0): Int {
        for (key in keys) {
            if (has(key) && !isNull(key)) {
                val v = opt(key) ?: continue
                return when (v) {
                    is Number -> v.toInt()
                    is String -> v.replace(".", "").replace(",", "").trim().toIntOrNull() ?: default
                    else -> default
                }
            }
        }
        return default
    }

    private fun JSONObject.optStringSafe(vararg keys: String, default: String = ""): String {
        for (key in keys) {
            if (has(key) && !isNull(key)) {
                val s = optString(key, "").trim()
                if (s.isNotBlank() && s != "null") return s
            }
        }
        return default
    }

    fun exportTransactionsToCsv(transactionsWithItems: List<TransactionWithItems>): String {
        val sb = StringBuilder()
        sb.append("No Transaksi,Tanggal,Waktu,Pelanggan,Metode Bayar,Subtotal,Diskon,Ongkir,Total,Dibayar,Kembalian,Jumlah Item,Daftar Barang\n")

        val dateFmt = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale("id", "ID"))

        for (item in transactionsWithItems) {
            val trx = item.transaction
            val itemsSummary = item.items.joinToString(" | ") {
                "${it.productName} (${it.quantity} ${it.unit} x ${it.price})"
            }.replace(",", ";").replace("\"", "'")

            val line = listOf(
                "\"${trx.transactionNumber}\"",
                "\"${dateFmt.format(Date(trx.transactionDate))}\"",
                "\"${timeFmt.format(Date(trx.transactionDate))}\"",
                "\"${trx.customerName.replace("\"", "'")}\"",
                "\"${trx.paymentMethod}\"",
                trx.subtotal.toString(),
                trx.discount.toString(),
                trx.shippingFee.toString(),
                trx.total.toString(),
                trx.payment.toString(),
                trx.change.toString(),
                item.items.sumOf { it.quantity }.toString(),
                "\"$itemsSummary\""
            ).joinToString(",")

            sb.append(line).append("\n")
        }

        return sb.toString()
    }

    /**
     * Generate high-quality graphical receipt bitmap for sharing as image.
     */
    fun generateReceiptBitmap(
        context: Context,
        trxWithItems: TransactionWithItems,
        printerSetting: PrinterSettingEntity? = null
    ): Bitmap {
        val trx = trxWithItems.transaction
        val items = trxWithItems.items

        val storeName = printerSetting?.storeName?.ifBlank { "KEDAI MAMA AFNAN" } ?: "KEDAI MAMA AFNAN"
        val storeDescription = printerSetting?.storeDescription?.ifBlank { "Spesial Makanan & Sembako Murah" } ?: "Spesial Makanan & Sembako Murah"
        val storeAddress = printerSetting?.storeAddress.orEmpty()
        val storePhone = printerSetting?.storePhone.orEmpty()
        val footerMessage = printerSetting?.footerMessage?.ifBlank { "Terima kasih atas kunjungan Anda!" } ?: "Terima kasih atas kunjungan Anda!"

        val dateStr = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID")).format(Date(trx.transactionDate))

        val bitmapWidth = 600
        val padding = 36f
        val contentWidth = bitmapWidth - (padding * 2)

        // Calculate dynamic height
        var estimatedHeight = 120f // Top header margin & logo
        estimatedHeight += 40f // Store Name
        estimatedHeight += 26f // Description
        if (storeAddress.isNotBlank()) estimatedHeight += 24f
        if (storePhone.isNotBlank()) estimatedHeight += 24f
        estimatedHeight += 30f // Divider
        estimatedHeight += 24f * 4 // Metadata lines
        estimatedHeight += 30f // Divider
        estimatedHeight += 26f // Table title

        for (item in items) {
            estimatedHeight += 26f // Item Name
            estimatedHeight += 24f // Qty x price + subtotal
            estimatedHeight += 8f // Spacing
        }

        estimatedHeight += 30f // Divider
        estimatedHeight += 28f // Subtotal
        if (trx.discount > 0) estimatedHeight += 28f
        if (trx.shippingFee > 0) estimatedHeight += 28f
        estimatedHeight += 64f // Total block
        estimatedHeight += 28f // Payment
        estimatedHeight += 28f // Change
        estimatedHeight += 30f // Divider
        estimatedHeight += 30f // Footer msg
        estimatedHeight += 24f // App watermark
        estimatedHeight += 60f // Bottom margin

        val bitmapHeight = maxOf(600, estimatedHeight.toInt())
        val bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        canvas.drawColor(Color.WHITE)

        // Outer rounded border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val bgRect = RectF(12f, 12f, bitmapWidth - 12f, bitmapHeight - 12f)
        canvas.drawRoundRect(bgRect, 16f, 16f, borderPaint)

        // Top decorative bar
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F766E") // BentoPrimary Teal
            style = Paint.Style.FILL
        }
        val topBarRect = RectF(12f, 12f, bitmapWidth - 12f, 24f)
        canvas.drawRoundRect(topBarRect, 8f, 8f, barPaint)

        // Paints
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 20f
            textAlign = Paint.Align.CENTER
        }

        val textPrimary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val textPrimaryBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val textSecondary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val textRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 21f
            textAlign = Paint.Align.RIGHT
        }

        val textRightBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val totalBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F0FDFA")
            style = Paint.Style.FILL
        }

        val totalBoxBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F766E")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        val totalTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F766E")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val totalTextRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F766E")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            style = Paint.Style.STROKE
            strokeWidth = 2f
            pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        }

        var curY = 60f

        // Draw Header
        canvas.drawText(storeName, bitmapWidth / 2f, curY, titlePaint)
        curY += 28f

        if (storeDescription.isNotBlank()) {
            canvas.drawText(storeDescription, bitmapWidth / 2f, curY, subtitlePaint)
            curY += 24f
        }

        if (storeAddress.isNotBlank()) {
            canvas.drawText(storeAddress, bitmapWidth / 2f, curY, subtitlePaint)
            curY += 24f
        }

        if (storePhone.isNotBlank()) {
            canvas.drawText("Telp/WA: $storePhone", bitmapWidth / 2f, curY, subtitlePaint)
            curY += 24f
        }

        curY += 10f
        // Divider
        canvas.drawLine(padding, curY, bitmapWidth - padding, curY, dashPaint)
        curY += 26f

        // Meta Info
        fun drawMetaRow(label: String, value: String) {
            canvas.drawText(label, padding, curY, textSecondary)
            canvas.drawText(value, bitmapWidth - padding, curY, textRight)
            curY += 26f
        }

        drawMetaRow("No. Struk", trx.transactionNumber)
        drawMetaRow("Waktu", dateStr)
        drawMetaRow("Pelanggan", trx.customerName.ifBlank { "Pelanggan Umum" })
        drawMetaRow("Metode Bayar", trx.paymentMethod)

        // Divider
        curY += 4f
        canvas.drawLine(padding, curY, bitmapWidth - padding, curY, dashPaint)
        curY += 26f

        // Table Header
        canvas.drawText("RINCIAN BARANG", padding, curY, textSecondary)
        canvas.drawText("SUBTOTAL", bitmapWidth - padding, curY, textSecondary.apply { textAlign = Paint.Align.RIGHT })
        textSecondary.textAlign = Paint.Align.LEFT
        curY += 22f

        // Items
        for (item in items) {
            // Product Name
            canvas.drawText(item.productName, padding, curY, textPrimaryBold)
            curY += 24f

            // Qty x Price
            val qtyStr = "${item.quantity} ${item.unit} × ${item.price.toRupiah()}"
            canvas.drawText(qtyStr, padding + 12f, curY, textSecondary)

            // Subtotal
            canvas.drawText(item.subtotal.toRupiah(), bitmapWidth - padding, curY, textRightBold)
            curY += 28f
        }

        // Divider
        curY += 4f
        canvas.drawLine(padding, curY, bitmapWidth - padding, curY, dashPaint)
        curY += 28f

        // Calculations
        fun drawCalcRow(label: String, value: String, isDiscount: Boolean = false) {
            val labelP = textPrimary
            val valP = if (isDiscount) Paint(textRight).apply { color = Color.parseColor("#E11D48") } else textRight
            canvas.drawText(label, padding, curY, labelP)
            canvas.drawText(value, bitmapWidth - padding, curY, valP)
            curY += 28f
        }

        drawCalcRow("Subtotal", trx.subtotal.toRupiah())
        if (trx.discount > 0) {
            drawCalcRow("Diskon", "-${trx.discount.toRupiah()}", isDiscount = true)
        }
        if (trx.shippingFee > 0) {
            drawCalcRow("Ongkir / Layanan", trx.shippingFee.toRupiah())
        }

        // Highlight Total Box
        curY += 6f
        val totalBoxRect = RectF(padding - 6f, curY - 4f, bitmapWidth - padding + 6f, curY + 48f)
        canvas.drawRoundRect(totalBoxRect, 10f, 10f, totalBoxPaint)
        canvas.drawRoundRect(totalBoxRect, 10f, 10f, totalBoxBorderPaint)

        canvas.drawText("TOTAL TAGIHAN", padding + 8f, curY + 30f, totalTextPaint)
        canvas.drawText(trx.total.toRupiah(), bitmapWidth - padding - 8f, curY + 32f, totalTextRightPaint)
        curY += 64f

        drawCalcRow("Nominal Bayar (${trx.paymentMethod})", trx.payment.toRupiah())
        drawCalcRow("Kembalian", trx.change.toRupiah())

        // Divider
        curY += 6f
        canvas.drawLine(padding, curY, bitmapWidth - padding, curY, dashPaint)
        curY += 30f

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(footerMessage, bitmapWidth / 2f, curY, footerPaint)
        curY += 24f

        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 16f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Bukti Transaksi Resmi • POS Kasir Kedai Mama Afnan", bitmapWidth / 2f, curY, watermarkPaint)

        return bitmap
    }

    /**
     * Share receipt as a high-resolution PNG image directly via Android Share Intent.
     */
    fun shareReceiptImage(
        context: Context,
        trxWithItems: TransactionWithItems,
        printerSetting: PrinterSettingEntity? = null
    ) {
        try {
            val bitmap = generateReceiptBitmap(context, trxWithItems, printerSetting)
            val cachePath = File(context.cacheDir, "receipts")
            cachePath.mkdirs()

            val sanitizedTrxNum = trxWithItems.transaction.transactionNumber.replace("/", "_").replace(" ", "_")
            val imageFile = File(cachePath, "Struk_${sanitizedTrxNum}.png")
            val stream = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Kuitansi Pembayaran - ${trxWithItems.transaction.transactionNumber}")
                putExtra(Intent.EXTRA_TEXT, "Kuitansi Pembayaran ${printerSetting?.storeName ?: "Kedai Mama Afnan"} - ${trxWithItems.transaction.transactionNumber} (${trxWithItems.transaction.total.toRupiah()})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "Bagikan Kuitansi Pembayaran (Gambar)")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to text sharing if image creation fails
            val textReceipt = createReceiptPlainText(trxWithItems, printerSetting?.storeName ?: "KEDAI MAMA AFNAN")
            shareText(context, textReceipt, "Kuitansi Pembayaran - ${trxWithItems.transaction.transactionNumber}")
        }
    }

    /**
     * Creates a text receipt for quick backup or fallback.
     */
    fun createReceiptPlainText(trxWithItems: TransactionWithItems, storeName: String = "KEDAI MAMA AFNAN"): String {
        val trx = trxWithItems.transaction
        val items = trxWithItems.items
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID")).format(Date(trx.transactionDate))

        val sb = StringBuilder()
        sb.append("===============================\n")
        sb.append("      $storeName\n")
        sb.append("  Spesial Makanan & Sembako Murah\n")
        sb.append("===============================\n")
        sb.append("No Trx    : ${trx.transactionNumber}\n")
        sb.append("Tanggal   : $dateStr\n")
        sb.append("Pelanggan : ${trx.customerName}\n")
        sb.append("-------------------------------\n")

        for (item in items) {
            sb.append("${item.productName}\n")
            val detail = "  ${item.quantity} ${item.unit} x ${item.price.toRupiah()}"
            val sub = item.subtotal.toRupiah()
            val spaces = maxOf(1, 31 - detail.length - sub.length)
            sb.append("$detail${" ".repeat(spaces)}$sub\n")
        }

        sb.append("-------------------------------\n")
        sb.append(formatLine("Subtotal", trx.subtotal.toRupiah()))
        if (trx.discount > 0) {
            sb.append(formatLine("Diskon", "-${trx.discount.toRupiah()}"))
        }
        if (trx.shippingFee > 0) {
            sb.append(formatLine("Ongkir", trx.shippingFee.toRupiah()))
        }
        sb.append(formatLine("TOTAL", trx.total.toRupiah()))
        sb.append(formatLine("Bayar (${trx.paymentMethod})", trx.payment.toRupiah()))
        sb.append(formatLine("Kembalian", trx.change.toRupiah()))
        sb.append("===============================\n")
        sb.append("  Terima kasih sudah belanja di\n")
        sb.append("       $storeName\n")
        sb.append("===============================\n")

        return sb.toString()
    }

    private fun formatLine(label: String, value: String): String {
        val spaces = maxOf(1, 31 - label.length - value.length)
        return "$label${" ".repeat(spaces)}$value\n"
    }

    /**
     * Share text file or plain receipt text.
     */
    fun shareText(context: Context, text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    /**
     * Share CSV file via Android Share Sheet.
     */
    fun shareCsvFile(context: Context, csvContent: String, fileName: String = "Laporan_Penjualan_Mama_Afnan.csv") {
        try {
            val file = File(context.cacheDir, fileName)
            file.writeText(csvContent, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Penjualan Kedai Mama Afnan")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan Laporan CSV"))
        } catch (e: Exception) {
            // Fallback to text sharing
            shareText(context, csvContent, "Laporan Penjualan CSV")
        }
    }

    /**
     * Share backup JSON file via Android Share Sheet.
     */
    fun shareBackupFile(
        context: Context,
        jsonContent: String,
        fileName: String = "Backup_Kedai_Mama_Afnan_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale("id", "ID")).format(Date())}.json"
    ) {
        try {
            val file = File(context.cacheDir, fileName)
            file.writeText(jsonContent, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Backup Kedai Mama Afnan ($fileName)")
                putExtra(Intent.EXTRA_TEXT, "File backup lengkap sistem kasir Kedai Mama Afnan (Barang, Stok, Kategori, Riwayat Transaksi).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan / Simpan File Backup"))
        } catch (e: Exception) {
            // Fallback to text sharing
            shareText(context, jsonContent, "Backup Kedai Mama Afnan")
        }
    }
}

