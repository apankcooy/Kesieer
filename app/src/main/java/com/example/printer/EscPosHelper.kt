package com.example.printer

import com.example.data.model.PrinterSettingEntity
import com.example.data.model.TransactionWithItems
import com.example.util.toRupiah
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object EscPosHelper {

    // ESC/POS Command Constants
    val ESC: Byte = 0x1B
    val GS: Byte = 0x1D
    val LF: Byte = 0x0A

    // Initialize printer
    val INIT = byteArrayOf(ESC, '@'.code.toByte())

    // Alignment
    val ALIGN_LEFT = byteArrayOf(ESC, 'a'.code.toByte(), 0x00)
    val ALIGN_CENTER = byteArrayOf(ESC, 'a'.code.toByte(), 0x01)
    val ALIGN_RIGHT = byteArrayOf(ESC, 'a'.code.toByte(), 0x02)

    // Text emphasis
    val BOLD_ON = byteArrayOf(ESC, 'E'.code.toByte(), 0x01)
    val BOLD_OFF = byteArrayOf(ESC, 'E'.code.toByte(), 0x00)

    // Text sizing
    val SIZE_NORMAL = byteArrayOf(GS, '!'.code.toByte(), 0x00)
    val SIZE_DOUBLE_HEIGHT = byteArrayOf(GS, '!'.code.toByte(), 0x01)
    val SIZE_DOUBLE_WIDTH = byteArrayOf(GS, '!'.code.toByte(), 0x10)
    val SIZE_DOUBLE_BOTH = byteArrayOf(GS, '!'.code.toByte(), 0x11)

    // Feed and Cut
    val FEED_3 = byteArrayOf(ESC, 'd'.code.toByte(), 0x03)
    val PAPER_CUT = byteArrayOf(GS, 'V'.code.toByte(), 0x42, 0x00)

    /**
     * Builds ESC/POS bytes for thermal receipt printing.
     */
    fun buildReceiptBytes(
        trxWithItems: TransactionWithItems,
        setting: PrinterSettingEntity
    ): ByteArray {
        val out = ByteArrayOutputStream()
        val cols = if (setting.paperSize == 80) 48 else 32
        val sepLine = "-".repeat(cols)
        val doubleSepLine = "=".repeat(cols)

        val trx = trxWithItems.transaction
        val items = trxWithItems.items

        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        val dateStr = sdf.format(Date(trx.transactionDate))

        // Init printer
        out.write(INIT)

        // Store Header (Centered & Bold)
        out.write(ALIGN_CENTER)
        out.write(BOLD_ON)
        out.write(SIZE_DOUBLE_HEIGHT)
        out.write("${setting.storeName}\n".toByteArray(Charsets.ISO_8859_1))
        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)
        if (setting.storeAddress.isNotBlank()) {
            out.write("${setting.storeAddress}\n".toByteArray(Charsets.ISO_8859_1))
        }
        if (setting.storePhone.isNotBlank()) {
            out.write("Telp: ${setting.storePhone}\n".toByteArray(Charsets.ISO_8859_1))
        }
        out.write("$doubleSepLine\n".toByteArray(Charsets.ISO_8859_1))

        // Transaction Info (Left aligned)
        out.write(ALIGN_LEFT)
        out.write(formatTwoColumns("No: ${trx.transactionNumber}", "", cols).toByteArray(Charsets.ISO_8859_1))
        out.write(formatTwoColumns("Tgl: $dateStr", "", cols).toByteArray(Charsets.ISO_8859_1))
        out.write(formatTwoColumns("Pelanggan: ${trx.customerName}", "Kasir: Mama", cols).toByteArray(Charsets.ISO_8859_1))
        out.write("$sepLine\n".toByteArray(Charsets.ISO_8859_1))

        // Items
        for (item in items) {
            // Item title (bold)
            out.write(BOLD_ON)
            out.write("${item.productName}\n".toByteArray(Charsets.ISO_8859_1))
            out.write(BOLD_OFF)

            // Qty x Price and Subtotal
            val leftDetail = "  ${item.quantity} ${item.unit} x ${item.price.toRupiah()}"
            val rightSubtotal = item.subtotal.toRupiah()
            out.write(formatTwoColumns(leftDetail, rightSubtotal, cols).toByteArray(Charsets.ISO_8859_1))
        }

        out.write("$sepLine\n".toByteArray(Charsets.ISO_8859_1))

        // Totals summary
        out.write(formatTwoColumns("Subtotal:", trx.subtotal.toRupiah(), cols).toByteArray(Charsets.ISO_8859_1))

        if (trx.discount > 0) {
            out.write(formatTwoColumns("Diskon:", "-${trx.discount.toRupiah()}", cols).toByteArray(Charsets.ISO_8859_1))
        }

        if (trx.shippingFee > 0) {
            out.write(formatTwoColumns("Ongkir:", trx.shippingFee.toRupiah(), cols).toByteArray(Charsets.ISO_8859_1))
        }

        out.write(BOLD_ON)
        out.write(formatTwoColumns("TOTAL:", trx.total.toRupiah(), cols).toByteArray(Charsets.ISO_8859_1))
        out.write(BOLD_OFF)

        out.write(formatTwoColumns("Bayar (${trx.paymentMethod}):", trx.payment.toRupiah(), cols).toByteArray(Charsets.ISO_8859_1))
        out.write(formatTwoColumns("Kembalian:", trx.change.toRupiah(), cols).toByteArray(Charsets.ISO_8859_1))

        out.write("$doubleSepLine\n".toByteArray(Charsets.ISO_8859_1))

        // Footer Message
        out.write(ALIGN_CENTER)
        out.write("${setting.footerMessage}\n".toByteArray(Charsets.ISO_8859_1))
        out.write("Barang yang sudah dibeli\ntidak dapat ditukar/dikembalikan\n".toByteArray(Charsets.ISO_8859_1))

        // Feed & Cut
        out.write(FEED_3)
        out.write(PAPER_CUT)

        return out.toByteArray()
    }

    /**
     * Builds ESC/POS test receipt bytes.
     */
    fun buildTestReceiptBytes(setting: PrinterSettingEntity): ByteArray {
        val out = ByteArrayOutputStream()
        val cols = if (setting.paperSize == 80) 48 else 32
        val doubleSepLine = "=".repeat(cols)

        out.write(INIT)
        out.write(ALIGN_CENTER)
        out.write(BOLD_ON)
        out.write(SIZE_DOUBLE_HEIGHT)
        out.write("${setting.storeName}\n".toByteArray(Charsets.ISO_8859_1))
        out.write(SIZE_NORMAL)
        out.write(BOLD_OFF)
        out.write("TES CETAK PRINTER BLUETOOTH\n".toByteArray(Charsets.ISO_8859_1))
        out.write("$doubleSepLine\n".toByteArray(Charsets.ISO_8859_1))
        out.write(ALIGN_LEFT)
        out.write("Status: Koneksi Berhasil\n".toByteArray(Charsets.ISO_8859_1))
        out.write("Ukuran Kertas: ${setting.paperSize}mm ($cols kolom)\n".toByteArray(Charsets.ISO_8859_1))
        val nowStr = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("id", "ID")).format(Date())
        out.write("Waktu: $nowStr\n".toByteArray(Charsets.ISO_8859_1))
        out.write("$doubleSepLine\n".toByteArray(Charsets.ISO_8859_1))
        out.write(ALIGN_CENTER)
        out.write("Printer siap digunakan untuk kasir!\n".toByteArray(Charsets.ISO_8859_1))
        out.write(FEED_3)
        out.write(PAPER_CUT)

        return out.toByteArray()
    }

    private fun formatTwoColumns(left: String, right: String, totalWidth: Int): String {
        val spaceCount = totalWidth - left.length - right.length
        return if (spaceCount > 0) {
            left + " ".repeat(spaceCount) + right + "\n"
        } else {
            // If text exceeds width, put right text on new line
            left + "\n" + " ".repeat(maxOf(0, totalWidth - right.length)) + right + "\n"
        }
    }
}
