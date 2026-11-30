package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette

import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.printer.PrinterStatus
import com.example.ui.components.StoreLogoDisplay
import com.example.ui.theme.BentoCardBorderLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.theme.BentoError
import com.example.ui.theme.BentoErrorBg
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryContainer
import com.example.ui.theme.BentoPrimaryDark
import com.example.ui.theme.BentoSecondary
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoSecondaryDark
import com.example.ui.theme.BentoSuccess
import com.example.ui.theme.BentoSuccessBg
import com.example.ui.theme.BentoTertiary
import com.example.ui.theme.BentoTertiaryContainer
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.BentoWarning
import com.example.ui.theme.BentoWarningBg
import com.example.ui.theme.AppThemeColor
import com.example.ui.theme.AppFontColorTheme
import com.example.ui.viewmodel.PosViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrinterSettingsScreen(
    viewModel: PosViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val printerSetting by viewModel.printerSetting.collectAsStateWithLifecycle()
    val printerStatus by viewModel.printerStatus.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanningPrinter.collectAsStateWithLifecycle()
    val discoveredDevices by viewModel.discoveredPrinters.collectAsStateWithLifecycle()
    val currentFontSizeTheme by viewModel.fontSizeTheme.collectAsStateWithLifecycle()
    val currentAppThemeColor by viewModel.appThemeColor.collectAsStateWithLifecycle()
    val currentAppFontColorTheme by viewModel.appFontColorTheme.collectAsStateWithLifecycle()


    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreJsonInput by remember { mutableStateOf("") }

    // Store Profile Form States
    var storeName by remember(printerSetting) {
        mutableStateOf(printerSetting?.storeName ?: "KEDAI MAMA AFNAN")
    }
    var storeDescription by remember(printerSetting) {
        mutableStateOf(printerSetting?.storeDescription ?: "Makanan Lezat & Sembako Murah Berkualitas")
    }
    var storeAddress by remember(printerSetting) {
        mutableStateOf(printerSetting?.storeAddress ?: "Jl. Raya Utama No. 12, Indonesia")
    }
    var storePhone by remember(printerSetting) {
        mutableStateOf(printerSetting?.storePhone ?: "0812-3456-7890")
    }
    var footerMessage by remember(printerSetting) {
        mutableStateOf(printerSetting?.footerMessage ?: "Terima kasih sudah belanja di Kedai Mama Afnan")
    }
    var paperSize by remember(printerSetting) {
        mutableStateOf(printerSetting?.paperSize ?: 58)
    }
    var storeLogoUri by remember(printerSetting) {
        mutableStateOf(printerSetting?.storeLogoUri)
    }
    var storeLogoPreset by remember(printerSetting) {
        mutableStateOf(printerSetting?.storeLogoPreset ?: "storefront")
    }

    // Photo picker launcher for custom store logo
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            storeLogoUri = uri.toString()
            viewModel.updateStoreLogo(uri.toString(), storeLogoPreset)
        }
    }

    val clipboardManager = LocalClipboardManager.current

    // File picker launcher for restoring JSON backup directly from device storage
    val restoreFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.restoreBackupFromUri(context, uri)
            showRestoreDialog = false
        }
    }

    // Save document launcher for saving backup file directly into local storage (Downloads/Documents)
    val saveBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.saveBackupToUri(context, uri)
        }
    }

    // Preset logo choices
    val presetLogos = listOf(
        Triple("storefront", "Toko Sembako", Icons.Outlined.Storefront),
        Triple("restaurant", "Kuliner / Makanan", Icons.Default.Restaurant),
        Triple("coffee", "Kopi & Minuman", Icons.Default.LocalCafe),
        Triple("grocery", "Pasar / Sayur", Icons.Default.LocalGroceryStore),
        Triple("shopping_bag", "Belanja Retail", Icons.Outlined.ShoppingBag),
        Triple("bakery", "Kue & Bakery", Icons.Default.BakeryDining),
        Triple("star", "Brand Spesial", Icons.Default.Star)
    )

    // Bluetooth Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            viewModel.startScanPrinters()
        }
    }

    fun checkAndStartScan() {
        val permissionsToRequest = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.BLUETOOTH_SCAN)
            }
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        } else {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        if (permissionsToRequest.isEmpty()) {
            viewModel.startScanPrinters()
        } else {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Bento App Bar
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
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Seting Toko & Printer",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Edit Profil, Logo, Bluetooth Thermal & Backup",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .align(Alignment.TopCenter)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // ==========================================
            // 1. SECTION: PROFIL & IDENTITAS TOKO (LOGO, NAMA, DESKRIPSI)
            // ==========================================
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_store_profile"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BentoCardBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BentoPrimaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Storefront,
                                        contentDescription = null,
                                        tint = BentoPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Identitas & Profil Toko",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = BentoTextPrimary
                                    )
                                    Text(
                                        text = "Ubah logo, nama toko, deskripsi & kontak",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BentoTextSecondary
                                    )
                                }
                            }
                        }

                        // Logo Editor Area
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, BentoCardBorderLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Logo Toko / Kedai",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoTextPrimary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    // Logo Preview Box
                                    Box(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(BentoPrimaryContainer)
                                            .border(2.dp, BentoPrimary, RoundedCornerShape(18.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!storeLogoUri.isNullOrBlank()) {
                                            AsyncImage(
                                                model = storeLogoUri,
                                                contentDescription = "Logo Toko",
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(18.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            val icon = presetLogos.firstOrNull { it.first == storeLogoPreset }?.third ?: Icons.Outlined.Storefront
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = "Preset Logo",
                                                tint = BentoPrimary,
                                                modifier = Modifier.size(40.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Button(
                                            onClick = { photoPickerLauncher.launch("image/*") },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("btn_pick_store_logo")
                                        ) {
                                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Pilih dari Galeri HP", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        if (!storeLogoUri.isNullOrBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    storeLogoUri = null
                                                    viewModel.updateStoreLogo(null, storeLogoPreset)
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = null, tint = BentoError, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Hapus Foto (Pakai Icon)", color = BentoError, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }

                                // Preset Icons Options
                                Text(
                                    text = "Atau Pilih Logo Icon Preset:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BentoTextSecondary
                                )

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    presetLogos.forEach { (presetKey, label, icon) ->
                                        val isSelected = storeLogoUri.isNullOrBlank() && storeLogoPreset == presetKey
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                storeLogoPreset = presetKey
                                                storeLogoUri = null
                                                viewModel.updateStoreLogo(null, presetKey)
                                            },
                                            label = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Text(label, fontSize = 11.sp)
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = BentoPrimary,
                                                selectedLabelColor = Color.White,
                                                selectedLeadingIconColor = Color.White,
                                                containerColor = MaterialTheme.colorScheme.surface,
                                                labelColor = BentoTextPrimary
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = isSelected,
                                                borderColor = BentoCardBorderLight,
                                                selectedBorderColor = BentoPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Form Inputs
                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it },
                            label = { Text("Nama Toko / Kedai") },
                            placeholder = { Text("Misal: Kedai Mama Afnan") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_store_name"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = {
                                Icon(Icons.Default.Store, contentDescription = null, tint = BentoPrimary)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = BentoCardBorderLight
                            )
                        )

                        OutlinedTextField(
                            value = storeDescription,
                            onValueChange = { storeDescription = it },
                            label = { Text("Deskripsi / Slogan Toko") },
                            placeholder = { Text("Misal: Makanan Lezat & Sembako Murah Berkualitas") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_store_description"),
                            singleLine = false,
                            maxLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = {
                                Icon(Icons.Default.Description, contentDescription = null, tint = BentoPrimary)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = BentoCardBorderLight
                            )
                        )

                        OutlinedTextField(
                            value = storeAddress,
                            onValueChange = { storeAddress = it },
                            label = { Text("Alamat Toko") },
                            placeholder = { Text("Misal: Jl. Raya Utama No. 12") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_store_address"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BentoPrimary)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = BentoCardBorderLight
                            )
                        )

                        OutlinedTextField(
                            value = storePhone,
                            onValueChange = { storePhone = it },
                            label = { Text("Nomor Telepon / WhatsApp") },
                            placeholder = { Text("Misal: 0812-3456-7890") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_store_phone"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = BentoPrimary)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = BentoCardBorderLight
                            )
                        )

                        OutlinedTextField(
                            value = footerMessage,
                            onValueChange = { footerMessage = it },
                            label = { Text("Pesan Penutup Struk Belanja") },
                            placeholder = { Text("Misal: Terima kasih sudah belanja di Kedai Mama Afnan") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_store_footer"),
                            singleLine = false,
                            maxLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            leadingIcon = {
                                Icon(Icons.Default.Message, contentDescription = null, tint = BentoPrimary)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = BentoCardBorderLight
                            )
                        )

                        Button(
                            onClick = {
                                viewModel.updateStoreAndPrinterSettings(
                                    storeName = storeName,
                                    storeDescription = storeDescription,
                                    storeAddress = storeAddress,
                                    storePhone = storePhone,
                                    footerMessage = footerMessage,
                                    paperSize = paperSize,
                                    storeLogoUri = storeLogoUri,
                                    storeLogoPreset = storeLogoPreset
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_save_store_profile"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SIMPAN PROFIL TOKO", fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                    }
                }
            }

            // ==========================================
            // 2. SECTION: PENGATURAN BLUETOOTH THERMAL PRINTER
            // ==========================================
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_printer_bluetooth"),
                    shape = RoundedCornerShape(22.dp),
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val (icon, iconBg, iconColor, statusText) = when (printerStatus) {
                                    is PrinterStatus.Connected -> Quadruple(
                                        Icons.Default.BluetoothConnected,
                                        BentoSuccessBg,
                                        BentoSuccess,
                                        "Terhubung: ${(printerStatus as PrinterStatus.Connected).deviceName}"
                                    )
                                    is PrinterStatus.Connecting -> Quadruple(
                                        Icons.Default.BluetoothSearching,
                                        BentoSecondaryContainer,
                                        BentoSecondary,
                                        "Menghubungkan..."
                                    )
                                    is PrinterStatus.Error -> Quadruple(
                                        Icons.Default.BluetoothDisabled,
                                        BentoErrorBg,
                                        BentoError,
                                        "Koneksi Gagal"
                                    )
                                    is PrinterStatus.Disconnected -> Quadruple(
                                        Icons.Default.Bluetooth,
                                        Color(0xFFEDF2F7),
                                        BentoTextSecondary,
                                        if (printerSetting?.printerName != null) "Tersimpan: ${printerSetting?.printerName}" else "Belum Terhubung"
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(iconBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = iconColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Status Bluetooth Thermal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BentoTextSecondary
                                    )
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = iconColor
                                    )
                                }
                            }

                            if (printerStatus is PrinterStatus.Connected) {
                                TextButton(
                                    onClick = { viewModel.disconnectPrinter() },
                                    colors = ButtonDefaults.textButtonColors(contentColor = BentoError)
                                ) {
                                    Text("Putus", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Paper Size selector
                        Text("Ukuran Kertas Thermal Struk:", style = MaterialTheme.typography.bodySmall, color = BentoTextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            listOf(58 to "58mm (Standar)", 80 to "80mm (Lebar)").forEach { (size, label) ->
                                FilterChip(
                                    selected = paperSize == size,
                                    onClick = {
                                        paperSize = size
                                        viewModel.updateStoreAndPrinterSettings(
                                            storeName = storeName,
                                            storeDescription = storeDescription,
                                            storeAddress = storeAddress,
                                            storePhone = storePhone,
                                            footerMessage = footerMessage,
                                            paperSize = size,
                                            storeLogoUri = storeLogoUri,
                                            storeLogoPreset = storeLogoPreset
                                        )
                                    },
                                    label = { Text(label, fontWeight = if (paperSize == size) FontWeight.Bold else FontWeight.Medium) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BentoPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        labelColor = BentoTextPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = paperSize == size,
                                        borderColor = BentoCardBorderLight,
                                        selectedBorderColor = BentoPrimary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Test Print Button & Scan Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { checkAndStartScan() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("printer_btn_scan"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) {
                                if (isScanning) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Mencari...")
                                } else {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Scan Printer")
                                }
                            }

                            Button(
                                onClick = { viewModel.testPrint() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("printer_btn_test_print"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tes Cetak")
                            }
                        }
                    }
                }
            }

            // Discovered / Paired Printers List
            item {
                Text(
                    text = "Daftar Printer Bluetooth Ditemukan (${discoveredDevices.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoTextPrimary
                )
            }

            if (discoveredDevices.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, BentoCardBorderLight)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tekan 'Scan Printer' untuk mencari printer Bluetooth thermal kasir di sekitar.",
                                textAlign = TextAlign.Center,
                                color = BentoTextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(discoveredDevices, key = { it.address }) { dev ->
                    val isCurrent = printerSetting?.printerAddress == dev.address
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { viewModel.connectPrinter(dev) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) BentoPrimaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isCurrent) BentoPrimary else BentoCardBorderLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Print,
                                    contentDescription = null,
                                    tint = BentoPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = dev.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoTextPrimary
                                    )
                                    Text(
                                        text = dev.address + if (dev.isPaired) " (Terpasangkan)" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BentoTextSecondary
                                    )
                                }
                            }

                            Button(
                                onClick = { viewModel.connectPrinter(dev) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) {
                                Text(if (isCurrent) "Terpilih" else "Pilih", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // ==========================================
            // 3. SECTION: TEMA WARNA, WARNA FONT & UKURAN HURUF
            // ==========================================
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_theme_settings"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BentoCardBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Section Header
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BentoPrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = null,
                                    tint = BentoPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Tema Warna & Font Aplikasi",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = BentoTextPrimary
                                )
                                Text(
                                    text = "Ubah warna tema utama, penyesuaian font & ukuran teks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                            }
                        }

                        HorizontalDivider(color = BentoCardBorderLight.copy(alpha = 0.6f))

                        // SUBSECTION 1: PILIHAN WARNA TEMA UTAMA
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = null,
                                    tint = BentoPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Warna Tema Utama",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoTextPrimary
                                )
                            }
                            Text(
                                text = "Menentukan warna aksen tombol, header, navigasi & kartu:",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary
                            )

                            // 6 Color Theme Options Grid
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                maxItemsInEachRow = 2
                            ) {
                                AppThemeColor.entries.forEach { themeColor ->
                                    val isSelected = currentAppThemeColor == themeColor
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { viewModel.setAppThemeColor(themeColor) }
                                            .testTag("theme_color_option_${themeColor.key}"),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) themeColor.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) themeColor.primary else BentoCardBorderLight
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Color Swatch Circles
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = themeColor.primary,
                                                        modifier = Modifier.size(24.dp),
                                                        border = BorderStroke(1.dp, Color.White)
                                                    ) {}
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = themeColor.primaryContainer,
                                                        modifier = Modifier.size(16.dp),
                                                        border = BorderStroke(0.5.dp, themeColor.primary.copy(alpha = 0.3f))
                                                    ) {}
                                                }

                                                if (isSelected) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = themeColor.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Column {
                                                Text(
                                                    text = themeColor.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                                    color = if (isSelected) themeColor.primaryDark else BentoTextPrimary
                                                )
                                                Text(
                                                    text = themeColor.description,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = BentoTextSecondary,
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = BentoCardBorderLight.copy(alpha = 0.4f))

                        // SUBSECTION 2: PENYESUAIAN WARNA FONT
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FormatColorText,
                                    contentDescription = null,
                                    tint = BentoPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Penyesuaian Warna Font",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoTextPrimary
                                )
                            }
                            Text(
                                text = "Warna tulisan menyesuaikan selaras dengan tema atau kontras tinggi:",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary
                            )

                            // 3 Font Color Adaptation Options
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppFontColorTheme.entries.forEach { fontColorTheme ->
                                    val isSelected = currentAppFontColorTheme == fontColorTheme
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { viewModel.setAppFontColorTheme(fontColorTheme) }
                                            .testTag("font_color_option_${fontColorTheme.key}"),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) BentoPrimaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) BentoPrimary else BentoCardBorderLight
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isSelected) BentoPrimary else BentoCardBorderLight,
                                                    modifier = Modifier.size(20.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(10.dp))

                                                Column {
                                                    Text(
                                                        text = fontColorTheme.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                                        color = if (isSelected) BentoPrimaryDark else BentoTextPrimary
                                                    )
                                                    Text(
                                                        text = fontColorTheme.description,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = BentoTextSecondary
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = { viewModel.setAppFontColorTheme(fontColorTheme) },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isSelected) BentoPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                                    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            ) {
                                                Text(
                                                    text = if (isSelected) "Aktif" else "Pilih",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = BentoCardBorderLight.copy(alpha = 0.4f))

                        // SUBSECTION 3: UKURAN HURUF TEKS
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FormatSize,
                                    contentDescription = null,
                                    tint = BentoPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ukuran Font Teks",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoTextPrimary
                                )
                            }
                            Text(
                                text = "Skala font proporsional pada seluruh menu & struk:",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary
                            )

                            // 3 Font Size Options Cards (Kecil, Sedang, Besar)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                com.example.ui.viewmodel.FontSizeTheme.entries.forEach { fontTheme ->
                                    val isSelected = currentFontSizeTheme == fontTheme
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { viewModel.setFontSizeTheme(fontTheme) }
                                            .testTag("font_size_option_${fontTheme.key}"),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) BentoPrimaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) BentoPrimary else BentoCardBorderLight
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (isSelected) BentoPrimary else BentoCardBorderLight,
                                                    modifier = Modifier.size(22.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Column {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = fontTheme.title,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                                            color = if (isSelected) BentoPrimaryDark else BentoTextPrimary
                                                        )
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = if (isSelected) BentoPrimary else BentoPrimaryContainer
                                                        ) {
                                                            Text(
                                                                text = "${(fontTheme.scaleFactor * 100).toInt()}%",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = if (isSelected) Color.White else BentoPrimaryDark,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = fontTheme.subtitle,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = BentoTextSecondary
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = { viewModel.setFontSizeTheme(fontTheme) },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isSelected) BentoPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                                    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            ) {
                                                Text(
                                                    text = if (isSelected) "Aktif" else "Pilih",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // SUBSECTION 4: PRATINJAU TAMPILAN LENGKAP (LIVE PREVIEW)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, BentoCardBorderLight)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Pratinjau Tampilan Langsung:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BentoTextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = BentoPrimaryContainer
                                    ) {
                                        Text(
                                            text = "${currentAppThemeColor.title} • ${currentAppFontColorTheme.title}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BentoPrimaryDark,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Kedai Mama Afnan",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = BentoPrimary
                                        )
                                        Text(
                                            text = "Warna font menyesuaikan dengan nyaman & tajam",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BentoTextSecondary
                                        )
                                    }
                                    Text(
                                        text = "Rp 45.000",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = BentoPrimaryDark
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = {},
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                                    ) {
                                        Text("Tombol Utama", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = BentoSecondaryContainer
                                    ) {
                                        Text(
                                            text = "Aksen Kasir",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BentoSecondaryDark,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==========================================
            // 4. SECTION: BACKUP & RESTORE DATA OFFLINE
            // ==========================================

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, BentoCardBorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BentoSecondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = BentoSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Backup & Pemulihan Data",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = BentoTextPrimary
                                )
                                Text(
                                    text = "Simpan cadangan data toko ke file JSON",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = BentoPrimaryContainer.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BentoCardBorderLight)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Isi Cadangan Data Lengkap:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoPrimaryDark
                                )
                                Text(
                                    text = "• Seluruh daftar barang, harga modal & jual, stok, dan kategorinya",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                                Text(
                                    text = "• Seluruh riwayat transaksi kasir untuk laporan pendapatan Harian, Mingguan, dan Bulanan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                                Text(
                                    text = "• Profil & pengaturan toko (nama, alamat, telepon, dan footer struk)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BentoTextSecondary
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.shareBackup(context) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("backup_btn_export"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Bagikan Backup", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale("id", "ID")).format(Date())
                                        saveBackupLauncher.launch("Backup_Kedai_Mama_Afnan_$dateStr.json")
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("backup_btn_save_file"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Simpan ke HP", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { showRestoreDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("restore_btn_import"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimaryDark)
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore / Pulihkan Data", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // ==========================================
            // 4. SECTION: INFO APLIKASI
            // ==========================================
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoTertiaryContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, BentoCardBorderLight)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = BentoTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Kedai Mama Afnan POS v1.0",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                            Text(
                                text = "Mode Offline POS 100% dengan Room SQLite DB lokal",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary
                            )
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

    // RESTORE DIALOG
    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = {
                Text("Restore / Pulihkan Data", fontWeight = FontWeight.Bold, color = BentoTextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        "Pulihkan seluruh data barang, kategori, riwayat transaksi, dan laporan pendapatan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = BentoTextSecondary
                    )

                    // PILIHAN 1: Pilih File langsung dari HP (Rekomendasi Utama)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = BentoPrimaryContainer.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BentoCardBorderLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Cara Paling Mudah:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimaryDark
                            )
                            Button(
                                onClick = {
                                    restoreFilePickerLauncher.launch("*/*")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("restore_btn_pick_file"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pilih File Backup (.json) dari HP", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Buka file cadangan dari WhatsApp Documents, folder Downloads, atau Google Drive.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    HorizontalDivider(color = BentoCardBorderLight)

                    // PILIHAN 2: Tempel teks JSON manual
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Atau Tempel Teks JSON:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                            TextButton(
                                onClick = {
                                    val clipText = clipboardManager.getText()?.text
                                    if (!clipText.isNullOrBlank()) {
                                        restoreJsonInput = clipText
                                    }
                                }
                            ) {
                                Text("Tempel dari Clipboard", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedTextField(
                            value = restoreJsonInput,
                            onValueChange = { restoreJsonInput = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            placeholder = { Text("{\"app\":\"Kedai Mama Afnan POS\"...}", fontSize = 12.sp) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = BentoCardBorderLight
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (restoreJsonInput.isNotBlank()) {
                            viewModel.restoreBackupFromJson(restoreJsonInput)
                            showRestoreDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoSecondary),
                    shape = RoundedCornerShape(12.dp),
                    enabled = restoreJsonInput.isNotBlank()
                ) {
                    Text("Pulihkan dari Teks", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRestoreDialog = false }, shape = RoundedCornerShape(12.dp)) {
                    Text("Tutup")
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
