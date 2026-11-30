package com.example

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.StoreLogoDisplay
import com.example.ui.screens.CashierScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.IncomeReportScreen
import com.example.ui.screens.PrinterSettingsScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.screens.ReceiptScreen
import com.example.ui.theme.BentoCardBorderLight
import com.example.ui.theme.BentoPrimary
import com.example.ui.theme.BentoPrimaryContainer
import com.example.ui.theme.BentoSecondaryContainer
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.KedaiMamaAfnanTheme
import com.example.ui.viewmodel.PosViewModel
import com.example.ui.viewmodel.ScreenTab
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    private val viewModel: PosViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val fontSizeTheme by viewModel.fontSizeTheme.collectAsStateWithLifecycle()
            val appThemeColor by viewModel.appThemeColor.collectAsStateWithLifecycle()
            val appFontColorTheme by viewModel.appFontColorTheme.collectAsStateWithLifecycle()
            KedaiMamaAfnanTheme(
                fontSizeScale = fontSizeTheme.scaleFactor,
                appThemeColor = appThemeColor,
                appFontColorTheme = appFontColorTheme
            ) {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}


data class NavItem(
    val tab: ScreenTab,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun MainAppScreen(viewModel: PosViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val printerSetting by viewModel.printerSetting.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Listen to UI notifications/snackbars
    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val context = LocalContext.current
    var lastBackPressedTime by remember { mutableLongStateOf(0L) }

    // Intercept system back button: switch to Dashboard if on another screen, or double click to exit if on Dashboard
    BackHandler {
        if (currentScreen != ScreenTab.DASHBOARD) {
            viewModel.navigateTo(ScreenTab.DASHBOARD)
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastBackPressedTime < 2000L) {
                (context as? Activity)?.finish()
            } else {
                lastBackPressedTime = currentTime
                Toast.makeText(context, "Tekan sekali lagi untuk keluar aplikasi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val navItems = listOf(
        NavItem(
            tab = ScreenTab.DASHBOARD,
            title = "Dashboard",
            selectedIcon = Icons.Filled.Dashboard,
            unselectedIcon = Icons.Outlined.Dashboard,
            testTag = "nav_dashboard"
        ),
        NavItem(
            tab = ScreenTab.CASHIER,
            title = "Kasir",
            selectedIcon = Icons.Filled.PointOfSale,
            unselectedIcon = Icons.Outlined.PointOfSale,
            testTag = "nav_cashier"
        ),
        NavItem(
            tab = ScreenTab.PRODUCTS,
            title = "Barang",
            selectedIcon = Icons.Filled.Inventory,
            unselectedIcon = Icons.Outlined.Inventory,
            testTag = "nav_products"
        ),
        NavItem(
            tab = ScreenTab.REPORT,
            title = "Laporan",
            selectedIcon = Icons.Filled.ReceiptLong,
            unselectedIcon = Icons.Outlined.ReceiptLong,
            testTag = "nav_report"
        ),
        NavItem(
            tab = ScreenTab.SETTINGS,
            title = "Seting",
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            testTag = "nav_settings"
        )
    )

    val showNav = currentScreen in listOf(
        ScreenTab.DASHBOARD,
        ScreenTab.CASHIER,
        ScreenTab.PRODUCTS,
        ScreenTab.REPORT,
        ScreenTab.SETTINGS
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showNav && !isWideScreen) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                        border = BorderStroke(1.dp, BentoCardBorderLight),
                        shadowElevation = 8.dp
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { item ->
                                val isSelected = currentScreen == item.tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateTo(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.title,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 11.sp
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BentoPrimary,
                                        selectedTextColor = BentoPrimary,
                                        indicatorColor = BentoPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Adaptive Navigation Rail for Wide / Tablet Screens
                if (showNav && isWideScreen) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, BentoCardBorderLight),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavigationRail(
                            containerColor = Color.Transparent,
                            header = {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
                                ) {
                                    StoreLogoDisplay(
                                        logoUri = printerSetting?.storeLogoUri,
                                        logoPreset = printerSetting?.storeLogoPreset ?: "storefront",
                                        size = 46.dp,
                                        containerColor = BentoPrimaryContainer,
                                        iconTint = BentoPrimary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = printerSetting?.storeName ?: "Mama Afnan",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoTextPrimary,
                                        maxLines = 1
                                    )
                                }
                            },
                            modifier = Modifier.width(88.dp)
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            navItems.forEach { item ->
                                val isSelected = currentScreen == item.tab
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { viewModel.navigateTo(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.title
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.title,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = BentoPrimary,
                                        selectedTextColor = BentoPrimary,
                                        indicatorColor = BentoPrimaryContainer
                                    ),
                                    modifier = Modifier
                                        .padding(vertical = 4.dp)
                                        .testTag(item.testTag)
                                )
                            }
                        }
                    }
                }

                // Main Content Screen Area
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    when (currentScreen) {
                        ScreenTab.DASHBOARD -> DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToCashier = { viewModel.navigateTo(ScreenTab.CASHIER) },
                            onNavigateToAddProduct = { viewModel.navigateTo(ScreenTab.PRODUCTS) },
                            onNavigateToPrinterSettings = { viewModel.navigateTo(ScreenTab.SETTINGS) }
                        )
                        ScreenTab.CASHIER -> CashierScreen(
                            viewModel = viewModel,
                            onOpenPrinterSettings = { viewModel.navigateTo(ScreenTab.SETTINGS) }
                        )
                        ScreenTab.PRODUCTS -> ProductsScreen(
                            viewModel = viewModel,
                            onOpenPrinterSettings = { viewModel.navigateTo(ScreenTab.SETTINGS) }
                        )
                        ScreenTab.REPORT -> IncomeReportScreen(
                            viewModel = viewModel,
                            onOpenReceipt = { trx -> viewModel.openReceiptForTransaction(trx) },
                            onOpenPrinterSettings = { viewModel.navigateTo(ScreenTab.SETTINGS) }
                        )
                        ScreenTab.SETTINGS, ScreenTab.PRINTER_SETTINGS -> PrinterSettingsScreen(
                            viewModel = viewModel,
                            onBack = { viewModel.navigateTo(ScreenTab.DASHBOARD) }
                        )
                        ScreenTab.RECEIPT_PREVIEW -> ReceiptScreen(
                            viewModel = viewModel,
                            onBackToCashier = { viewModel.navigateTo(ScreenTab.CASHIER) },
                            onBackToDashboard = { viewModel.navigateTo(ScreenTab.DASHBOARD) }
                        )
                    }
                }
            }
        }
    }
}
