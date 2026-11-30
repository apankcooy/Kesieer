package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.TrendingUp

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.TransactionWithItems
import com.example.ui.components.MetricCard
import com.example.ui.components.SimpleBarChart
import com.example.ui.components.TopBrandHeader
import com.example.ui.theme.BentoCardBorderLight
import com.example.ui.theme.BentoError
import com.example.ui.theme.BentoErrorBg
import com.example.ui.theme.BentoErrorText
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryContainer
import com.example.ui.theme.BentoPrimaryDark
import com.example.ui.theme.BentoSecondary
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoSuccess
import com.example.ui.theme.BentoTertiary
import com.example.ui.theme.BentoTertiaryContainer
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.viewmodel.PosViewModel
import com.example.ui.viewmodel.ReportPeriod
import com.example.util.toFormattedDate
import com.example.util.toFormattedDateTime
import com.example.util.toRupiah
import java.util.Calendar

@Composable
fun IncomeReportScreen(
    viewModel: PosViewModel,
    onOpenReceipt: (TransactionWithItems) -> Unit,
    onOpenPrinterSettings: () -> Unit
) {
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val reportPeriod by viewModel.reportPeriod.collectAsStateWithLifecycle()
    val selectedDate by viewModel.reportSelectedDate.collectAsStateWithLifecycle()
    val printerSetting by viewModel.printerSetting.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var transactionToDelete by remember { mutableStateOf<TransactionWithItems?>(null) }
    var restoreStockOnDelete by remember { mutableStateOf(true) }

    val reportSummary = remember(allTransactions, reportPeriod, selectedDate) {
        viewModel.calculateReportSummary(allTransactions)
    }

    val periodTabs = listOf(
        ReportPeriod.HARIAN to "HARIAN",
        ReportPeriod.MINGGUAN to "MINGGUAN",
        ReportPeriod.BULANAN to "BULANAN"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideScreen = maxWidth >= 720.dp

        Column(modifier = Modifier.fillMaxSize()) {
            TopBrandHeader(
                title = printerSetting?.storeName ?: "Kedai Mama Afnan",
                subtitle = "Laporan Penjualan & Riwayat Kasir",
                logoUri = printerSetting?.storeLogoUri,
                logoPreset = printerSetting?.storeLogoPreset ?: "storefront",
                onPrinterClick = onOpenPrinterSettings
            )

            if (isWideScreen) {
                // Tablet / Wide Responsive Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Controls Row: Period Selector + Date Picker + Export CSV
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Bento Period Switcher
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, BentoCardBorderLight),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Row(modifier = Modifier.padding(4.dp)) {
                                periodTabs.forEach { (period, label) ->
                                    val isSelected = reportPeriod == period
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) BentoPrimary else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { viewModel.setReportPeriod(period) }
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(vertical = 11.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Date Picker Button
                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        val picked = Calendar.getInstance().apply {
                                            set(year, month, dayOfMonth)
                                        }.timeInMillis
                                        viewModel.setReportSelectedDate(picked)
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BentoCardBorderLight),
                            modifier = Modifier.testTag("report_date_picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = BentoPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedDate.toFormattedDate("dd MMMM yyyy"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Export CSV Button
                        Button(
                            onClick = { viewModel.exportTransactionsToCsv(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = BentoTertiary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("report_export_csv_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export CSV", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // 5 Metrics Row on Wide Screen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCard(
                            title = "Total Omzet",
                            value = reportSummary.totalRevenue.toRupiah(),
                            icon = Icons.Default.PointOfSale,
                            accentColor = BentoPrimary,
                            modifier = Modifier.weight(1f),
                            subtitle = when (reportPeriod) {
                                ReportPeriod.HARIAN -> "Omzet Hari Ini"
                                ReportPeriod.MINGGUAN -> "Omzet Minggu Ini"
                                ReportPeriod.BULANAN -> "Omzet Bulan Ini"
                            },
                            badgeText = "Omzet"
                        )
                        MetricCard(
                            title = "Pendapatan Ongkir",
                            value = reportSummary.totalShippingFee.toRupiah(),
                            icon = Icons.Default.LocalShipping,
                            accentColor = BentoSecondary,
                            modifier = Modifier.weight(1f),
                            subtitle = when (reportPeriod) {
                                ReportPeriod.HARIAN -> "Ongkir Hari Ini"
                                ReportPeriod.MINGGUAN -> "Ongkir Minggu Ini"
                                ReportPeriod.BULANAN -> "Ongkir Bulan Ini"
                            },
                            badgeText = "Ongkir"
                        )
                        MetricCard(
                            title = "Jumlah Transaksi",
                            value = "${reportSummary.transactionCount} Transaksi",
                            icon = Icons.Default.Receipt,
                            accentColor = BentoTertiary,
                            modifier = Modifier.weight(1f),
                            subtitle = "Total Volume",
                            badgeText = "Trx"
                        )
                        MetricCard(
                            title = "Item Terjual",
                            value = "${reportSummary.totalItemsSold} Pcs",
                            icon = Icons.Default.Inventory2,
                            accentColor = BentoPrimaryDark,
                            modifier = Modifier.weight(1f),
                            subtitle = "Kuantitas Barang",
                            badgeText = "Item"
                        )
                        MetricCard(
                            title = "Estimasi Profit",
                            value = reportSummary.estimatedProfit.toRupiah(),
                            icon = Icons.Default.TrendingUp,
                            accentColor = BentoSuccess,
                            modifier = Modifier.weight(1f),
                            subtitle = "Estimasi Laba",
                            badgeText = "Profit"
                        )
                    }


                    // 2-Pane Split: Chart on Left, Riwayat Transaksi on Right
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Left Column: Chart
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val chartTitle = when (reportPeriod) {
                                ReportPeriod.HARIAN -> "Grafik Penjualan Berdasarkan Jam"
                                ReportPeriod.MINGGUAN -> "Grafik Penjualan Setiap Hari"
                                ReportPeriod.BULANAN -> "Grafik Penjualan Mingguan"
                            }
                            SimpleBarChart(
                                data = reportSummary.chartData,
                                label = chartTitle,
                                barColor = BentoSecondary
                            )
                        }

                        // Right Column: Transaction List
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxSize()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Riwayat Transaksi",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = BentoTextPrimary
                                )
                                Surface(
                                    color = BentoPrimaryContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${reportSummary.transactions.size} Transaksi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BentoPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            if (reportSummary.transactions.isEmpty()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, BentoCardBorderLight)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Tidak ada transaksi pada periode ini.",
                                            color = BentoTextMuted
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(reportSummary.transactions, key = { it.transaction.id }) { item ->
                                        val trx = item.transaction
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onOpenReceipt(item) }
                                                .testTag("trx_item_${trx.id}"),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, BentoCardBorderLight),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = trx.transactionNumber,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Black,
                                                        color = BentoPrimary
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "${trx.transactionDate.toFormattedDateTime()} • ${trx.customerName}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = BentoTextSecondary
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = buildString {
                                                            append("${item.items.size} jenis • ${item.items.sumOf { it.quantity }} item")
                                                            if (trx.shippingFee > 0) {
                                                                append(" • Ongkir: ${trx.shippingFee.toRupiah()}")
                                                            }
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = BentoTextSecondary
                                                    )

                                                }

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.End,
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = trx.total.toRupiah(),
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Black,
                                                            color = BentoTextPrimary
                                                        )
                                                        Surface(
                                                            color = BentoPrimaryContainer,
                                                            shape = RoundedCornerShape(6.dp)
                                                        ) {
                                                            Text(
                                                                text = trx.paymentMethod,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = BentoPrimaryDark,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }

                                                    Surface(
                                                        color = BentoErrorBg,
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.size(36.dp)
                                                    ) {
                                                        IconButton(
                                                            onClick = {
                                                                transactionToDelete = item
                                                                restoreStockOnDelete = true
                                                            },
                                                            modifier = Modifier
                                                                .testTag("trx_delete_btn_${trx.id}")
                                                                .size(36.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.DeleteOutline,
                                                                contentDescription = "Hapus Transaksi Gagal",
                                                                tint = BentoError,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Compact Screen Layout (Phone)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        // Bento Period Segmented Switcher
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, BentoCardBorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(4.dp)) {
                                periodTabs.forEach { (period, label) ->
                                    val isSelected = reportPeriod == period
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) BentoPrimary else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { viewModel.setReportPeriod(period) }
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(vertical = 11.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Date Picker Row & Bento Export CSV Button
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cal = Calendar.getInstance().apply { timeInMillis = selectedDate }
                                    DatePickerDialog(
                                        context,
                                        { _, year, month, dayOfMonth ->
                                            val picked = Calendar.getInstance().apply {
                                                set(year, month, dayOfMonth)
                                            }.timeInMillis
                                            viewModel.setReportSelectedDate(picked)
                                        },
                                        cal.get(Calendar.YEAR),
                                        cal.get(Calendar.MONTH),
                                        cal.get(Calendar.DAY_OF_MONTH)
                                    ).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BentoCardBorderLight),
                                modifier = Modifier.testTag("report_date_picker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = BentoPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedDate.toFormattedDate("dd MMMM yyyy"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Button(
                                onClick = { viewModel.exportTransactionsToCsv(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = BentoTertiary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("report_export_csv_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Export CSV", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Bento Metric Cards (including Pendapatan Ongkir)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricCard(
                                    title = "Total Omzet",
                                    value = reportSummary.totalRevenue.toRupiah(),
                                    icon = Icons.Default.PointOfSale,
                                    accentColor = BentoPrimary,
                                    modifier = Modifier.weight(1f),
                                    subtitle = when (reportPeriod) {
                                        ReportPeriod.HARIAN -> "Omzet Hari Ini"
                                        ReportPeriod.MINGGUAN -> "Omzet Minggu Ini"
                                        ReportPeriod.BULANAN -> "Omzet Bulan Ini"
                                    },
                                    badgeText = "Omzet"
                                )
                                MetricCard(
                                    title = "Pendapatan Ongkir",
                                    value = reportSummary.totalShippingFee.toRupiah(),
                                    icon = Icons.Default.LocalShipping,
                                    accentColor = BentoSecondary,
                                    modifier = Modifier.weight(1f),
                                    subtitle = when (reportPeriod) {
                                        ReportPeriod.HARIAN -> "Ongkir Hari Ini"
                                        ReportPeriod.MINGGUAN -> "Ongkir Minggu Ini"
                                        ReportPeriod.BULANAN -> "Ongkir Bulan Ini"
                                    },
                                    badgeText = "Ongkir"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricCard(
                                    title = "Jumlah Transaksi",
                                    value = "${reportSummary.transactionCount} Transaksi",
                                    icon = Icons.Default.Receipt,
                                    accentColor = BentoTertiary,
                                    modifier = Modifier.weight(1f),
                                    subtitle = "Total Volume",
                                    badgeText = "Trx"
                                )
                                MetricCard(
                                    title = "Item Terjual",
                                    value = "${reportSummary.totalItemsSold} Pcs",
                                    icon = Icons.Default.Inventory2,
                                    accentColor = BentoPrimaryDark,
                                    modifier = Modifier.weight(1f),
                                    subtitle = "Kuantitas Barang",
                                    badgeText = "Item"
                                )
                            }
                            MetricCard(
                                title = "Estimasi Profit",
                                value = reportSummary.estimatedProfit.toRupiah(),
                                icon = Icons.Default.TrendingUp,
                                accentColor = BentoSuccess,
                                modifier = Modifier.fillMaxWidth(),
                                subtitle = "Estimasi Laba Bersih",
                                badgeText = "Profit"
                            )

                        }
                    }


                    // Bento Chart Card
                    item {
                        val chartTitle = when (reportPeriod) {
                            ReportPeriod.HARIAN -> "Grafik Penjualan Berdasarkan Jam"
                            ReportPeriod.MINGGUAN -> "Grafik Penjualan Setiap Hari"
                            ReportPeriod.BULANAN -> "Grafik Penjualan Mingguan"
                        }
                        SimpleBarChart(
                            data = reportSummary.chartData,
                            label = chartTitle,
                            barColor = BentoSecondary
                        )
                    }

                    // Transaction History Header
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Riwayat Transaksi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = BentoTextPrimary
                            )
                            Surface(
                                color = BentoPrimaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${reportSummary.transactions.size} Transaksi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BentoPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Bento Transaction History Cards
                    if (reportSummary.transactions.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, BentoCardBorderLight)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Tidak ada transaksi pada periode ini.",
                                        color = BentoTextMuted
                                    )
                                }
                            }
                        }
                    } else {
                        items(reportSummary.transactions, key = { it.transaction.id }) { item ->
                            val trx = item.transaction
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenReceipt(item) }
                                    .testTag("trx_item_${trx.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, BentoCardBorderLight),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = trx.transactionNumber,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Black,
                                            color = BentoPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${trx.transactionDate.toFormattedDateTime()} • ${trx.customerName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BentoTextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = buildString {
                                                append("${item.items.size} jenis • ${item.items.sumOf { it.quantity }} item")
                                                if (trx.shippingFee > 0) {
                                                    append(" • Ongkir: ${trx.shippingFee.toRupiah()}")
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BentoTextSecondary
                                        )

                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = trx.total.toRupiah(),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Black,
                                                color = BentoTextPrimary
                                            )
                                            Surface(
                                                color = BentoPrimaryContainer,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = trx.paymentMethod,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BentoPrimaryDark,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Surface(
                                            color = BentoErrorBg,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    transactionToDelete = item
                                                    restoreStockOnDelete = true
                                                },
                                                modifier = Modifier
                                                    .testTag("trx_delete_btn_${trx.id}")
                                                    .size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "Hapus Transaksi Gagal",
                                                    tint = BentoError,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(30.dp))
                        }
                    }
                }
            }
        }
    }

    // DELETE TRANSACTION CONFIRMATION DIALOG
    transactionToDelete?.let { trxItem ->
        val trx = trxItem.transaction
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(BentoErrorBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = BentoError,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Hapus Transaksi?",
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Apakah Anda yakin ingin menghapus transaksi ${trx.transactionNumber} (${trx.total.toRupiah()})? Tindakan ini berguna untuk membatalkan transaksi yang kemungkinan salah input atau gagal cetak.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BentoTextSecondary
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, BentoCardBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Rincian Item (${trxItem.items.size} jenis):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                            trxItem.items.forEach { item ->
                                Text(
                                    text = "• ${item.productName} (${item.quantity} ${item.unit}) = ${item.subtotal.toRupiah()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                            }
                        }
                    }

                    // Checkbox Restore Stock
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { restoreStockOnDelete = !restoreStockOnDelete }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = restoreStockOnDelete,
                            onCheckedChange = { restoreStockOnDelete = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = BentoPrimary,
                                uncheckedColor = BentoTextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Kembalikan stok barang ke inventaris",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                            Text(
                                text = "Stok produk akan otomatis bertambah kembali",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoTextSecondary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(trxItem, restoreStockOnDelete)
                        transactionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoError),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_confirm_delete_trx")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ya, Hapus Transaksi", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { transactionToDelete = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Batal")
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}
