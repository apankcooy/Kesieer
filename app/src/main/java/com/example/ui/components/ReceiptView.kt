package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PrinterSettingEntity
import com.example.data.model.TransactionWithItems
import com.example.util.toFormattedDateTime
import com.example.util.toRupiah

// High-contrast ink colors guaranteed to be ultra-clear on white paper regardless of app theme
private val ThermalPaperBg = Color(0xFFFFFFFF)
private val ThermalInkBlack = Color(0xFF111827) // Jet Black
private val ThermalInkCharcoal = Color(0xFF374151) // Deep Charcoal
private val ThermalInkSlate = Color(0xFF4B5563) // Crisp Slate
private val ThermalInkTeal = Color(0xFF0F766E) // Deep Teal
private val ThermalInkGreen = Color(0xFF15803D) // Forest Green
private val ThermalInkRed = Color(0xFFB91C1C) // Deep Red

@Composable
fun ThermalReceiptCard(
    trxWithItems: TransactionWithItems,
    printerSetting: PrinterSettingEntity?,
    modifier: Modifier = Modifier
) {
    val trx = trxWithItems.transaction
    val items = trxWithItems.items
    val storeName = printerSetting?.storeName ?: "KEDAI MAMA AFNAN"
    val storeAddress = printerSetting?.storeAddress ?: "Makanan & Sembako Murah"
    val storePhone = printerSetting?.storePhone ?: "0812-3456-7890"
    val footerMsg = printerSetting?.footerMessage ?: "Terima kasih sudah belanja di Kedai Mama Afnan"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, shape = RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = ThermalPaperBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, Color(0xFFCBD5E1))
    ) {
        CompositionLocalProvider(LocalContentColor provides ThermalInkBlack) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Store Logo / Badge
                StoreLogoDisplay(
                    logoUri = printerSetting?.storeLogoUri,
                    logoPreset = printerSetting?.storeLogoPreset ?: "storefront",
                    size = 52.dp,
                    containerColor = Color(0xFFF1F5F9),
                    iconTint = ThermalInkTeal
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Store Info - High Contrast
                Text(
                    text = storeName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    color = ThermalInkBlack,
                    letterSpacing = 1.sp
                )
                Text(
                    text = storeAddress,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = ThermalInkCharcoal,
                    textAlign = TextAlign.Center
                )
                if (storePhone.isNotBlank()) {
                    Text(
                        text = "Telp/WA: $storePhone",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = ThermalInkCharcoal,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                DashedDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Metadata
                ReceiptMetaRow("No. Transaksi", trx.transactionNumber)
                ReceiptMetaRow("Tanggal", trx.transactionDate.toFormattedDateTime())
                ReceiptMetaRow("Pelanggan", trx.customerName)
                ReceiptMetaRow("Pembayaran", trx.paymentMethod)

                Spacer(modifier = Modifier.height(12.dp))
                DashedDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Items List
                items.forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = item.productName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ThermalInkBlack,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "  ${item.quantity} ${item.unit} x ${item.price.toRupiah()}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = ThermalInkCharcoal,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = item.subtotal.toRupiah(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = ThermalInkBlack,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                DashedDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Calculation Summary
                ReceiptSummaryRow("Subtotal", trx.subtotal.toRupiah())
                if (trx.discount > 0) {
                    ReceiptSummaryRow("Diskon", "-${trx.discount.toRupiah()}", isNegative = true)
                }
                if (trx.shippingFee > 0) {
                    ReceiptSummaryRow("Ongkos Kirim", trx.shippingFee.toRupiah())
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 1.5.dp,
                    color = ThermalInkSlate
                )

                // Grand Total Highlight Box
                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = ThermalInkBlack,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = trx.total.toRupiah(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = ThermalInkBlack,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                ReceiptSummaryRow("Tunai / Dibayar", trx.payment.toRupiah())
                ReceiptSummaryRow("Kembalian", trx.change.toRupiah(), isHighlight = true)

                Spacer(modifier = Modifier.height(16.dp))
                DashedDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Footer Greeting
                Text(
                    text = footerMsg,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    color = ThermalInkCharcoal
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Barang yang sudah dibeli tidak dapat ditukar/dikembalikan",
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    color = ThermalInkSlate,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun DashedDivider() {
    Text(
        text = "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -",
        color = ThermalInkSlate,
        letterSpacing = 1.sp,
        maxLines = 1,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun ReceiptMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = ThermalInkCharcoal,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = ThermalInkBlack,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun ReceiptSummaryRow(
    label: String,
    value: String,
    isNegative: Boolean = false,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            color = if (isHighlight) ThermalInkGreen else ThermalInkBlack,
            fontWeight = if (isHighlight) FontWeight.Black else FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            color = when {
                isNegative -> ThermalInkRed
                isHighlight -> ThermalInkGreen
                else -> ThermalInkBlack
            },
            fontWeight = if (isHighlight) FontWeight.Black else FontWeight.Bold
        )
    }
}
