package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Product
import com.example.ui.components.CartItemRow
import com.example.ui.components.ProductGridCard
import com.example.ui.components.QuickCashChips
import com.example.ui.components.TopBrandHeader
import com.example.ui.theme.BentoCardBorderLight
import com.example.ui.theme.BentoError
import com.example.ui.theme.BentoErrorBg
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryContainer
import com.example.ui.theme.BentoSecondary
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoSuccess
import com.example.ui.theme.BentoSuccessBg
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.viewmodel.PosViewModel
import com.example.util.toRupiah
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierScreen(
    viewModel: PosViewModel,
    onOpenPrinterSettings: () -> Unit
) {
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val printerSetting by viewModel.printerSetting.collectAsStateWithLifecycle()
    val productSalesMap by viewModel.productSalesMap.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showCheckoutSheet by remember { mutableStateOf(false) }

    LaunchedEffect(categories) {
        if (selectedCategory != null && !categories.contains(selectedCategory)) {
            selectedCategory = null
        }
    }

    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    val filteredProducts = remember(allProducts, searchQuery, selectedCategory, productSalesMap) {
        allProducts.filter { product ->
            val matchesQuery = searchQuery.isBlank() ||
                    product.name.contains(searchQuery, ignoreCase = true) ||
                    product.category.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == null || product.category.equals(selectedCategory, ignoreCase = true)
            matchesQuery && matchesCategory
        }.sortedWith(
            compareByDescending<Product> { productSalesMap[it.id] ?: 0 }
                .thenByDescending { it.stock > 0 }
                .thenBy { it.name.lowercase() }
        )
    }


    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideScreen = maxWidth >= 720.dp

        Column(modifier = Modifier.fillMaxSize()) {
            TopBrandHeader(
                title = printerSetting?.storeName ?: "Kedai Mama Afnan",
                subtitle = printerSetting?.storeDescription ?: "POS Kasir & Toko Sembako",
                logoUri = printerSetting?.storeLogoUri,
                logoPreset = printerSetting?.storeLogoPreset ?: "storefront",
                onPrinterClick = onOpenPrinterSettings
            )

            if (isWideScreen) {
                // Dual-Pane Layout for Tablet / Wide Screens
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Pane: Customer, Search, Categories, and Products Grid
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxSize()
                    ) {
                        // Customer & Search in a single horizontal row on wide screens
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = cartState.customerName,
                                onValueChange = { viewModel.setCustomerName(it) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cashier_customer_name_input"),
                                placeholder = { Text("Nama Pelanggan (opsional)", color = BentoTextMuted) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = BentoPrimary
                                    )
                                },
                                trailingIcon = {
                                    if (cartState.customerName.isNotBlank()) {
                                        IconButton(onClick = { viewModel.setCustomerName("") }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = BentoTextSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BentoPrimary,
                                    unfocusedBorderColor = BentoCardBorderLight,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                            )

                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("cashier_search_input"),
                                placeholder = { Text("Cari barang...", color = BentoTextMuted) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = BentoTextSecondary
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotBlank()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = BentoTextSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BentoPrimary,
                                    unfocusedBorderColor = BentoCardBorderLight,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Category Filter Chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            item {
                                val isAllSelected = selectedCategory == null
                                FilterChip(
                                    selected = isAllSelected,
                                    onClick = { selectedCategory = null },
                                    label = {
                                        Text(
                                            "Semua (${allProducts.size})",
                                            fontWeight = if (isAllSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                            color = if (isAllSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BentoPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isAllSelected,
                                        borderColor = BentoCardBorderLight,
                                        selectedBorderColor = BentoPrimary,
                                        borderWidth = 1.dp,
                                        selectedBorderWidth = 1.5.dp
                                    )
                                )
                            }
                            items(categories) { cat ->
                                val isSelected = selectedCategory == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == cat) null else cat
                                    },
                                    label = {
                                        Text(
                                            cat,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BentoPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        labelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = BentoCardBorderLight,
                                        selectedBorderColor = BentoPrimary,
                                        borderWidth = 1.dp,
                                        selectedBorderWidth = 1.5.dp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Product Grid (Adaptive columns)
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            if (filteredProducts.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingBag,
                                            contentDescription = null,
                                            tint = BentoTextMuted,
                                            modifier = Modifier.size(56.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Barang tidak ditemukan",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = BentoTextSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 135.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(top = 2.dp, bottom = 16.dp)
                                ) {
                                    items(filteredProducts, key = { it.id }) { product ->
                                        ProductGridCard(
                                            product = product,
                                            soldCount = productSalesMap[product.id] ?: 0,
                                            onAddToCart = {
                                                viewModel.addToCart(product)
                                            }
                                        )
                                    }
                                }

                            }
                        }
                    }

                    // Right Pane: Sticky Order & Checkout Sidebar Card
                    Card(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxSize(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, BentoCardBorderLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        CheckoutCartSheetContent(
                            viewModel = viewModel,
                            onClose = {},
                            onPaymentComplete = {},
                            showCloseButton = false
                        )
                    }
                }
            } else {
                // Single Column Layout for Compact Screens (Phones)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Customer Name Field
                    OutlinedTextField(
                        value = cartState.customerName,
                        onValueChange = { viewModel.setCustomerName(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cashier_customer_name_input"),
                        placeholder = { Text("Nama Pelanggan (opsional)", color = BentoTextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = BentoPrimary
                            )
                        },
                        trailingIcon = {
                            if (cartState.customerName.isNotBlank()) {
                                IconButton(onClick = { viewModel.setCustomerName("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = BentoTextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoPrimary,
                            unfocusedBorderColor = BentoCardBorderLight,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cashier_search_input"),
                        placeholder = { Text("Cari barang (nama / kategori)...", color = BentoTextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = BentoTextSecondary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = BentoTextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BentoPrimary,
                            unfocusedBorderColor = BentoCardBorderLight,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )

                    // Category Bento Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item {
                            val isAllSelected = selectedCategory == null
                            FilterChip(
                                selected = isAllSelected,
                                onClick = { selectedCategory = null },
                                label = {
                                    Text(
                                        "Semua (${allProducts.size})",
                                        fontWeight = if (isAllSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = if (isAllSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BentoPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isAllSelected,
                                    borderColor = BentoCardBorderLight,
                                    selectedBorderColor = BentoPrimary,
                                    borderWidth = 1.dp,
                                    selectedBorderWidth = 1.5.dp
                                )
                            )
                        }
                        items(categories) { cat ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCategory = if (selectedCategory == cat) null else cat
                                },
                                label = {
                                    Text(
                                        cat,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BentoPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = BentoCardBorderLight,
                                    selectedBorderColor = BentoPrimary,
                                    borderWidth = 1.dp,
                                    selectedBorderWidth = 1.5.dp
                                )
                            )
                        }
                    }
                }

                // Product Catalog Grid for Compact
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    if (filteredProducts.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = BentoTextMuted,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Barang tidak ditemukan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BentoTextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)
                        ) {
                            items(filteredProducts, key = { it.id }) { product ->
                                ProductGridCard(
                                    product = product,
                                    soldCount = productSalesMap[product.id] ?: 0,
                                    onAddToCart = {
                                        viewModel.addToCart(product)
                                    }
                                )
                            }
                        }

                    }
                }

                // Floating Bento Checkout Bottom Bar
                AnimatedVisibility(
                    visible = cartState.items.isNotEmpty(),
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it })
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 16.dp,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        border = BorderStroke(1.dp, BentoCardBorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { showCheckoutSheet = true }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(BentoPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "Keranjang",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Surface(
                                        color = BentoPrimaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "${cartState.totalItemsCount} Barang",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BentoPrimary,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = cartState.total.toRupiah(),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        color = BentoPrimary
                                    )
                                }
                            }

                            Button(
                                onClick = { showCheckoutSheet = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                                modifier = Modifier.testTag("cashier_btn_view_cart").height(46.dp)
                            ) {
                                Text(
                                    text = "Bayar Sekarang",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // CHECKOUT / CART BOTTOM SHEET MODAL (FOR COMPACT MODE)
        if (!isWideScreen && showCheckoutSheet) {
            ModalBottomSheet(
                onDismissRequest = { showCheckoutSheet = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            ) {
                CheckoutCartSheetContent(
                    viewModel = viewModel,
                    onClose = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showCheckoutSheet = false
                        }
                    },
                    onPaymentComplete = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showCheckoutSheet = false
                        }
                    },
                    showCloseButton = true
                )
            }
        }
    }
}

@Composable
fun CheckoutCartSheetContent(
    viewModel: PosViewModel,
    onClose: () -> Unit,
    onPaymentComplete: () -> Unit,
    showCloseButton: Boolean = true
) {
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()

    var discountInput by remember { mutableStateOf(if (cartState.discount > 0) cartState.discount.toString() else "") }
    var shippingInput by remember { mutableStateOf(if (cartState.shippingFee > 0) cartState.shippingFee.toString() else "") }
    var cashPaidInput by remember { mutableStateOf(if (cartState.paymentAmount > 0) cartState.paymentAmount.toString() else "") }

    val paymentMethods = listOf("Tunai", "QRIS", "Transfer")

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Keranjang & Pembayaran",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (cartState.customerName.isNotBlank()) {
                        Text(
                            text = "Pelanggan: ${cartState.customerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = BentoPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (showCloseButton) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }
            }
            HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = BentoCardBorderLight)
        }

        // Cart Items Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Barang (${cartState.items.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = { viewModel.clearCart() }) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = BentoError,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kosongkan", color = BentoError, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(cartState.items, key = { it.product.id }) { item ->
            CartItemRow(
                cartItem = item,
                onIncrease = { viewModel.updateCartItemQuantity(item.product.id, 1) },
                onDecrease = { viewModel.updateCartItemQuantity(item.product.id, -1) },
                onDelete = { viewModel.removeFromCart(item.product.id) }
            )
        }

        // Bento Cost Adjustments: Diskon & Ongkir
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BentoCardBorderLight)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Penyesuaian Biaya (Opsional)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = discountInput,
                            onValueChange = {
                                discountInput = it
                                val amount = it.toLongOrNull() ?: 0L
                                viewModel.setDiscount(amount)
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Diskon (Rp)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = BentoCardBorderLight
                            )
                        )

                        OutlinedTextField(
                            value = shippingInput,
                            onValueChange = {
                                shippingInput = it
                                val amount = it.toLongOrNull() ?: 0L
                                viewModel.setShippingFee(amount)
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Ongkir (Rp)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BentoPrimary,
                                unfocusedBorderColor = BentoCardBorderLight
                            )
                        )
                    }
                }
            }
        }

        // Calculation Breakdown Bento Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BentoPrimaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BentoPrimary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalculationRow("Subtotal", cartState.subtotal.toRupiah())
                    if (cartState.discount > 0) {
                        CalculationRow("Diskon", "-${cartState.discount.toRupiah()}", isNegative = true)
                    }
                    if (cartState.shippingFee > 0) {
                        CalculationRow("Ongkos Kirim", cartState.shippingFee.toRupiah())
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = BentoPrimary.copy(alpha = 0.2f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL BELANJA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = cartState.total.toRupiah(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoPrimary
                        )
                    }
                }
            }
        }

        // Payment Method Selection Bento Pills
        item {
            Text(
                text = "Metode Pembayaran",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                paymentMethods.forEach { method ->
                    val isSelected = cartState.paymentMethod == method
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) BentoPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isSelected) null else BorderStroke(1.dp, BentoCardBorderLight),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.setPaymentMethod(method)
                                if (method != "Tunai") {
                                    viewModel.setExactPayment()
                                    cashPaidInput = cartState.total.toString()
                                }
                            }
                    ) {
                        Text(
                            text = method,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // Cash Paid Input & Quick Nominal Chips
        item {
            Text(
                text = "Uang Dibayar (Nominal Tunai)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = cashPaidInput,
                onValueChange = {
                    cashPaidInput = it
                    val amount = it.toLongOrNull() ?: 0L
                    viewModel.setPaymentAmount(amount)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cashier_cash_paid_input"),
                placeholder = { Text("Masukkan nominal uang dibayar", color = BentoTextMuted) },
                prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = BentoPrimary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BentoPrimary,
                    unfocusedBorderColor = BentoCardBorderLight,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(8.dp))
            QuickCashChips(
                total = cartState.total,
                onNominalSelected = { nominal ->
                    cashPaidInput = nominal.toString()
                    viewModel.setPaymentAmount(nominal)
                }
            )
        }

        // Kembalian Bento Indicator Card
        item {
            val change = cartState.change
            val isSufficient = cartState.isPaymentSufficient

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSufficient) BentoSuccessBg else BentoErrorBg
                ),
                border = BorderStroke(1.dp, if (isSufficient) BentoSuccess.copy(alpha = 0.3f) else BentoError.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isSufficient) "KEMBALIAN" else "UANG KURANG",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = if (isSufficient) BentoSuccess else BentoError
                        )
                        Text(
                            text = if (isSufficient) change.toRupiah() else (cartState.total - cartState.paymentAmount).toRupiah(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = if (isSufficient) BentoSuccess else BentoError
                        )
                    }

                    if (isSufficient && cartState.paymentAmount == cartState.total) {
                        Surface(
                            color = BentoSuccess,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "UANG PAS",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Big "PROSES PEMBAYARAN" Button
        item {
            Button(
                onClick = {
                    viewModel.processPayment()
                    onPaymentComplete()
                },
                enabled = cartState.isPaymentSufficient && cartState.items.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("cashier_btn_process_payment"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BentoPrimary,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PointOfSale,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PROSES PEMBAYARAN",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CalculationRow(label: String, value: String, isNegative: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = BentoTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isNegative) BentoError else BentoTextPrimary
        )
    }
}
