package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ThermalReceiptCard
import com.example.ui.theme.BentoCardBorderLight
import com.example.ui.theme.BentoError
import com.example.ui.theme.BentoErrorBg
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoSecondary
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.viewmodel.PosViewModel
import com.example.util.BackupRestoreHelper
import com.example.util.toRupiah

@Composable
fun ReceiptScreen(
    viewModel: PosViewModel,
    onBackToCashier: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    val context = LocalContext.current
    val currentTrx by viewModel.currentReceiptTransaction.collectAsStateWithLifecycle()
    val printerSetting by viewModel.printerSetting.collectAsStateWithLifecycle()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var restoreStockOnDelete by remember { mutableStateOf(true) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideScreen = maxWidth >= 720.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // App Bar
            Surface(
                color = BentoPrimary,
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackToCashier) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Preview Struk Pembayaran",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (currentTrx == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Tidak ada transaksi untuk ditampilkan.")
                }
            } else {
                val trx = currentTrx!!

                if (isWideScreen) {
                    // Wide Screen: Dual Pane (Left: Receipt Preview, Right: Action Panel)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Left: Thermal Receipt
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                ThermalReceiptCard(
                                    trxWithItems = trx,
                                    printerSetting = printerSetting
                                )
                            }
                        }

                        // Right: Actions Bento Panel
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Aksi Struk & Pembayaran",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )

                            // CETAK STRUK
                            Button(
                                onClick = { viewModel.printCurrentReceipt() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("receipt_btn_print"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("CETAK STRUK (BLUETOOTH)", fontWeight = FontWeight.Black, fontSize = 15.sp)
                            }

                            // BAGIKAN STRUK / KUITANSI (GAMBAR)
                            Button(
                                onClick = {
                                    BackupRestoreHelper.shareReceiptImage(
                                        context = context,
                                        trxWithItems = trx,
                                        printerSetting = printerSetting
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("receipt_btn_download"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("BAGIKAN KUITANSI (GAMBAR)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            // TINGGALKAN / TRANSAKSI BARU
                            OutlinedButton(
                                onClick = onBackToCashier,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("receipt_btn_leave"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("TRANSAKSI BARU (KEMBALI)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            // HAPUS TRANSAKSI GAGAL
                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("receipt_btn_delete"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BentoError.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = BentoError, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("HAPUS TRANSAKSI GAGAL / SALAH", color = BentoError, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    // Compact Phone Layout
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            ThermalReceiptCard(
                                trxWithItems = trx,
                                printerSetting = printerSetting
                            )
                        }

                        // Action Buttons: CETAK STRUK, DOWNLOAD STRUK, TINGGALKAN
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // CETAK STRUK
                                Button(
                                    onClick = { viewModel.printCurrentReceipt() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("receipt_btn_print"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("CETAK STRUK (BLUETOOTH)", fontWeight = FontWeight.Black, fontSize = 15.sp)
                                }

                                // BAGIKAN STRUK / KUITANSI (GAMBAR)
                                Button(
                                    onClick = {
                                        BackupRestoreHelper.shareReceiptImage(
                                            context = context,
                                            trxWithItems = trx,
                                            printerSetting = printerSetting
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("receipt_btn_download"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("BAGIKAN KUITANSI (GAMBAR)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }

                                // TINGGALKAN / TRANSAKSI BARU
                                OutlinedButton(
                                    onClick = onBackToCashier,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("receipt_btn_leave"),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("TRANSAKSI BARU (KEMBALI)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }

                                // HAPUS TRANSAKSI GAGAL
                                OutlinedButton(
                                    onClick = { showDeleteDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("receipt_btn_delete"),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, BentoError.copy(alpha = 0.5f))
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = BentoError, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("HAPUS TRANSAKSI GAGAL / SALAH", color = BentoError, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(30.dp))
                        }
                    }
                }

                // DELETE DIALOG
                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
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
                                text = "Hapus Transaksi Ini?",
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
                                    text = "Apakah Anda ingin menghapus transaksi ${trx.transaction.transactionNumber} (${trx.transaction.total.toRupiah()})?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BentoTextSecondary
                                )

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
                                            text = "Stok barang yang ada di struk ini akan dikembalikan",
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
                                    viewModel.deleteTransaction(trx, restoreStockOnDelete)
                                    showDeleteDialog = false
                                    onBackToCashier()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BentoError),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ya, Hapus Transaksi", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            OutlinedButton(
                                onClick = { showDeleteDialog = false },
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
        }
    }
}
