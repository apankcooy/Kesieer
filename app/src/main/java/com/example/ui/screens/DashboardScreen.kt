package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.printer.PrinterStatus
import com.example.ui.components.MetricCard
import com.example.ui.components.SimpleBarChart
import com.example.ui.components.TopBrandHeader
import com.example.ui.theme.BentoCardBorderLight
import com.example.ui.theme.BentoError
import com.example.ui.theme.BentoErrorBg
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryContainer
import com.example.ui.theme.BentoPrimaryDark
import com.example.ui.theme.BentoSecondary
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoSuccess
import com.example.ui.theme.BentoSuccessBg
import com.example.ui.theme.BentoTertiary
import com.example.ui.theme.BentoTertiaryContainer
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.BentoWarning
import com.example.ui.theme.BentoWarningBg
import com.example.ui.viewmodel.PosViewModel
import com.example.util.toFormattedDate
import com.example.util.toRupiah
import java.util.Date

@Composable
fun DashboardScreen(
    viewModel: PosViewModel,
    onNavigateToCashier: () -> Unit,
    onNavigateToAddProduct: () -> Unit,
    onNavigateToPrinterSettings: () -> Unit
) {
    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val printerSetting by viewModel.printerSetting.collectAsStateWithLifecycle()
    val printerStatus by viewModel.printerStatus.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()

    val lowStockCount = remember(allProducts) {
        allProducts.count { it.stock in 1..5 }
    }
    val outOfStockCount = remember(allProducts) {
        allProducts.count { it.stock <= 0 }
    }

    val todayDateString = remember {
        Date().time.toFormattedDate("EEEE, dd MMMM yyyy")
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideScreen = maxWidth >= 760.dp
        val horizontalPadding = if (isWideScreen) 24.dp else 16.dp

        Column(modifier = Modifier.fillMaxSize()) {
            TopBrandHeader(
                title = printerSetting?.storeName ?: "Kedai Mama Afnan",
                subtitle = printerSetting?.storeDescription ?: "POS Kasir & Toko Sembako",
                logoUri = printerSetting?.storeLogoUri,
                logoPreset = printerSetting?.storeLogoPreset ?: "storefront",
                onPrinterClick = onNavigateToPrinterSettings
            )

            if (isWideScreen) {
                // TABLET / WIDE SCREEN: 2-PANE RESPONSIVE DASHBOARD
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPadding, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // LEFT COLUMN (Hero + Quick Actions + 4-Card Metrics Grid)
                    LazyColumn(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Hero Banner
                        item {
                            DashboardHeroBanner(
                                storeName = printerSetting?.storeName ?: "Kedai Mama Afnan",
                                todayDateString = todayDateString,
                                printerStatus = printerStatus,
                                onNavigateToPrinterSettings = onNavigateToPrinterSettings
                            )
                        }

                        // Quick Actions
                        item {
                            DashboardQuickActions(
                                onNavigateToCashier = onNavigateToCashier,
                                onNavigateToAddProduct = onNavigateToAddProduct
                            )
                        }

                        // Low Stock Alert
                        if (lowStockCount > 0 || outOfStockCount > 0) {
                            item {
                                StockAlertBanner(
                                    lowStockCount = lowStockCount,
                                    outOfStockCount = outOfStockCount,
                                    onClick = onNavigateToAddProduct
                                )
                            }
                        }

                        // 4 Metrics Grid (2x2)
                        item {
                            DashboardMetricsSection(dashboardSummary = dashboardSummary)
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }

                    // RIGHT COLUMN (7-Day Sales Chart + Top Selling Products)
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Sales Chart
                        item {
                            SimpleBarChart(
                                data = dashboardSummary.last7DaysSales,
                                label = "Penjualan 7 Hari Terakhir",
                                barColor = BentoPrimary
                            )
                        }

                        // Top Products
                        item {
                            TopSellingProductsCard(dashboardSummary = dashboardSummary)
                        }

                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            } else {
                // PHONE / COMPACT SCREEN: SINGLE COLUMN FLOW
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = horizontalPadding),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        DashboardHeroBanner(
                            storeName = printerSetting?.storeName ?: "Kedai Mama Afnan",
                            todayDateString = todayDateString,
                            printerStatus = printerStatus,
                            onNavigateToPrinterSettings = onNavigateToPrinterSettings
                        )
                    }

                    item {
                        DashboardQuickActions(
                            onNavigateToCashier = onNavigateToCashier,
                            onNavigateToAddProduct = onNavigateToAddProduct
                        )
                    }

                    if (lowStockCount > 0 || outOfStockCount > 0) {
                        item {
                            StockAlertBanner(
                                lowStockCount = lowStockCount,
                                outOfStockCount = outOfStockCount,
                                onClick = onNavigateToAddProduct
                            )
                        }
                    }

                    item {
                        DashboardMetricsSection(dashboardSummary = dashboardSummary)
                    }

                    item {
                        SimpleBarChart(
                            data = dashboardSummary.last7DaysSales,
                            label = "Penjualan 7 Hari Terakhir",
                            barColor = BentoPrimary
                        )
                    }

                    item {
                        TopSellingProductsCard(dashboardSummary = dashboardSummary)
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeroBanner(
    storeName: String,
    todayDateString: String,
    printerStatus: PrinterStatus,
    onNavigateToPrinterSettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = BentoPrimary),
        border = BorderStroke(1.dp, BentoPrimaryDark)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_store_banner),
                contentDescription = "Store Banner",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(22.dp)),
                contentScale = ContentScale.Crop,
                alpha = 0.35f
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                BentoPrimaryDark.copy(alpha = 0.92f),
                                BentoPrimary.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = todayDateString,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Surface(
                        color = if (printerStatus is PrinterStatus.Connected) BentoSuccess else Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { onNavigateToPrinterSettings() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (printerStatus is PrinterStatus.Connected) "Printer ON" else "Printer OFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = storeName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Sistem Kasir Offline, Cepat & Siap Cetak Struk Bluetooth",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.90f)
                )
            }
        }
    }
}

@Composable
private fun DashboardQuickActions(
    onNavigateToCashier: () -> Unit,
    onNavigateToAddProduct: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier
                .weight(1.2f)
                .height(82.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable { onNavigateToCashier() }
                .testTag("dashboard_btn_new_transaction"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = BentoPrimary),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Transaksi Baru",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Buka menu kasir",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .height(82.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable { onNavigateToAddProduct() }
                .testTag("dashboard_btn_add_product"),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = BentoSecondaryContainer),
            border = BorderStroke(1.dp, BentoSecondary.copy(alpha = 0.2f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "+ Barang",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = BentoSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tambah stok",
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoSecondary.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BentoSecondary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = BentoSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StockAlertBanner(
    lowStockCount: Int,
    outOfStockCount: Int,
    onClick: () -> Unit
) {
    Surface(
        color = if (outOfStockCount > 0) BentoErrorBg else BentoWarningBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (outOfStockCount > 0) BentoError.copy(alpha = 0.3f) else BentoWarning.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (outOfStockCount > 0) BentoError else BentoWarning,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (outOfStockCount > 0) "$outOfStockCount stok habis & $lowStockCount stok menipis!" else "$lowStockCount barang stok menipis",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (outOfStockCount > 0) BentoError else BentoWarning
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = if (outOfStockCount > 0) BentoError else BentoWarning,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun DashboardMetricsSection(dashboardSummary: com.example.ui.viewmodel.DashboardSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ringkasan Hari Ini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = BentoTextPrimary
            )
            Surface(
                color = BentoPrimaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "HARI INI",
                    style = MaterialTheme.typography.labelSmall,
                    color = BentoPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = "Total Penjualan",
                value = dashboardSummary.todayRevenue.toRupiah(),
                icon = Icons.Default.PointOfSale,
                accentColor = BentoPrimary,
                modifier = Modifier.weight(1f),
                subtitle = "Omzet Hari Ini",
                badgeText = "Omzet"
            )
            MetricCard(
                title = "Jumlah Transaksi",
                value = "${dashboardSummary.todayTransactionCount} Trx",
                icon = Icons.Default.ReceiptLong,
                accentColor = BentoSecondary,
                modifier = Modifier.weight(1f),
                subtitle = "Transaksi Selesai",
                badgeText = "Volume"
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                title = "Item Terjual",
                value = "${dashboardSummary.todayItemsSold} Pcs",
                icon = Icons.Default.Inventory,
                accentColor = BentoTertiary,
                modifier = Modifier.weight(1f),
                subtitle = "Kuantitas Barang",
                badgeText = "Item"
            )
            MetricCard(
                title = "Estimasi Profit",
                value = dashboardSummary.todayProfit.toRupiah(),
                icon = Icons.Default.TrendingUp,
                accentColor = BentoSuccess,
                modifier = Modifier.weight(1f),
                subtitle = "Keuntungan Bersih",
                badgeText = "Laba"
            )
        }
    }
}

@Composable
private fun TopSellingProductsCard(dashboardSummary: com.example.ui.viewmodel.DashboardSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BentoCardBorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Produk Paling Laris",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoTextPrimary
                    )
                    Text(
                        text = "Top barang berdasar kuantitas",
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BentoSecondary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = BentoSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (dashboardSummary.topSellingProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada data penjualan tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BentoTextMuted
                    )
                }
            } else {
                dashboardSummary.topSellingProducts.forEachIndexed { index, (productName, qty) ->
                    val rankColor = when (index) {
                        0 -> BentoSecondary
                        1 -> BentoPrimary
                        2 -> BentoTertiary
                        else -> BentoTextSecondary
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(rankColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = rankColor,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = productName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = BentoTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = BentoPrimaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "$qty terjual",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
