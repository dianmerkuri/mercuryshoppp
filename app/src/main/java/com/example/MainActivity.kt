package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// Screen Navigation Enum
enum class AppScreen {
    Beranda,
    Produk,
    Pesanan,
    Akun,
    LoginRegister,
    AdminPanel
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request notification permission for Android 13+ (Post-Notifications)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val requestPermissionLauncher = registerForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                android.util.Log.d("MainActivity", "Notification permission isGranted: $isGranted")
            }
            requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(dynamicColor = false) {
                val viewModel: MainViewModel = viewModel()
                
                // Navigation / Screen routing State
                var currentScreen by remember { mutableStateOf(AppScreen.Beranda) }
                // Prev screen memory for redirection
                var previousScreenBeforeLogin by remember { mutableStateOf(AppScreen.Beranda) }

                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()
                val uiMessage by viewModel.uiMessage.collectAsState()

                // Read cart state for top-bar real-time badge
                val cartItems by viewModel.cart.collectAsState()
                val totalCartCount = cartItems.values.sum()

                // Listens for ViewModel toast alerts and dispatches Snackbar triggers
                LaunchedEffect(uiMessage) {
                    uiMessage?.let { m ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(m)
                            viewModel.uiMessage.value = null // reset after showing
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        // Display beautiful Bold Typography Header only for customer primary views
                        if (currentScreen in listOf(AppScreen.Beranda, AppScreen.Produk, AppScreen.Pesanan, AppScreen.Akun)) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFF1F5F9)) // fine bottom line border matching border-slate-100
                            ) {
                                Row(
                                    modifier = Modifier
                                        .statusBarsPadding()
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Brand Logo and Title
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = R.drawable.mercury_logo_image,
                                            contentDescription = "Logo",
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "MERCURY",
                                                color = Color(0xFF0F172A), // Slate-900 high contrast dark
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                letterSpacing = (-0.7).sp
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "SHOP",
                                                color = MercuryRed,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                letterSpacing = (-0.7).sp
                                            )
                                        }
                                    }

                                    // Right Action Icons
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconButton(
                                            onClick = { currentScreen = AppScreen.Produk }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "Cari Produk",
                                                tint = Color(0xFF334155) // Slate-700
                                            )
                                        }

                                        IconButton(
                                            onClick = { currentScreen = AppScreen.Pesanan },
                                            modifier = Modifier.testTag("header_cart_button")
                                        ) {
                                            Box {
                                                Icon(
                                                    imageVector = Icons.Outlined.ShoppingCart,
                                                    contentDescription = "Keranjang Belanja",
                                                    tint = Color(0xFF334155) // Slate-700
                                                )
                                                if (totalCartCount > 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .offset(x = 6.dp, y = (-6).dp)
                                                            .size(16.dp)
                                                            .background(MercuryRed, CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = totalCartCount.toString(),
                                                            color = Color.White,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Black
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    bottomBar = {
                        // Display bottom nav only for customer primary views
                        if (currentScreen in listOf(AppScreen.Beranda, AppScreen.Produk, AppScreen.Pesanan, AppScreen.Akun)) {
                            NavigationBar(
                                containerColor = Color.White,
                                contentColor = MercuryRed,
                                tonalElevation = 8.dp
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Beranda,
                                    onClick = { currentScreen = AppScreen.Beranda },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == AppScreen.Beranda) Icons.Default.Home else Icons.Outlined.Home,
                                            contentDescription = "Beranda"
                                        )
                                    },
                                    label = { Text("Beranda") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MercuryRed,
                                        selectedTextColor = MercuryRed,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = LightGrey
                                    ),
                                    modifier = Modifier.testTag("nav_beranda")
                                )

                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Produk,
                                    onClick = { currentScreen = AppScreen.Produk },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == AppScreen.Produk) Icons.Default.Category else Icons.Outlined.Category,
                                            contentDescription = "Produk"
                                        )
                                    },
                                    label = { Text("Produk") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MercuryRed,
                                        selectedTextColor = MercuryRed,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = LightGrey
                                    ),
                                    modifier = Modifier.testTag("nav_produk")
                                )

                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Pesanan,
                                    onClick = { currentScreen = AppScreen.Pesanan },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == AppScreen.Pesanan) Icons.Default.ShoppingCart else Icons.Outlined.ShoppingCart,
                                            contentDescription = "Pesanan"
                                        )
                                    },
                                    label = { Text("Pesanan") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MercuryRed,
                                        selectedTextColor = MercuryRed,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = LightGrey
                                    ),
                                    modifier = Modifier.testTag("nav_pesanan")
                                )

                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Akun,
                                    onClick = { currentScreen = AppScreen.Akun },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == AppScreen.Akun) Icons.Default.AccountCircle else Icons.Outlined.AccountCircle,
                                            contentDescription = "Akun"
                                        )
                                    },
                                    label = { Text("Akun") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MercuryRed,
                                        selectedTextColor = MercuryRed,
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray,
                                        indicatorColor = LightGrey
                                    ),
                                    modifier = Modifier.testTag("nav_akun")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            AppScreen.Beranda -> {
                                BerandaScreen(
                                    viewModel = viewModel,
                                    onNavigateToProducts = { currentScreen = AppScreen.Produk }
                                )
                            }
                            AppScreen.Produk -> {
                                ProductsCatalogScreen(
                                    viewModel = viewModel,
                                    onBuyNow = { currentScreen = AppScreen.Pesanan }
                                )
                            }
                            AppScreen.Pesanan -> {
                                PesananAndCartScreen(
                                    viewModel = viewModel,
                                    onNavigateToLogin = {
                                        previousScreenBeforeLogin = AppScreen.Pesanan
                                        currentScreen = AppScreen.LoginRegister
                                    }
                                )
                            }
                            AppScreen.Akun -> {
                                AkunProfileScreen(
                                    viewModel = viewModel,
                                    onNavigateToLogin = {
                                        previousScreenBeforeLogin = AppScreen.Akun
                                        currentScreen = AppScreen.LoginRegister
                                    },
                                    onOpenAdminPanel = { currentScreen = AppScreen.AdminPanel }
                                )
                            }
                            AppScreen.LoginRegister -> {
                                LoginRegisterScreen(
                                    viewModel = viewModel,
                                    onAuthSuccess = {
                                        // Returns to prior action screen state
                                        currentScreen = previousScreenBeforeLogin
                                        viewModel.uiMessage.value = "Login Berhasil!"
                                    }
                                )
                            }
                            AppScreen.AdminPanel -> {
                                AdminPanelScreen(
                                    viewModel = viewModel,
                                    onBackToStore = { currentScreen = AppScreen.Akun }
                                )
                            }
                        }

                        // IN-APP UPDATE MODAL DIALOG
                        val appContent by viewModel.appContent.collectAsState(initial = null)
                        val isUpdateDismissed = viewModel.updateDismissedForSession.value
                        val isDownloadingUpdate = viewModel.isDownloadingUpdate.value

                        appContent?.let { content ->
                            val hasNewVersion = content.latestVersionCode > BuildConfig.VERSION_CODE
                            if (hasNewVersion && (!isUpdateDismissed || content.isForceUpdate || isDownloadingUpdate)) {
                                AppUpdateDialog(
                                    viewModel = viewModel,
                                    appContent = content,
                                    onDismiss = {
                                        viewModel.updateDismissedForSession.value = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
