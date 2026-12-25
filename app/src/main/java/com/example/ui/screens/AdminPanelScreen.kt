package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.MainViewModel
import com.example.BuildConfig
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TextDark = Color(0xFF0F172A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: MainViewModel,
    onBackToStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTabIdx = remember { mutableStateOf(0) }
    val tabs = listOf("Ringkasan", "Update App", "Telegram", "Produk", "Pesanan", "Komentar", "Member", "Konten", "Pembayaran", "Diagnostik")
    val orders by viewModel.allOrders.collectAsState()
    val members by viewModel.allMembers.collectAsState()
    val pendingQrisCount = orders.count { it.qrisRequested && it.qrisImageUrl.isNullOrEmpty() }
    val pendingOrdersCount = orders.count { it.status == "Menunggu Pembayaran" || it.status == "Dibayar" }
    val memberCount = members.count { !it.isAdmin }
    val latestAlert by viewModel.latestLiveAlert.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val uiMessage by viewModel.uiMessage.collectAsState()

    // Real-time active auto-sync while Admin Panel is open (every 3 seconds)
    LaunchedEffect(Unit) {
        viewModel.syncOrders()
        while (true) {
            kotlinx.coroutines.delay(3000)
            viewModel.syncOrders()
        }
    }

    LaunchedEffect(uiMessage) {
        uiMessage?.let { m ->
            coroutineScope.launch {
                snackbarHostState.showSnackbar(m)
                viewModel.uiMessage.value = null
            }
        }
    }
 
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Admin Panel", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackToStore, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali ke Toko", tint = Color.White)
                    }
                },
                actions = {
                    var isSyncing by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = {
                            isSyncing = true
                            viewModel.syncOrders {
                                isSyncing = false
                                viewModel.uiMessage.value = "Data berhasil disinkronkan!"
                            }
                        },
                        modifier = Modifier.testTag("admin_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat Ulang Data",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MercuryRed)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
                .imePadding()
        ) {
            // Live Real-Time Floating Alert Banner
            latestAlert?.let { alertText ->
                Surface(
                    color = Color(0xFF1E293B),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Notifikasi Realtime",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = alertText,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Direct Jump Action button
                        val isMemberAlert = alertText.contains("Member", ignoreCase = true)
                        val isOrderAlert = alertText.contains("Pesanan", ignoreCase = true) || alertText.contains("QRIS", ignoreCase = true)
                        if (isMemberAlert || isOrderAlert) {
                            TextButton(
                                onClick = {
                                    if (isMemberAlert) currentTabIdx.value = 6 // Tab Member
                                    else if (isOrderAlert) currentTabIdx.value = 4 // Tab Pesanan
                                    viewModel.latestLiveAlert.value = null
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF64B5F6)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("LIHAT", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                        IconButton(
                            onClick = { viewModel.latestLiveAlert.value = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Scrollable Tab navigation
            ScrollableTabRow(
                selectedTabIndex = currentTabIdx.value,
                containerColor = LightGrey,
                contentColor = MercuryRed,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { idx, title ->
                    val badgeText = when (title) {
                        "Pesanan" -> {
                            if (pendingQrisCount > 0) " ($pendingQrisCount ⏰ QRIS)"
                            else if (pendingOrdersCount > 0) " ($pendingOrdersCount 🛍️)"
                            else ""
                        }
                        "Member" -> if (memberCount > 0) " ($memberCount 👤)" else ""
                        else -> ""
                    }
                    Tab(
                        selected = currentTabIdx.value == idx,
                        onClick = { currentTabIdx.value = idx },
                        text = { Text(title + badgeText, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        selectedContentColor = MercuryRed,
                        unselectedContentColor = Color.Gray,
                        modifier = Modifier.testTag("admin_tab_$title")
                    )
                }
            }

            // Tab Content Router
            Box(modifier = Modifier.weight(1f)) {
                when (currentTabIdx.value) {
                    0 -> AdminRingkasanTab(viewModel)
                    1 -> AdminUpdateAppTab(viewModel)
                    2 -> AdminTelegramTab(viewModel)
                    3 -> AdminProdukTab(viewModel)
                    4 -> AdminPesananTab(viewModel)
                    5 -> AdminKomentarTab(viewModel)
                    6 -> AdminMemberTab(viewModel)
                    7 -> AdminKontenTab(viewModel)
                    8 -> AdminPembayaranTab(viewModel)
                    9 -> AdminDiagnosticsTab(viewModel)
                }
            }
        }
    }
}

// 1. RINGKASAN TAB (Metrics summary & Sent Email dashboard log)
@Composable
fun AdminRingkasanTab(viewModel: MainViewModel) {
    val products by viewModel.allProducts.collectAsState()
    val orders by viewModel.allOrders.collectAsState()
    val comments by viewModel.allComments.collectAsState()
    val members by viewModel.allMembers.collectAsState()
    val emailLogs by viewModel.emailLogs.collectAsState()
    val logs by viewModel.diagnosticsLogs.collectAsState()

    // Calculations
    val productCount = products.size
    val orderCount = orders.size
    val memberCount = members.size
    val totalRevenue = orders.filter { it.status in listOf("Dibayar", "Dikirim", "Selesai") }.sumOf { it.totalPrice }
    val pendingCommentsCount = comments.filter { !it.isApproved }.size
    val outOfStockCount = products.filter { it.stock == 0 }.size

    val hasRlsError = logs.any { it.contains("403") || it.contains("401") || it.contains("Forbidden") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (hasRlsError) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC62828)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PENTING: Error 403 / RLS Terdeteksi!",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB71C1C),
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Supabase menolak akses (HTTP 403) karena fitur Row Level Security (RLS) diaktifkan secara default pada tabel-tabel database Anda di dashboard Supabase. Hal ini menyebabkan pesanan baru dari emulator tidak tersimpan di cloud, sehingga tidak sinkron ke HP Anda.",
                            fontSize = 12.sp,
                            color = Color.Black,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "💡 Solusi: Silakan salin script SQL di bawah ini, lalu jalankan di menu 'SQL Editor' di dashboard website Supabase Anda untuk menonaktifkan RLS:",
                            fontSize = 12.sp,
                            color = Color.Black,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val sqlScript = """
                            ALTER TABLE public.orders DISABLE ROW LEVEL SECURITY;
                            ALTER TABLE public.users DISABLE ROW LEVEL SECURITY;
                            ALTER TABLE public.products DISABLE ROW LEVEL SECURITY;
                            ALTER TABLE public.comments DISABLE ROW LEVEL SECURITY;
                        """.trimIndent()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(6.dp))
                                .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = sqlScript,
                                fontSize = 10.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = Color.DarkGray
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                            Button(
                                onClick = {
                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(sqlScript))
                                    viewModel.uiMessage.value = "Script SQL RLS berhasil disalin!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Salin Script SQL", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Grid Box layout
        item {
            Text("Ringkasan Metrik Toko", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricBox(title = "Produk", value = productCount.toString(), color = MercuryRed, modifier = Modifier.weight(1f))
                    MetricBox(title = "Pesanan", value = orderCount.toString(), color = MercuryRed, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricBox(title = "Member", value = memberCount.toString(), color = MercuryRed, modifier = Modifier.weight(1f))
                    MetricBox(title = "Pendapatan", value = "Rp ${String.format("%,.0f", totalRevenue)}", color = Color(0xFF388E3C), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricBox(title = "Komentar Pending", value = pendingCommentsCount.toString(), color = Color(0xFFF57C00), modifier = Modifier.weight(1f))
                    MetricBox(title = "Stok Habis", value = outOfStockCount.toString(), color = if (outOfStockCount > 0) Color.Red else Color.Gray, modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Divider(color = LightGrey)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Mail, contentDescription = null, tint = MercuryRed, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Email Terkirim ke Admin", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            }
            Text("Tujuan SMTP: dianmerkuri@gmail.com", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (emailLogs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LightGrey, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada email terkirim.", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            items(emailLogs) { mail ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightGrey),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Penerima: ${mail.recipient}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MercuryRed)
                            val format = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
                            Text(format.format(Date(mail.timestamp)), fontSize = 10.sp, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(mail.subject, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                mail.content,
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                lineHeight = 15.sp,
                                maxLines = 10,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = LightGrey),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, color = Color.DarkGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// 2. TELEGRAM SETTING TAB
@Composable
fun AdminTelegramTab(viewModel: MainViewModel) {
    val content by viewModel.appContent.collectAsState()
    val testResult by viewModel.telegramTestResult.collectAsState()

    content?.let { appSettings ->
        var botToken by remember(appSettings.telegramBotToken) { mutableStateOf(appSettings.telegramBotToken) }
        var chatId by remember(appSettings.telegramChatId) { mutableStateOf(appSettings.telegramChatId) }
        var isTelegramActive by remember(appSettings.isTelegramEnabled) { mutableStateOf(appSettings.isTelegramEnabled) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = MercuryRed, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Notifikasi Telegram", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Terima notifikasi order & member baru langsung di Telegram Anda - gratis, tanpa server.",
                fontSize = 13.sp,
                color = Color.Gray,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightGrey),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cara mendapatkan:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "1. Buka Telegram, chat ke @BotFather -> ketik /newbot -> ikuti langkah -> salin BOT TOKEN.\n" +
                        "2. Chat ke @userinfobot -> salin angka CHAT ID Anda.\n" +
                        "3. Mulai chat dengan bot Anda (tekan Start) agar bot bisa mengirim pesan.",
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = botToken,
                onValueChange = { botToken = it },
                label = { Text("Bot Token") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tele_bot_token_field"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = chatId,
                onValueChange = { chatId = it },
                label = { Text("Chat ID") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tele_chat_id_field"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
            )

            val botIdFromToken = botToken.substringBefore(":").trim()
            val isUsingBotIdAsChatId = chatId.trim() == botIdFromToken && botIdFromToken.isNotEmpty()

            if (isUsingBotIdAsChatId) {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = Color(0xFF856404),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Peringatan: Chat ID yang dimasukkan sama dengan ID Bot Anda ($botIdFromToken). Bot tidak bisa mengirim pesan ke dirinya sendiri! Harap gunakan CHAT ID Anda sendiri (angka akun personal Anda, misal: 5409995920) yang diperoleh dari @userinfobot.",
                            color = Color(0xFF856404),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        botToken = "8628987527:AAHRNEoyiVraPCtOCLeAQphenz-mRRGsqhY"
                        chatId = "5409995920"
                    },
                    modifier = Modifier.testTag("reset_tele_to_default")
                ) {
                    Text("Gunakan Default System", color = MercuryRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Notifikasi Telegram aktif", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 14.sp)
                Switch(
                    checked = isTelegramActive,
                    onCheckedChange = { isTelegramActive = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MercuryRed),
                    modifier = Modifier.testTag("tele_status_switch")
                )
            }

            if (testResult != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (testResult?.contains("Sukses") == true) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Hasil Uji Koneksi:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (testResult?.contains("Sukses") == true) Color(0xFF2E7D32) else Color(0xFFC62828)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = testResult ?: "",
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 17.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = { viewModel.clearTelegramTestResult() },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Tutup", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.testTelegramConnection(botToken, chatId)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("test_tele_settings"),
                    border = BorderStroke(1.dp, MercuryRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MercuryRed)
                ) {
                    Text("Uji Kirim Pesan", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        viewModel.updateAppContentAdmin(
                            appSettings.copy(
                                telegramBotToken = botToken,
                                telegramChatId = chatId,
                                isTelegramEnabled = isTelegramActive
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("save_tele_settings")
                ) {
                    Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 3. PRODUCTS TAB (CRUD)
@Composable
fun AdminProdukTab(viewModel: MainViewModel) {
    val products by viewModel.allProducts.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedProductForEdit by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MercuryRed,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_product_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
            }
        },
        containerColor = Color.White
    ) { paddingVals ->
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingVals),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Belum ada produk", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingVals)
            ) {
                items(products) { p ->
                    AdminProductItemRow(
                        product = p,
                        onEdit = { selectedProductForEdit = p },
                        onDelete = { viewModel.deleteProductAdmin(p.id) }
                    )
                }
            }
        }

        // Add Product dialog
        if (showAddDialog) {
            ProductUpsertDialog(
                viewModel = viewModel,
                productToEdit = null,
                onDismiss = { showAddDialog = false }
            )
        }

        // Edit Product dialog
        selectedProductForEdit?.let { p ->
            ProductUpsertDialog(
                viewModel = viewModel,
                productToEdit = p,
                onDismiss = { selectedProductForEdit = null }
            )
        }
    }
}

@Composable
fun AdminProductItemRow(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LightGrey),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = com.example.utils.ImageUtils.getCoilModel(product.imageUrl),
                contentDescription = product.name,
                modifier = Modifier
                    .size(65.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Rp ${String.format("%,.0f", product.price)}", color = MercuryRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Stok: ${product.stock} • Kategori: ${product.category}", color = Color.Gray, fontSize = 11.sp)
            }
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_product_${product.id}")) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.DarkGray)
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_product_${product.id}")) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MercuryRed)
                }
            }
        }
    }
}

@Composable
fun ProductUpsertDialog(
    viewModel: MainViewModel,
    productToEdit: Product?,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(productToEdit?.name ?: "") }
    var description by remember { mutableStateOf(productToEdit?.description ?: "") }
    var priceString by remember { mutableStateOf(productToEdit?.price?.toInt()?.toString() ?: "") }
    var stockString by remember { mutableStateOf(productToEdit?.stock?.toString() ?: "") }
    var imageUrl by remember { mutableStateOf(productToEdit?.imageUrl ?: "") }
    var imageUrl2 by remember { mutableStateOf(productToEdit?.imageUrl2 ?: "") }
    var imageUrl3 by remember { mutableStateOf(productToEdit?.imageUrl3 ?: "") }
    var category by remember { mutableStateOf(productToEdit?.category ?: "Merkuri") }

    val categories = listOf("Merkuri")

    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var activeImageField by remember { mutableStateOf(1) }
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                val dataUrl = com.example.utils.ImageUtils.uriToCompressedBase64(context, uri)
                if (dataUrl != null) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        when (activeImageField) {
                            1 -> imageUrl = dataUrl
                            2 -> imageUrl2 = dataUrl
                            3 -> imageUrl3 = dataUrl
                        }
                    }
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (productToEdit == null) "Tambah Produk Baru" else "Edit Produk",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                // Category selector buttons
                Column {
                    Text("Pilih Kategori:", fontSize = 12.sp, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MercuryRed,
                                    selectedLabelColor = Color.White,
                                    containerColor = LightGrey,
                                    labelColor = Color.Black
                                ),
                                border = null
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = priceString,
                    onValueChange = { priceString = it },
                    label = { Text("Harga (Rupiah)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                OutlinedTextField(
                    value = stockString,
                    onValueChange = { stockString = it },
                    label = { Text("Jumlah Stok") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = if (imageUrl.startsWith("data:image") || imageUrl.length > 500) "[Foto Terkompresi (Base64)]" else imageUrl,
                        onValueChange = { newValue ->
                            if (imageUrl.startsWith("data:image") || imageUrl.length > 500) {
                                if (newValue != "[Foto Terkompresi (Base64)]") {
                                    imageUrl = ""
                                }
                            } else {
                                imageUrl = newValue
                            }
                        },
                        label = { Text("URL / URI Foto 1 (Utama)") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                    )
                    Button(
                        onClick = {
                            activeImageField = 1
                            filePickerLauncher.launch("image/*")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Pilih", fontSize = 12.sp, color = Color.White)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = if (imageUrl2.startsWith("data:image") || imageUrl2.length > 500) "[Foto Terkompresi (Base64)]" else imageUrl2,
                        onValueChange = { newValue ->
                            if (imageUrl2.startsWith("data:image") || imageUrl2.length > 500) {
                                if (newValue != "[Foto Terkompresi (Base64)]") {
                                    imageUrl2 = ""
                                }
                            } else {
                                imageUrl2 = newValue
                            }
                        },
                        label = { Text("URL / URI Foto 2 (Opsional)") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                    )
                    Button(
                        onClick = {
                            activeImageField = 2
                            filePickerLauncher.launch("image/*")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Pilih", fontSize = 12.sp, color = Color.White)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = if (imageUrl3.startsWith("data:image") || imageUrl3.length > 500) "[Foto Terkompresi (Base64)]" else imageUrl3,
                        onValueChange = { newValue ->
                            if (imageUrl3.startsWith("data:image") || imageUrl3.length > 500) {
                                if (newValue != "[Foto Terkompresi (Base64)]") {
                                    imageUrl3 = ""
                                }
                            } else {
                                imageUrl3 = newValue
                            }
                        },
                        label = { Text("URL / URI Foto 3 (Opsional)") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                    )
                    Button(
                        onClick = {
                            activeImageField = 3
                            filePickerLauncher.launch("image/*")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Pilih", fontSize = 12.sp, color = Color.White)
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Panjang") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Batal", color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            val price = priceString.toDoubleOrNull() ?: 0.0
                            val stock = stockString.toIntOrNull() ?: 0
                            if (name.isNotEmpty() && price > 0.0) {
                                if (productToEdit == null) {
                                    viewModel.addProductAdmin(name, description, category, price, stock, imageUrl, imageUrl2, imageUrl3)
                                } else {
                                    viewModel.updateProductAdmin(
                                        productToEdit.copy(
                                            name = name,
                                            description = description,
                                            category = category,
                                            price = price,
                                            stock = stock,
                                            imageUrl = imageUrl,
                                            imageUrl2 = imageUrl2,
                                            imageUrl3 = imageUrl3
                                        )
                                    )
                                }
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 4. PESANAN TAB (Manage order statuses or QRIS generation)
@Composable
fun AdminPesananTab(viewModel: MainViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    var selectedOrderForQrisUpload by remember { mutableStateOf<Order?>(null) }
    var filterQrisRequestsOnly by remember { mutableStateOf(false) }
    var selectedStatusFilter by remember { mutableStateOf("Semua") }

    val statusOptions = listOf("Semua", "Pending", "Dibayar", "Dikirim", "Selesai", "Dibatalkan")

    val filteredList = orders.filter { order ->
        val matchesQris = if (filterQrisRequestsOnly) order.qrisRequested else true
        val matchesStatus = if (selectedStatusFilter == "Semua") true else order.status.equals(selectedStatusFilter, ignoreCase = true)
        matchesQris && matchesStatus
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Kelola Pesanan Pelanggan", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            
            // Filter QRIS requests toggle button
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Request QRIS", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = filterQrisRequestsOnly,
                    onCheckedChange = { filterQrisRequestsOnly = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MercuryRed),
                    modifier = Modifier.testTag("filter_qris_switch")
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))

        // Status Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            statusOptions.forEach { status ->
                val isSelected = selectedStatusFilter == status
                val count = if (status == "Semua") orders.size else orders.count { it.status.equals(status, ignoreCase = true) }
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedStatusFilter = status },
                    label = { 
                        Text(
                            text = if (count > 0) "$status ($count)" else status,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        ) 
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MercuryRed,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = Color.DarkGray
                    ),
                    border = BorderStroke(1.dp, if (isSelected) MercuryRed else Color.LightGray.copy(alpha = 0.6f))
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Tidak ada pesanan cocok dengan filter.", color = Color.Gray, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredList) { order ->
                    AdminOrderCardItem(
                        order = order,
                        viewModel = viewModel,
                        onUploadQrisTrigger = { selectedOrderForQrisUpload = order }
                    )
                }
            }
        }
    }

    // Modal dialogue to input/mock QRIS image uploads
    selectedOrderForQrisUpload?.let { order ->
        QrisUploadDialog(
            order = order,
            viewModel = viewModel,
            onDismiss = { selectedOrderForQrisUpload = null }
        )
    }
}

@Composable
fun AdminOrderCardItem(
    order: Order,
    viewModel: MainViewModel,
    onUploadQrisTrigger: () -> Unit
) {
    var showCancelConfirmDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LightGrey),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.id, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                val statusBgColor = when (order.status) {
                    "Pending" -> Color(0xFFF57C00)
                    "Dibayar" -> Color(0xFF388E3C)
                    "Dikirim" -> Color(0xFF1976D2)
                    "Dibatalkan" -> Color(0xFFD32F2F)
                    else -> Color.DarkGray
                }
                Box(
                    modifier = Modifier
                        .background(statusBgColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(order.status, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Pemesan: ${order.userName} (${order.userEmail})", fontSize = 13.sp, color = Color.DarkGray)
            Text("Detail: ${order.itemsJson}", fontSize = 13.sp, color = Color.DarkGray)
            Text("Alamat: ${order.userAddress} • Telp: ${order.userPhone}", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Tagihan: Rp ${String.format("%,.0f", order.totalPrice)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MercuryRed)
                val bankSuffix = if (order.selectedBank != null) " (${order.selectedBank})" else ""
                Text("Metode: ${order.paymentMethod}$bankSuffix", fontSize = 11.sp, color = Color.Gray)
            }

            if (order.paymentProofUrl != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF388E3C), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bukti Transfer Diunggah Pelanggan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        AsyncImage(
                            model = com.example.utils.ImageUtils.getCoilModel(order.paymentProofUrl),
                            contentDescription = "Bukti Transfer Pelanggan",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            // Unpaid Bank QRIS request visual notifications
            if (order.qrisRequested && order.status == "Pending") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFFFB74D), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Permintaan QRIS!", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFE65100))
                            Text(
                                if (order.qrisImageUrl != null) "QRIS sudah dilampirkan admin. Pelanggan dapat memindainya."
                                else "Pelanggan meminta unggahan QRIS untuk melunasi pembayaran.",
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            // Administrative Handlers & Actions
            when (order.status) {
                "Pending" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onUploadQrisTrigger,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color.Gray),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("upload_qris_btn_${order.id}")
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (order.qrisImageUrl != null) "Ubah QRIS" else "Unggah QRIS", color = Color.Black, fontSize = 12.sp)
                            }

                            Button(
                                onClick = { viewModel.updateOrderStatusAdmin(order.id, "Dibayar") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("confirm_payment_btn_${order.id}")
                            ) {
                                Text("Konfirmasi Bayar", color = Color.White, fontSize = 12.sp)
                            }
                        }

                        OutlinedButton(
                            onClick = { showCancelConfirmDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                            border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cancel_order_btn_${order.id}")
                        ) {
                            Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Batalkan Pesanan", color = Color(0xFFD32F2F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                "Dibayar" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.updateOrderStatusAdmin(order.id, "Dikirim") },
                            colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ship_order_btn_${order.id}")
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Kirim Pesanan", color = Color.White, fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { showCancelConfirmDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                            border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("cancel_order_btn_${order.id}")
                        ) {
                            Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Batalkan", color = Color(0xFFD32F2F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                "Dikirim" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.updateOrderStatusAdmin(order.id, "Selesai") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("done_order_btn_${order.id}")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Selesaikan Pesanan", color = Color.White, fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { showCancelConfirmDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                            border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("cancel_order_btn_${order.id}")
                        ) {
                            Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Batalkan", color = Color(0xFFD32F2F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                "Dibatalkan" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pesanan telah dibatalkan.", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF388E3C), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Status: Selesai & Sukses", color = Color(0xFF388E3C), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Confirmation dialog before cancelling order
    if (showCancelConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showCancelConfirmDialog = false },
            icon = {
                Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(32.dp))
            },
            title = {
                Text("Batalkan Pesanan?", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
            },
            text = {
                Column {
                    Text(
                        "Apakah Anda yakin ingin membatalkan pesanan ${order.id} dari ${order.userName}?",
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Status pesanan akan diubah menjadi 'Dibatalkan', stok barang dikembalikan otomatis, dan status disinkronkan ke Supabase.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirmDialog = false
                        viewModel.updateOrderStatusAdmin(order.id, "Dibatalkan")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    modifier = Modifier.testTag("confirm_cancel_btn_${order.id}")
                ) {
                    Text("Ya, Batalkan Pesanan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCancelConfirmDialog = false },
                    border = BorderStroke(1.dp, Color.Gray)
                ) {
                    Text("Kembali", color = Color.DarkGray)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun QrisUploadDialog(
    order: Order,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    // Elegant predefined standard Qris mockup images for ease of testing
    val presets = listOf(
        Pair("Preset Mercury QRIS Standard", "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=PT%20Kimia%20Makmur%20Jaya%20Total%20Rp%20%20${order.totalPrice}"),
        Pair("Alternative Simple QRIS", "https://images.unsplash.com/photo-1543269865-cbf427effbad?auto=format")
    )
    var customUrl by remember { mutableStateOf(order.qrisImageUrl ?: "") }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    val qrisFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                val dataUrl = com.example.utils.ImageUtils.uriToCompressedBase64(context, uri)
                if (dataUrl != null) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        customUrl = dataUrl
                    }
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Unggah QRIS - ID: ${order.id}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Text("Mendukung pilihan dari galeri, preset instan, atau tempel tautan URL:", fontSize = 12.sp, color = Color.Gray)

                // Native Gallery Image Picker Button
                Button(
                    onClick = { qrisFilePickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PILIH KODE QRIS DARI GALERI", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Render preset buttons
                presets.forEach { (label, mockUrl) ->
                    Button(
                        onClick = { customUrl = mockUrl },
                        colors = ButtonDefaults.buttonColors(containerColor = LightGrey),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(label, color = Color.Black, fontSize = 12.sp)
                    }
                }

                OutlinedTextField(
                    value = if (customUrl.startsWith("data:image") || customUrl.length > 500) "[Foto Terkompresi (Base64)]" else customUrl,
                    onValueChange = { newValue ->
                        if (customUrl.startsWith("data:image") || customUrl.length > 500) {
                            if (newValue != "[Foto Terkompresi (Base64)]") {
                                customUrl = ""
                            }
                        } else {
                            customUrl = newValue
                        }
                    },
                    label = { Text("Atau tempel URL gambar QRIS kustom") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                if (customUrl.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .background(LightGrey, RoundedCornerShape(8.dp))
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = com.example.utils.ImageUtils.getCoilModel(customUrl),
                            contentDescription = "Selected QRIS Preview",
                            modifier = Modifier.fillMaxHeight().clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Batal", color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            if (customUrl.isNotEmpty()) {
                                viewModel.uploadQrisAdmin(order.id, customUrl)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Simpan QRIS", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 5. KOMENTAR TAB (Moderation & Artificial Fake Feedback Generat)
@Composable
fun AdminKomentarTab(viewModel: MainViewModel) {
    val comments by viewModel.allComments.collectAsState()
    var showFakeReviewDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showFakeReviewDialog = true },
                containerColor = MercuryRed,
                contentColor = Color.White,
                modifier = Modifier.testTag("fake_review_fab")
            ) {
                Icon(Icons.Default.AddComment, contentDescription = "Tambah Komentar Buatan")
            }
        },
        containerColor = Color.White
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .padding(16.dp)
        ) {
            Text("Moderasi Kulasan Pelanggan", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            Spacer(modifier = Modifier.height(14.dp))

            if (comments.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Belum ada komentar pelangan.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(comments) { comment ->
                        AdminCommentCardRow(
                            comment = comment,
                            onApprove = { viewModel.approveCommentAdmin(comment) },
                            onDelete = { viewModel.deleteCommentAdmin(comment.id) }
                        )
                    }
                }
            }
        }

        // Fake comment dialog form
        if (showFakeReviewDialog) {
            FakeReviewFormDialog(
                viewModel = viewModel,
                onDismiss = { showFakeReviewDialog = false }
            )
        }
    }
}

@Composable
fun AdminCommentCardRow(comment: Comment, onApprove: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LightGrey),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MercuryRed, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(comment.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(comment.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                        Text(comment.dateString, fontSize = 10.sp, color = Color.Gray)
                    }
                }
                // Star rating representation
                Row {
                    repeat(comment.rating) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(14.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(comment.text, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 17.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Label indicates user review or artificial review
                if (comment.isFake) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE1F5FE), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Buatan (Suntikan Admin)", color = Color(0xFF0288D1), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (comment.isApproved) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Yaudah Disetujui (Tampil di Beranda)", color = Color(0xFF388E3C), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF3E0), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Menunggu Persetujuan", color = Color(0xFFF57C00), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Approve & delete actions buttons
                Row {
                    if (!comment.isApproved) {
                        IconButton(onClick = onApprove, modifier = Modifier.testTag("approve_comment_${comment.id}")) {
                            Icon(Icons.Default.Check, contentDescription = "Setujui", tint = Color(0xFF388E3C))
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_comment_${comment.id}")) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MercuryRed)
                    }
                }
            }
        }
    }
}

@Composable
fun FakeReviewFormDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    var fakeName by remember { mutableStateOf("") }
    var fakeText by remember { mutableStateOf("") }
    var fakeDateString by remember { mutableStateOf("03 Jun 2026") }
    var ratingSelected by remember { mutableStateOf(5) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Form Komentar Buatan", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                Text("Form ini menyuntikkan ulasan 5-bintang buatan dengan kustomisasi lengkap nama, avatar, dan tanggal.", fontSize = 12.sp, color = Color.Gray)

                OutlinedTextField(
                    value = fakeName,
                    onValueChange = { fakeName = it },
                    label = { Text("Nama Pengulas Palsu") },
                    modifier = Modifier.fillMaxWidth().testTag("fake_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                OutlinedTextField(
                    value = fakeDateString,
                    onValueChange = { fakeDateString = it },
                    label = { Text("Tambal Tanggal (Contoh: 03 Jun 2026)") },
                    modifier = Modifier.fillMaxWidth().testTag("fake_date_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Rating Bintang:", fontSize = 12.sp, color = Color.DarkGray)
                    Spacer(modifier = Modifier.width(8.dp))
                    repeat(5) { ind ->
                        val starVal = ind + 1
                        Icon(
                            imageVector = if (starVal <= ratingSelected) Icons.Default.Star else Icons.Outlined.Star,
                            tint = Color(0xFFFFB300),
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { ratingSelected = starVal }
                        )
                    }
                }

                OutlinedTextField(
                    value = fakeText,
                    onValueChange = { fakeText = it },
                    label = { Text("Isi Komentar Ulasan") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .testTag("fake_text_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Batal", color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            if (fakeName.isNotEmpty() && fakeText.isNotEmpty()) {
                                viewModel.injectFakeReview(fakeName, fakeText, fakeDateString, ratingSelected)
                                onDismiss()
                            } else {
                                viewModel.uiMessage.value = "Mohon isi nama dan teks ulasan"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        modifier = Modifier.weight(1f).testTag("fake_review_submit_btn")
                    ) {
                        Text("Suntikkan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 6. MEMBER TAB (Registry, App Version Tracking & Hashed Pass Gen to SMTP dianmerkuri@gmail.com)
@Composable
fun AdminMemberTab(viewModel: MainViewModel) {
    val members by viewModel.allMembers.collectAsState()
    val appContent by viewModel.appContent.collectAsState()
    var selectedMemberForResetDetails by remember { mutableStateOf<Pair<User, String>?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "OUTDATED", "UPDATED"
    var isSendingReminders by remember { mutableStateOf(false) }

    val targetVersionCode = appContent?.latestVersionCode ?: BuildConfig.VERSION_CODE
    val targetVersionName = appContent?.latestVersionName ?: BuildConfig.VERSION_NAME

    val updatedMembers = members.filter { it.appVersionCode >= targetVersionCode }
    val outdatedMembers = members.filter { it.appVersionCode < targetVersionCode }

    val filteredList = members.filter { user ->
        val matchesFilter = when (selectedFilter) {
            "OUTDATED" -> user.appVersionCode < targetVersionCode
            "UPDATED" -> user.appVersionCode >= targetVersionCode
            else -> true
        }
        val matchesSearch = searchQuery.isBlank() ||
                user.name.contains(searchQuery, ignoreCase = true) ||
                user.email.contains(searchQuery, ignoreCase = true) ||
                user.phone.contains(searchQuery, ignoreCase = true) ||
                user.appVersionName.contains(searchQuery, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // TOP SUMMARY CARD: VERSION TRACKING DASHBOARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MercuryRed.copy(alpha = 0.12f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = MercuryRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Monitoring Versi Member",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "Target Rilis: v$targetVersionName (Build $targetVersionCode)",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        
                        // Sync status pulse
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFE0F2FE)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFF0284C7), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Realtime Sync", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // STATS GRID ROW
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Total", fontSize = 11.sp, color = Color.Gray)
                                Text("${members.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                Text("Member", fontSize = 10.sp, color = Color.Gray)
                            }
                        }

                        // Up to Date
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Terbaru", fontSize = 11.sp, color = Color(0xFF15803D), fontWeight = FontWeight.SemiBold)
                                Text("${updatedMembers.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                val pct = if (members.isNotEmpty()) (updatedMembers.size * 100 / members.size) else 0
                                Text("$pct% adopsi", fontSize = 10.sp, color = Color(0xFF16A34A))
                            }
                        }

                        // Outdated
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = if (outdatedMembers.isNotEmpty()) Color(0xFFFEF2F2) else Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (outdatedMembers.isNotEmpty()) Color(0xFFFECACA) else Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Perlu Update", fontSize = 11.sp, color = if (outdatedMembers.isNotEmpty()) MercuryRed else Color.Gray, fontWeight = FontWeight.SemiBold)
                                Text("${outdatedMembers.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (outdatedMembers.isNotEmpty()) MercuryRed else TextDark)
                                Text("Versi Lama", fontSize = 10.sp, color = if (outdatedMembers.isNotEmpty()) MercuryRed else Color.Gray)
                            }
                        }
                    }

                    // MASS NOTIFICATION BUTTON IF OUTDATED MEMBERS EXIST
                    if (outdatedMembers.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                isSendingReminders = true
                                viewModel.sendUpdateReminderToAllOutdated(
                                    members = members,
                                    targetVersionCode = targetVersionCode,
                                    latestVersionName = targetVersionName
                                ) {
                                    isSendingReminders = false
                                }
                            },
                            enabled = !isSendingReminders,
                            colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("send_update_reminder_all_btn")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isSendingReminders) "Mengirim Pengingat..." else "Kirim Notifikasi Update ke ${outdatedMembers.size} Member 🚀",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // SEARCH & FILTER SECTION
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nama, email, no HP, versi...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("member_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MercuryRed,
                        unfocusedBorderColor = Color(0xFFCBD5E1),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    singleLine = true
                )

                // FILTER CHIPS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == "ALL",
                        onClick = { selectedFilter = "ALL" },
                        label = { Text("Semua (${members.size})", fontSize = 12.sp) },
                        leadingIcon = {
                            if (selectedFilter == "ALL") {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        }
                    )
                    FilterChip(
                        selected = selectedFilter == "OUTDATED",
                        onClick = { selectedFilter = "OUTDATED" },
                        label = { Text("Perlu Update (${outdatedMembers.size})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFEBEE),
                            selectedLabelColor = MercuryRed
                        ),
                        leadingIcon = {
                            if (selectedFilter == "OUTDATED") {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MercuryRed, modifier = Modifier.size(14.dp))
                            }
                        }
                    )
                    FilterChip(
                        selected = selectedFilter == "UPDATED",
                        onClick = { selectedFilter = "UPDATED" },
                        label = { Text("Terbaru (${updatedMembers.size})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFE8F5E9),
                            selectedLabelColor = Color(0xFF2E7D32)
                        ),
                        leadingIcon = {
                            if (selectedFilter == "UPDATED") {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                            }
                        }
                    )
                }
            }
        }

        // MEMBER LIST ITEMS
        if (filteredList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PersonSearch, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "Tidak ditemukan member dengan kata kunci '$searchQuery'" else "Tidak ada member pada filter ini.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredList, key = { it.email }) { user ->
                AdminMemberCardItem(
                    user = user,
                    targetVersionCode = targetVersionCode,
                    targetVersionName = targetVersionName,
                    onResetPassword = {
                        viewModel.resetPasswordAdmin(user.email) { newPass ->
                            if (newPass != null) {
                                selectedMemberForResetDetails = Pair(user, newPass)
                            }
                        }
                    },
                    onSendReminder = {
                        viewModel.sendUpdateReminder(user, targetVersionName) {
                            // message handled in ViewModel
                        }
                    }
                )
            }
        }
    }

    // Success dialog showing password generated
    selectedMemberForResetDetails?.let { (user, tempPass) ->
        Dialog(onDismissRequest = { selectedMemberForResetDetails = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF388E3C), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Password Berhasil Direset", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    }
                    Text("Detail Akun: ${user.name} (${user.email})", fontSize = 12.sp, color = Color.Gray)
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LightGrey, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tempPass,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MercuryRed,
                            letterSpacing = 4.sp
                        )
                    }

                    Text(
                        "Informasi Penting:\n" +
                        "1. Password baru di atas secara otomatis telah disimpan (dalam bentuk Hashing SHA-256) ke database.\n" +
                        "2. Kami telah mengirimkan email salinan otomatis kepada: dianmerkuri@gmail.com.\n" +
                        "3. Harap salin password baru di atas dan bagikan secara manual ke member terkait.",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        lineHeight = 16.sp
                    )

                    Button(
                        onClick = { selectedMemberForResetDetails = null },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Selesai & Salin", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMemberCardItem(
    user: User,
    targetVersionCode: Int,
    targetVersionName: String,
    onResetPassword: () -> Unit,
    onSendReminder: () -> Unit
) {
    val isUpToDate = user.appVersionCode >= targetVersionCode
    val isLegacyOrUnknown = user.appVersionCode == 0

    val cardBg = Color.White
    val cardBorder = if (!isUpToDate) Color(0xFFFFCDD2) else Color(0xFFE2E8F0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_card_${user.email}"),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // ROW: Name + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextDark
                    )
                    Text(
                        text = user.email,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // STATUS BADGE
                if (isUpToDate) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, Color(0xFFA5D6A7))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "v${user.appVersionName.ifBlank { targetVersionName }} (Terbaru)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                } else if (isLegacyOrUnknown) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFF8E1),
                        border = BorderStroke(1.dp, Color(0xFFFFE082))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.HelpOutline, contentDescription = null, tint = Color(0xFFF57F17), modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Versi Lama / Belum Aktif",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57F17)
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, Color(0xFFEF9A9A))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MercuryRed, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "v${user.appVersionName} (Perlu Update)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MercuryRed
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color(0xFFF1F5F9))
            Spacer(modifier = Modifier.height(10.dp))

            // INFO GRID (Telepon, Alamat, Terakhir Aktif, Versi Terpasang)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Telepon: ", fontSize = 12.sp, color = Color.Gray)
                    Text(user.phone.ifBlank { "-" }, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextDark)
                }

                // === PASSWORD ASLI MEMBER ===
                var showPassword by remember { mutableStateOf(false) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Password: ", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        text = when {
                            user.passwordPlain.isBlank() -> "(lama — silakan reset)"
                            showPassword -> user.passwordPlain
                            else -> "•".repeat(user.passwordPlain.length.coerceIn(4, 10))
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (user.passwordPlain.isBlank()) Color.Gray else Color(0xFF1565C0)
                    )
                    if (user.passwordPlain.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Tampilkan password",
                            tint = Color.Gray,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { showPassword = !showPassword }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Alamat: ", fontSize = 12.sp, color = Color.Gray)
                    Text(user.address.ifBlank { "-" }, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextDark, modifier = Modifier.weight(1f))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Terakhir Aktif: ", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        user.lastActiveAt.ifBlank { "Belum ada riwayat login" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (user.lastActiveAt.isNotBlank()) TextDark else Color.Gray
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = if (isUpToDate) Color(0xFF2E7D32) else MercuryRed, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Versi Terpasang: ", fontSize = 12.sp, color = Color.Gray)
                    val versionDetail = if (user.appVersionCode > 0) {
                        "v${user.appVersionName} (Build ${user.appVersionCode})"
                    } else {
                        "Versi Lama (Legacy < v2.0)"
                    }
                    Text(
                        text = versionDetail,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUpToDate) Color(0xFF2E7D32) else MercuryRed
                    )
                }

                if (user.updateReminderTimestamp > 0L) {
                    val formattedReminderTime = try {
                        java.text.SimpleDateFormat("dd MMM, HH:mm", java.util.Locale("id", "ID")).format(java.util.Date(user.updateReminderTimestamp))
                    } catch (e: Exception) {
                        ""
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pengingat Terakhir: ", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            text = "Terkirim $formattedReminderTime",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFD97706)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            var isSendingThisReminder by remember { mutableStateOf(false) }

            // ACTION BUTTONS (Pengingat Update jika belum update & Generate Password Baru)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isUpToDate) {
                    Button(
                        onClick = {
                            isSendingThisReminder = true
                            onSendReminder()
                            isSendingThisReminder = false
                        },
                        enabled = !isSendingThisReminder,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF1F2)),
                        border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("remind_update_${user.email}")
                    ) {
                        if (isSendingThisReminder) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = MercuryRed)
                        } else {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MercuryRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ingatkan Update", color = MercuryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedButton(
                    onClick = onResetPassword,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isUpToDate) MercuryRed else Color(0xFFCBD5E1)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isUpToDate) Color(0xFFFFF1F2) else Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("reset_password_for_${user.email}")
                ) {
                    Icon(Icons.Default.VpnKey, contentDescription = null, tint = MercuryRed, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset Password", color = MercuryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 7. CONTENT TAB (CMS Banner & About Us)
@Composable
fun AdminKontenTab(viewModel: MainViewModel) {
    val content by viewModel.appContent.collectAsState()

    content?.let { cms ->
        var bannerUrl by remember { mutableStateOf(cms.heroBannerUrl) }
        var bannerTitle by remember { mutableStateOf(cms.heroTitle) }
        var bannerSubtitle by remember { mutableStateOf(cms.heroSubtitle) }
        var aboutText by remember { mutableStateOf(cms.aboutUsText) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Banner / Hero Image", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
            
            // Visual Preview layout frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                AsyncImage(
                    model = com.example.utils.ImageUtils.getCoilModel(bannerUrl),
                    contentDescription = "CMS Preview",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.4f)))
                Text(bannerTitle, color = Color.White, modifier = Modifier.align(Alignment.Center), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            OutlinedTextField(
                value = bannerUrl,
                onValueChange = { bannerUrl = it },
                label = { Text("URL Foto Banner") },
                modifier = Modifier.fillMaxWidth().testTag("banner_url_cms_field"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
            )

            OutlinedTextField(
                value = bannerTitle,
                onValueChange = { bannerTitle = it },
                label = { Text("Judul Banner") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
            )

            OutlinedTextField(
                value = bannerSubtitle,
                onValueChange = { bannerSubtitle = it },
                label = { Text("Subjudul Banner") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text("Teks 'Tentang Kami'", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)

            OutlinedTextField(
                value = aboutText,
                onValueChange = { aboutText = it },
                label = { Text("Tentang Kami (Rich Text Box Editor)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .testTag("about_us_cms_field"),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    viewModel.updateAppContentAdmin(
                        cms.copy(
                            heroBannerUrl = bannerUrl,
                            heroTitle = bannerTitle,
                            heroSubtitle = bannerSubtitle,
                            aboutUsText = aboutText
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("save_cms_content_btn")
            ) {
                Text("Simpan CMS Konten", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 8. PEMBAYARAN TAB (Bank account routes toggling & editing)
@Composable
fun AdminPembayaranTab(viewModel: MainViewModel) {
    val content by viewModel.appContent.collectAsState()
    val bankChannels by viewModel.allBankChannels.collectAsState()
    var isAddEditBankDialogOpen by remember { mutableStateOf(false) }
    var selectedBankForEdit by remember { mutableStateOf<BankChannel?>(null) }

    val slate900 = Color(0xFF0F172A)
    val slate600 = Color(0xFF475569)

    content?.let { pay ->
        var isBankEnabled by remember { mutableStateOf(pay.isTransferBankEnabled) }
        var isCodEnabled by remember { mutableStateOf(pay.isCodEnabled) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Aktifkan / nonaktifkan metode pembayaran yang tampil saat checkout.", fontSize = 13.sp, color = Color.Gray, lineHeight = 18.sp)

            Card(
                colors = CardDefaults.cardColors(containerColor = LightGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Transfer Bank", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(if (isBankEnabled) "Aktif" else "Nonaktif", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = isBankEnabled,
                            onCheckedChange = { isBankEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MercuryRed)
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("COD (Bayar di Tempat)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(if (isCodEnabled) "Aktif" else "Nonaktif", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = isCodEnabled,
                            onCheckedChange = { isCodEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MercuryRed)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.updateAppContentAdmin(
                        pay.copy(
                            isTransferBankEnabled = isBankEnabled,
                            isCodEnabled = isCodEnabled
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("save_general_payment_status")
            ) {
                Text("Simpan Status Pembayaran Utama", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // SHIPPING FEE SETTING CARD
            Text("Pengaturan Biaya Pengiriman", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
            
            val savedFee by viewModel.shippingFee.collectAsState()
            var shippingFeeInput by remember(savedFee) { mutableStateOf(savedFee.toLong().toString()) }
            
            Card(
                colors = CardDefaults.cardColors(containerColor = LightGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Atur biaya pengiriman flat untuk setiap pesanan yang dilakukan oleh pelanggan.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )
                    
                    OutlinedTextField(
                        value = shippingFeeInput,
                        onValueChange = { newValue ->
                            if (newValue.all { it.isDigit() }) {
                                shippingFeeInput = newValue
                            }
                        },
                        label = { Text("Biaya Pengiriman (Rp)") },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("shipping_fee_admin_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = MercuryRed,
                            unfocusedBorderColor = Color.LightGray,
                            focusedLabelColor = MercuryRed,
                            unfocusedLabelColor = Color.Gray
                        )
                    )
                    
                    Button(
                        onClick = {
                            val feeValue = shippingFeeInput.toDoubleOrNull() ?: 0.0
                            viewModel.updateShippingFee(feeValue)
                            viewModel.uiMessage.value = "Biaya pengiriman berhasil diperbarui menjadi Rp ${String.format("%,.0f", feeValue)}"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .testTag("save_shipping_fee_button")
                    ) {
                        Text("Simpan Biaya Pengiriman", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bank Channels Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MercuryRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Rekening Bank Penerima", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                }

                Button(
                    onClick = {
                        selectedBankForEdit = null
                        isAddEditBankDialogOpen = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("add_bank_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Rekening", modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah Rekening", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Text(
                text = "Tambahkan beberapa rekening bank transfer. Semua rekening yang aktif akan otomatis ditampilkan sebagai pilihan pembayaran saat checkout pelanggan secara dinamis.",
                fontSize = 11.5.sp,
                color = Color.Gray,
                lineHeight = 16.sp
            )

            // Bank Channels List
            if (bankChannels.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                        .background(LightGrey, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(32.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Belum ada rekening bank yang terdaftar.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    bankChannels.forEach { channel ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = LightGrey),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Bank Logo / Accent
                                        if (!channel.logoUrl.isNullOrEmpty()) {
                                            AsyncImage(
                                                model = com.example.utils.ImageUtils.getCoilModel(channel.logoUrl),
                                                contentDescription = channel.bankName,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.White)
                                                    .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                                    .padding(4.dp),
                                                contentScale = ContentScale.Fit
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.Gray.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "Bank ${channel.bankName}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = slate900
                                                )
                                                if (!channel.isActive) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .background(Color.LightGray.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                                    ) {
                                                        Text("Nonaktif", fontSize = 8.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "No: ${channel.accountNo}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = slate600
                                            )
                                            Text(
                                                text = "a.n ${channel.accountName}",
                                                fontSize = 11.5.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    Switch(
                                        checked = channel.isActive,
                                        onCheckedChange = { isChecked ->
                                            viewModel.saveBankChannelAdmin(channel.copy(isActive = isChecked))
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MercuryRed)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = Color.LightGray.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            selectedBankForEdit = channel
                                            isAddEditBankDialogOpen = true
                                        },
                                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.4f)),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(32.dp)
                                            .testTag("edit_bank_btn_${channel.id}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(14.dp), tint = Color.DarkGray)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit", fontSize = 11.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            viewModel.deleteBankChannelAdmin(channel.id)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(32.dp)
                                            .testTag("delete_bank_btn_${channel.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", modifier = Modifier.size(14.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Hapus", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Add / Edit Bank Dialog
    if (isAddEditBankDialogOpen) {
        AddEditBankDialog(
            channel = selectedBankForEdit,
            onDismiss = { isAddEditBankDialogOpen = false },
            onSave = { channel ->
                viewModel.saveBankChannelAdmin(channel)
                isAddEditBankDialogOpen = false
            }
        )
    }
}

@Composable
fun AddEditBankDialog(
    channel: BankChannel?, // null means Add, non-null means Edit
    onDismiss: () -> Unit,
    onSave: (BankChannel) -> Unit
) {
    val bankPresets = listOf(
        Pair("BCA", "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5c/Bank_Central_Asia.svg/320px-Bank_Central_Asia.svg.png"),
        Pair("Mandiri", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ad/Bank_Mandiri_logo_2016.svg/320px-Bank_Mandiri_logo_2016.svg.png"),
        Pair("BRI", "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2e/BRI_Logo.svg/320px-BRI_Logo.svg.png"),
        Pair("BNI", "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5c/Bank_Negara_Indonesia.svg/320px-Bank_Negara_Indonesia.svg.png"),
        Pair("BSI", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a4/Bank_Syariah_Indonesia.svg/320px-Bank_Syariah_Indonesia.svg.png")
    )

    var selectedPresetIndex by remember {
        mutableStateOf(
            if (channel == null) 0
            else bankPresets.indexOfFirst { it.first.lowercase() == channel.bankName.lowercase() }.let { if (it == -1) bankPresets.size else it }
        )
    }

    var bankName by remember { mutableStateOf(channel?.bankName ?: "BCA") }
    var accountNo by remember { mutableStateOf(channel?.accountNo ?: "") }
    var accountName by remember { mutableStateOf(channel?.accountName ?: "PT Kimia Makmur Jaya") }
    var logoUrl by remember { mutableStateOf(channel?.logoUrl ?: bankPresets[0].second) }
    var isActive by remember { mutableStateOf(channel?.isActive ?: true) }

    var expandedPreset by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (channel == null) "Tambah Rekening Bank" else "Edit Rekening Bank",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = Color.Black
                )

                Divider(color = Color.LightGray.copy(alpha = 0.4f))

                // Selector Preset Bank
                Text("Preset Bank Pilihan", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandedPreset = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
                    ) {
                        val selectionText = if (selectedPresetIndex < bankPresets.size) bankPresets[selectedPresetIndex].first else "Kustom / Bank Lain"
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(selectionText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                    DropdownMenu(
                        expanded = expandedPreset,
                        onDismissRequest = { expandedPreset = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        bankPresets.forEachIndexed { idx, pair ->
                            DropdownMenuItem(
                                text = { Text(pair.first, fontWeight = FontWeight.Medium) },
                                onClick = {
                                    selectedPresetIndex = idx
                                    bankName = pair.first
                                    logoUrl = pair.second
                                    expandedPreset = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Kustom / Bank Lain", fontWeight = FontWeight.Medium) },
                            onClick = {
                                selectedPresetIndex = bankPresets.size
                                bankName = ""
                                logoUrl = ""
                                expandedPreset = false
                            }
                        )
                    }
                }

                // Field Bank Name
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Nama Bank") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selectedPresetIndex == bankPresets.size,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                // Account Number
                OutlinedTextField(
                    value = accountNo,
                    onValueChange = { accountNo = it },
                    label = { Text("No. Rekening") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                // Account Name
                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("Atas Nama (Pemegang Rekening)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                // Logo URL
                OutlinedTextField(
                    value = logoUrl,
                    onValueChange = { logoUrl = it },
                    label = { Text("URL Logo Bank (Gambar PNG)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MercuryRed, focusedLabelColor = MercuryRed)
                )

                // Logo Preview
                if (logoUrl.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.LightGray.copy(alpha = 0.15f))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = com.example.utils.ImageUtils.getCoilModel(logoUrl),
                            contentDescription = "Preview Logo",
                            modifier = Modifier.height(30.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Aktifkan Metode Ini", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MercuryRed)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
                    ) {
                        Text("Batal", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            if (bankName.trim().isEmpty() || accountNo.trim().isEmpty() || accountName.trim().isEmpty()) {
                                return@Button
                            }
                            onSave(
                                BankChannel(
                                    id = channel?.id ?: 0,
                                    bankName = bankName.trim(),
                                    accountNo = accountNo.trim(),
                                    accountName = accountName.trim(),
                                    logoUrl = logoUrl.trim(),
                                    isActive = isActive
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDiagnosticsTab(viewModel: MainViewModel) {
    val logs by viewModel.diagnosticsLogs.collectAsState()
    val isConfigured = SupabaseClient.isConfigured
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = if (isConfigured) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isConfigured) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = null,
                        tint = if (isConfigured) Color(0xFF2E7D32) else Color(0xFFC62828),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isConfigured) "Koneksi Supabase Aktif" else "Supabase Belum Dikonfigurasi",
                        fontWeight = FontWeight.Bold,
                        color = if (isConfigured) Color(0xFF1B5E20) else Color(0xFFB71C1C),
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isConfigured) "Aplikasi terhubung ke database cloud Supabase: ${SupabaseClient.supabaseUrl}" else "Harap isi SUPABASE_URL and SUPABASE_ANON_KEY di panel Secrets atau berkas .env Anda.",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        var showManualConfig by remember { mutableStateOf(false) }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = Color(0xFF334155))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Koneksi Supabase Manual", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                    }
                    IconButton(onClick = { showManualConfig = !showManualConfig }) {
                        Icon(
                            imageVector = if (showManualConfig) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand",
                            tint = Color(0xFF475569)
                        )
                    }
                }
                
                if (showManualConfig) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Jika Anda mengunduh APK ke ponsel dan ingin menyambungkan ke Supabase Anda sendiri tanpa melakukan build ulang, masukkan kredensial Supabase Anda di sini.",
                        fontSize = 11.sp,
                        color = Color(0xFF475569),
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    var urlInput by remember { mutableStateOf(SupabaseClient.overrideUrl ?: "") }
                    var keyInput by remember { mutableStateOf(SupabaseClient.overrideAnonKey ?: "") }
                    
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("SUPABASE_URL", fontSize = 12.sp) },
                        placeholder = { Text("https://xxx.supabase.co") },
                        modifier = Modifier.fillMaxWidth().testTag("manual_supabase_url_input"),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("SUPABASE_ANON_KEY", fontSize = 12.sp) },
                        placeholder = { Text("eyJhbGciOiJIUzI1NiI...") },
                        modifier = Modifier.fillMaxWidth().testTag("manual_supabase_key_input"),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (!SupabaseClient.overrideUrl.isNullOrEmpty() || !SupabaseClient.overrideAnonKey.isNullOrEmpty()) {
                            TextButton(
                                onClick = {
                                    viewModel.updateSupabaseConfig("", "")
                                    urlInput = ""
                                    keyInput = ""
                                },
                                modifier = Modifier.testTag("reset_manual_config_button")
                            ) {
                                Text("Gunakan Bawaan", color = Color.Red, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        
                        Button(
                            onClick = {
                                viewModel.updateSupabaseConfig(urlInput, keyInput)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                            modifier = Modifier.testTag("save_manual_config_button")
                        ) {
                            Text("Simpan & Hubungkan", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        val hasRlsError = logs.any { it.contains("403") || it.contains("401") || it.contains("Forbidden") }
        if (hasRlsError) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC62828)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFC62828),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Deteksi RLS Aktif (HTTP 403)!",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB71C1C),
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Supabase menolak akses tulis (HTTP 403) karena fitur Row Level Security (RLS) sedang aktif di tabel database Anda. Agar member dapat memesan dan meminta QRIS, jalankan script SQL berikut di dasbor Supabase Anda.",
                        fontSize = 12.sp,
                        color = Color.Black,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Script SQL untuk Menonaktifkan RLS (Salin & Jalankan):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFFC62828)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val sqlScript = """
                        ALTER TABLE public.orders DISABLE ROW LEVEL SECURITY;
                        ALTER TABLE public.users DISABLE ROW LEVEL SECURITY;
                        ALTER TABLE public.products DISABLE ROW LEVEL SECURITY;
                        ALTER TABLE public.comments DISABLE ROW LEVEL SECURITY;
                    """.trimIndent()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(6.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = sqlScript,
                            fontSize = 10.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = Color.DarkGray
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(sqlScript))
                            viewModel.uiMessage.value = "Script SQL RLS berhasil disalin!"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Salin Script SQL", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Log Aktivitas database (${logs.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Gray
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            viewModel.uiMessage.value = "Menjalankan diagnostik penuh..."
                            val result = SupabaseClient.runFullDiagnostics()
                            if (result == "DONE") {
                                viewModel.uiMessage.value = "Diagnostik Selesai! Periksa Log."
                            } else {
                                viewModel.uiMessage.value = "Diagnostik gagal: $result"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Tes Koneksi", fontSize = 10.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        viewModel.syncDataWithSupabase { msg ->
                            // Msg is handled internally via live UI message/Logs
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Sinkronkan Baru", fontSize = 10.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        SupabaseClient.diagnosticsLogs.value = emptyList()
                        SupabaseClient.log("🧹 Log dibersihkan.")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Bersihkan", fontSize = 10.sp, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Console screen log
        Box(
            modifier = Modifier
                .height(300.dp)
                .fillMaxWidth()
                .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                .border(1.dp, Color.Black, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            if (logs.isEmpty()) {
                Text(
                    text = "Belum ada log aktivitas. Lakukan tindakan (Daftar, Tambah produk, dll) untuk melihat respons API Supabase.",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(logs) { logMsg ->
                        val color = when {
                            logMsg.contains("✔") || logMsg.contains("SUKSES") -> Color(0xFF81C784)
                            logMsg.contains("✖") || logMsg.contains("GAGAL") || logMsg.contains("ERROR") || logMsg.contains("DETAIL ERROR") -> Color(0xFFE57373)
                            logMsg.contains("→") -> Color(0xFF80DEEA)
                            else -> Color.White
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = logMsg,
                                color = color,
                                fontSize = 10.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(logMsg))
                                    viewModel.uiMessage.value = "Log tersalin!"
                                },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Salin Log",
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // FCM Notification Tester Card
        val context = androidx.compose.ui.platform.LocalContext.current
        val fcmToken = remember {
            val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
            prefs.getString("fcm_token", "Mendapatkan fcm token...")
        }
        var testTitle by remember { mutableStateOf("Kimia Makmur Jaya - Test") }
        var testBody by remember { mutableStateOf("Halo Admin! Ini adalah notifikasi uji coba FCM.") }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECEFF1)),
            border = BorderStroke(1.dp, Color.LightGray),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color(0xFF37474F),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tester Notifikasi FCM",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF37474F),
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Token display and copy
                Text(
                    text = "FCM DEVICE TOKEN ADMIN:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = fcmToken ?: "Menunggu token...",
                        fontSize = 10.sp,
                        color = Color.DarkGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(fcmToken ?: ""))
                            viewModel.uiMessage.value = "FCM Token tersalin!"
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Salin", fontSize = 11.sp, color = Color(0xFF1E88E5), fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title Input
                OutlinedTextField(
                    value = testTitle,
                    onValueChange = { testTitle = it },
                    label = { Text("Judul Notifikasi", fontSize = 11.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF37474F),
                        unfocusedBorderColor = Color.LightGray,
                        focusedLabelColor = Color(0xFF37474F)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Body Input
                OutlinedTextField(
                    value = testBody,
                    onValueChange = { testBody = it },
                    label = { Text("Isi Notifikasi", fontSize = 11.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF37474F),
                        unfocusedBorderColor = Color.LightGray,
                        focusedLabelColor = Color(0xFF37474F)
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        try {
                            MyFirebaseMessagingService.sendNotification(context, testTitle, testBody)
                            viewModel.uiMessage.value = "Notifikasi uji coba terkirim!"
                            SupabaseClient.log("🔔 MANUAL FCM TEST SENT: Title='$testTitle', Body='$testBody'")
                        } catch (e: Exception) {
                            viewModel.uiMessage.value = "Gagal kirim notifikasi: ${e.message}"
                            SupabaseClient.log("✖ GAGAL MANUAL FCM TEST: ${e.message}")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF37474F)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("KIRIM NOTIFIKASI UJI COBA", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "💡 Cara setup database:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF57F17)
                )
                Text(
                    text = "Supabase API membutuhkan schema tabel yang tepat agar data tersimpan! Silakan salin detail SQL pembuatan tabel yang ada di dalam berkas dokumentasi, jalankan di 'SQL Editor' dashboard Supabase Anda, dan nonaktifkan RLS (atau buat policy) pada setiap tabel agar inserter kita berjalan lancar.",
                    fontSize = 10.sp,
                    color = Color(0xFF5D4037)
                )
            }
        }
    }
}

// 2. TAB PEMBARUAN APLIKASI (OTA / IN-APP UPDATE SYSTEM)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUpdateAppTab(viewModel: MainViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val appContent by viewModel.appContent.collectAsState(initial = null)

    var targetVersionName by remember(appContent) {
        mutableStateOf(appContent?.latestVersionName ?: "1.2")
    }
    var targetVersionCode by remember(appContent) {
        mutableStateOf((appContent?.latestVersionCode ?: 2).toString())
    }
    var downloadUrl by remember(appContent) {
        mutableStateOf(appContent?.apkDownloadUrl ?: "")
    }
    var changelog by remember(appContent) {
        mutableStateOf(
            appContent?.updateChangelog
                ?: "• Pembaruan performa dan stabilitas aplikasi.\n• Fitur update in-app langsung tanpa copot pasang APK.\n• Perbaikan sistem notifikasi pembatalan pesanan."
        )
    }
    var isForceUpdate by remember(appContent) {
        mutableStateOf(appContent?.isForceUpdate ?: false)
    }

    var isBroadcasting by remember { mutableStateOf(false) }
    var broadcastStatusMsg by remember { mutableStateOf<String?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val isDownloading = viewModel.isDownloadingUpdate.value
    val downloadProgress = viewModel.updateDownloadProgress.value
    val downloadError: String? = viewModel.updateErrorMessage.value

    val currentVersionName = BuildConfig.VERSION_NAME
    val currentVersionCode = BuildConfig.VERSION_CODE

    val lastBroadcastTime = remember(appContent?.updateBroadcastTimestamp) {
        val ts = appContent?.updateBroadcastTimestamp ?: 0L
        if (ts > 0L) {
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            sdf.format(Date(ts))
        } else {
            "Belum pernah disiarkan"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // HEADER CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MercuryRed),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Pusat Pembaruan Aplikasi (OTA)",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Kirim notifikasi & update langsung ke pelanggan tanpa copot pasang",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // STATUS SUMMARY CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Status Versi Saat Ini",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Versi APK Terpasang", fontSize = 11.sp, color = Color.Gray)
                            Text("v$currentVersionName (Build $currentVersionCode)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MercuryRed)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Versi Terakhir Disiarkan", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                "v${appContent?.latestVersionName ?: currentVersionName} (Build ${appContent?.latestVersionCode ?: currentVersionCode})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = Color(0xFFF0F0F0))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Terakhir Disiarkan:", fontSize = 11.sp, color = Color.Gray)
                        Text(lastBroadcastTime, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextDark)
                    }
                }
            }
        }

        // FORM CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Formulir Siaran Pembaruan Aplikasi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Isi detail rilis baru di bawah ini. Ketika tombol 'Siarkan' ditekan, seluruh pelanggan akan menerima notifikasi push dan popup update otomatis.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Version Inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = targetVersionName,
                            onValueChange = { targetVersionName = it },
                            label = { Text("Versi Rilis (misal: 1.2)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_update_version_name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MercuryRed,
                                focusedLabelColor = MercuryRed
                            )
                        )
                        OutlinedTextField(
                            value = targetVersionCode,
                            onValueChange = { if (it.all { char -> char.isDigit() }) targetVersionCode = it },
                            label = { Text("Build Code (misal: 3)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_update_version_code_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MercuryRed,
                                focusedLabelColor = MercuryRed
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Download URL
                    OutlinedTextField(
                        value = downloadUrl,
                        onValueChange = { downloadUrl = it },
                        label = { Text("Tautan Unduhan APK Langsung (Direct Link URL)") },
                        placeholder = { Text("https://example.com/kimia_makmur_jaya_v1.2.apk") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_update_apk_url_input"),
                        trailingIcon = {
                            if (downloadUrl.isNotEmpty()) {
                                IconButton(onClick = { downloadUrl = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Hapus Tautan", tint = Color.Gray)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MercuryRed,
                            focusedLabelColor = MercuryRed
                        )
                    )

                    // Quick URL Presets
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "💡 Contoh Tautan APK:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1565C0)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = {
                                downloadUrl = "https://raw.githubusercontent.com/dianmerkuri/mercury-releases/main/mercury_shop_latest.apk"
                            },
                            label = { Text("GitHub Releases", fontSize = 10.sp) }
                        )
                        AssistChip(
                            onClick = {
                                downloadUrl = "https://storage.googleapis.com/mercury-shop-builds/mercury_shop_update.apk"
                            },
                            label = { Text("Cloud Storage", fontSize = 10.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Changelog
                    OutlinedTextField(
                        value = changelog,
                        onValueChange = { changelog = it },
                        label = { Text("Catatan Perubahan (Changelog)") },
                        minLines = 4,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_update_changelog_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MercuryRed,
                            focusedLabelColor = MercuryRed
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Force Update Switch
                    Surface(
                        color = if (isForceUpdate) Color(0xFFFFEBEE) else Color(0xFFF5F5F5),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Wajibkan Pembaruan (Force Update)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isForceUpdate) MercuryRed else TextDark
                                )
                                Text(
                                    text = if (isForceUpdate)
                                        "Pelanggan tidak bisa menutup dialog sampai aplikasi diperbarui."
                                    else
                                        "Pelanggan dapat memilih 'Nanti Saja' jika belum ingin update.",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                            Switch(
                                checked = isForceUpdate,
                                onCheckedChange = { isForceUpdate = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MercuryRed
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Broadcast button
                    Button(
                        onClick = { showConfirmDialog = true },
                        enabled = !isBroadcasting && targetVersionName.isNotBlank() && targetVersionCode.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MercuryRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_broadcast_update_button")
                    ) {
                        if (isBroadcasting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Menyiarkan ke seluruh member...", color = Color.White, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SIARKAN PEMBARUAN KE SEMUA PELANGGAN",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }

                    broadcastStatusMsg?.let { status ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(status, fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }

        // OTA TEST / SIMULATOR CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBE7)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFFDCEDC8)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, tint = Color(0xFF33691E))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Uji Coba Pengunduhan & Instalasi In-App",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF33691E)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Fitur ini membuktikan bahwa pelanggan dapat mengunduh dan memasang APK langsung tanpa perlu mencopot (uninstall) aplikasi sebelumnya.",
                        fontSize = 11.sp,
                        color = Color(0xFF558B2F),
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isDownloading) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Mengunduh APK pembaruan...", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextDark)
                                Text("${(downloadProgress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MercuryRed)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { downloadProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MercuryRed,
                                trackColor = Color(0xFFE0E0E0)
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                val urlToUse = downloadUrl.ifBlank {
                                    // Default fallback dummy or test package
                                    "https://raw.githubusercontent.com/dianmerkuri/mercury-releases/main/mercury_shop_latest.apk"
                                }
                                viewModel.startInAppUpdate(context, urlToUse, targetVersionName)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, Color(0xFF558B2F)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("admin_test_ota_download_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF33691E))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "UJI COBA UNDUH & PASANG SEKARANG",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF33691E),
                                fontSize = 12.sp
                            )
                        }
                    }

                    downloadError?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠ $err",
                            color = Color.Red,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

    // CONFIRMATION DIALOG FOR BROADCAST
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MercuryRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Konfirmasi Siaran Pembaruan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Apakah Anda yakin ingin menyiarkan pembaruan aplikasi versi v$targetVersionName ke SEMUA member?",
                        fontSize = 13.sp,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("• Versi: v$targetVersionName (Build $targetVersionCode)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("• Wajib Update: ${if (isForceUpdate) "YA (Force)" else "TIDAK (Opsional)"}", fontSize = 11.sp)
                            Text("• Tautan APK: ${downloadUrl.ifBlank { "(Default server)" }}", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Notifikasi push (FCM) dan in-app alert akan segera dikirimkan.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        isBroadcasting = true
                        val vCode = targetVersionCode.toIntOrNull() ?: (currentVersionCode + 1)
                        viewModel.broadcastAppUpdateAdmin(
                            versionCode = vCode,
                            versionName = targetVersionName,
                            changelog = changelog,
                            downloadUrl = downloadUrl,
                            isForce = isForceUpdate
                        ) { result ->
                            isBroadcasting = false
                            broadcastStatusMsg = result
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MercuryRed)
                ) {
                    Text("YA, SIARKAN SEKARANG", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Batal", color = Color.Gray)
                }
            }
        )
    }
}

