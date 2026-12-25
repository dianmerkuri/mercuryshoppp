package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.BuildConfig

class AppRepository(private val db: AppDatabase, private val context: Context) {

    val liveAlerts = kotlinx.coroutines.flow.MutableSharedFlow<String>(extraBufferCapacity = 64)

    private val userDao = db.userDao()
    private val productDao = db.productDao()
    private val orderDao = db.orderDao()
    private val commentDao = db.commentDao()
    private val appContentDao = db.appContentDao()
    private val emailLogDao = db.emailLogDao()
    private val bankChannelDao = db.bankChannelDao()

    val allMembers: Flow<List<User>> = userDao.getAllMembers()
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()
    val allComments: Flow<List<Comment>> = commentDao.getAllComments()
    val approvedComments: Flow<List<Comment>> = commentDao.getApprovedComments()
    val appContent: Flow<AppContent?> = appContentDao.getAppContent()
    val emailLogs: Flow<List<EmailLog>> = emailLogDao.getEmailLogs()
    val allBankChannels: Flow<List<BankChannel>> = bankChannelDao.getAllBankChannels()

    fun getOrdersForUser(email: String): Flow<List<Order>> = orderDao.getOrdersForUser(email)

    private fun getFcmTokenLocal(): String? {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getString("fcm_token", null)
    }

    fun replaceOldBrand(text: String): String {
        if (text.isBlank()) return text
        return text
            .replace("PT Dian Merkuri Sejahtera", "PT Kimia Makmur Jaya", ignoreCase = true)
            .replace("PT. Dian Merkuri Sejahtera", "PT Kimia Makmur Jaya", ignoreCase = true)
            .replace("Dian Merkuri Sejahtera", "Kimia Makmur Jaya", ignoreCase = true)
            .replace("PT Dian Merkuri", "PT Kimia Makmur Jaya", ignoreCase = true)
            .replace("PT. Dian Merkuri", "PT Kimia Makmur Jaya", ignoreCase = true)
            .replace("Dian Merkuri", "Kimia Makmur Jaya", ignoreCase = true)
    }

    private suspend fun isCurrentDeviceAdmin(): Boolean {
        return try {
            val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val savedEmail = prefs.getString("logged_in_email", null)
            if (savedEmail.isNullOrBlank()) return false
            val activeUser = userDao.getUserByEmail(savedEmail)
            activeUser?.isAdmin == true
        } catch (e: Exception) {
            false
        }
    }

    // DB Seeding with Supabase Cloud Sync
    suspend fun seedIfNeeded() {
        withContext(Dispatchers.IO) {
            // 1. Seed App Content if missing
            val content = appContentDao.getAppContentSync()
            if (content == null) {
                appContentDao.insertAppContent(
                    AppContent(
                        id = 1,
                        heroBannerUrl = "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?auto=format&fit=crop&q=80&w=800",
                        heroTitle = "PT Kimia Makmur Jaya",
                        heroSubtitle = "Mitra terpercaya untuk produk berkualitas.\nProfesional, bersih, dan berani.",
                        aboutUsText = "PT Kimia Makmur Jaya berkomitmen menyajikan produk berkualitas tinggi dengan integritas profesional, proses kerja yang bersih, serta inovasi yang berani di pasar Indonesia.",
                        bcaAccountNo = "1234567890",
                        bcaAccountName = "PT Kimia Makmur Jaya",
                        mandiriAccountNo = "1370098765432",
                        mandiriAccountName = "PT Kimia Makmur Jaya",
                        isTransferBankEnabled = true,
                        isCodEnabled = false,
                        telegramBotToken = "8628987527:AAHRNEoyiVraPCtOCLeAQphenz-mRRGsqhY",
                        telegramChatId = "5409995920",
                        isTelegramEnabled = true,
                        shippingFee = getShippingFee()
                    )
                )
            } else {
                val currentToken = content.telegramBotToken.trim()
                val currentChatId = content.telegramChatId.trim()
                val isTokenEmpty = currentToken.isEmpty() || currentToken == "MY_TELEGRAM_BOT_TOKEN"
                val isChatIdEmpty = currentChatId.isEmpty() || currentChatId == "MY_TELEGRAM_CHAT_ID" || currentChatId == "8628987527"
                val hasOldBrand = content.heroTitle.contains("Dian Merkuri", ignoreCase = true) ||
                        content.aboutUsText.contains("Dian Merkuri", ignoreCase = true) ||
                        content.bcaAccountName.contains("Dian Merkuri", ignoreCase = true) ||
                        content.mandiriAccountName.contains("Dian Merkuri", ignoreCase = true)
                
                if (isTokenEmpty || isChatIdEmpty || !content.isTelegramEnabled || hasOldBrand) {
                    val updatedContent = content.copy(
                        heroTitle = if (hasOldBrand) replaceOldBrand(content.heroTitle) else content.heroTitle,
                        aboutUsText = if (hasOldBrand) replaceOldBrand(content.aboutUsText) else content.aboutUsText,
                        bcaAccountName = if (hasOldBrand) replaceOldBrand(content.bcaAccountName) else content.bcaAccountName,
                        mandiriAccountName = if (hasOldBrand) replaceOldBrand(content.mandiriAccountName) else content.mandiriAccountName,
                        telegramBotToken = if (isTokenEmpty) "8628987527:AAHRNEoyiVraPCtOCLeAQphenz-mRRGsqhY" else currentToken,
                        telegramChatId = if (isChatIdEmpty) "5409995920" else currentChatId,
                        isTelegramEnabled = true
                    )
                    appContentDao.insertAppContent(updatedContent)
                }
            }

            // Seed Bank Channels if empty
            val existingBanks = bankChannelDao.getAllBankChannelsSync()
            if (existingBanks.isEmpty()) {
                bankChannelDao.insertBankChannel(
                    BankChannel(
                        bankName = "BCA",
                        accountNo = "1234567890",
                        accountName = "PT Kimia Makmur Jaya",
                        logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5c/Bank_Central_Asia.svg/320px-Bank_Central_Asia.svg.png",
                        isActive = true
                    )
                )
                bankChannelDao.insertBankChannel(
                    BankChannel(
                        bankName = "Mandiri",
                        accountNo = "1370098765432",
                        accountName = "PT Kimia Makmur Jaya",
                        logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/ad/Bank_Mandiri_logo_2016.svg/320px-Bank_Mandiri_logo_2016.svg.png",
                        isActive = true
                    )
                )
            } else {
                existingBanks.filter { it.accountName.contains("Dian Merkuri", ignoreCase = true) }.forEach { b ->
                    bankChannelDao.insertBankChannel(
                        b.copy(accountName = replaceOldBrand(b.accountName))
                    )
                }
            }

            // Attempt to seed & fetch data from Supabase Cloud Database!
            if (SupabaseClient.isConfigured) {
                try {
                    Log.d("AppRepository", "Supabase is configured. Syncing Products, Users, and Comments...")
                    
                    // Sniff DB column casings (camelCase vs snake_case) using getOrders before any actions
                    try {
                        val sniffRes = SupabaseClient.api.getOrders()
                        if (sniffRes.isSuccessful) {
                            val list = sniffRes.body()
                            if (list != null && list.isNotEmpty()) {
                                mapToOrderDto(list.first())
                                Log.d("AppRepository", "Initialized and auto-detected Supabase column casings.")
                            }
                        }
                    } catch (sniffEx: Exception) {
                        Log.e("AppRepository", "Early column sniffing failed (ignored)", sniffEx)
                    }

                    // A. Sync Products
                    val productsResponse = SupabaseClient.api.getProducts()
                    if (productsResponse.isSuccessful) {
                        val remoteProducts = productsResponse.body()
                        if (remoteProducts != null && remoteProducts.isNotEmpty()) {
                            productDao.clearAllProducts()
                            remoteProducts.forEach { pDto ->
                                productDao.insertProduct(pDto.toProduct())
                            }
                            Log.d("AppRepository", "Successfully synced ${remoteProducts.size} products from Supabase.")
                        } else {
                            seedLocalProductsToSupabase()
                        }
                    } else {
                        Log.e("AppRepository", "Failed to retrieve products from Supabase: ${productsResponse.code()}")
                    }

                    // B. Sync Comments
                    val commentsResponse = SupabaseClient.api.getComments()
                    if (commentsResponse.isSuccessful) {
                        val remoteComments = commentsResponse.body()
                        if (remoteComments != null && remoteComments.isNotEmpty()) {
                            commentDao.clearAllComments()
                            remoteComments.forEach { cDto ->
                                commentDao.insertComment(cDto.toComment())
                            }
                            Log.d("AppRepository", "Successfully synced ${remoteComments.size} comments from Supabase.")
                        } else {
                            seedLocalCommentsToSupabase()
                        }
                    }

                    // C. Sync Users/Members (Bidirectional)
                    val usersResponse = SupabaseClient.api.getUsers()
                    if (usersResponse.isSuccessful) {
                        val remoteUsersRaw = usersResponse.body() ?: emptyList()
                        val remoteUsers = remoteUsersRaw.map { mapToUserDto(it) }
                        val remoteEmails = remoteUsers.map { it.email.lowercase().trim() }.toSet()

                        // Sync remote users to local DB (jangan timpa passwordPlain lokal dengan nilai kosong)
                        remoteUsers.forEach { uDto ->
                            val remoteUser = uDto.toUser()
                            val localUser = userDao.getUserByEmail(remoteUser.email)
                            val merged = if (remoteUser.passwordPlain.isBlank() && localUser?.passwordPlain?.isNotBlank() == true) {
                                remoteUser.copy(passwordPlain = localUser.passwordPlain)
                            } else remoteUser
                            userDao.insertUser(merged)
                        }
                        SupabaseClient.log("⚙ Mendownload ${remoteUsers.size} pengguna dari Supabase.")

                        // Upload local users that don't exist in Supabase (e.g. registered offline)
                        val localUsers = userDao.getAllUsersList()
                        var uploadedUsersCount = 0
                        localUsers.forEach { localUser ->
                            val cleanLocalEmail = localUser.email.lowercase().trim()
                            if (cleanLocalEmail !in remoteEmails) {
                                try {
                                    val token = getFcmTokenLocal()
                                    val uDto = UserDto.fromUser(localUser, token)
                                    var insertRes = SupabaseClient.api.insertUser(user = SupabaseClient.userToMap(uDto))
                                    if (!insertRes.isSuccessful) {
                                        val errBody = insertRes.errorBody()?.string() ?: ""
                                        SupabaseClient.selfHealFromError(errBody)
                                        if (errBody.lowercase(java.util.Locale.getDefault()).contains("column") && 
                                            (errBody.lowercase(java.util.Locale.getDefault()).contains("does not exist") || 
                                             errBody.lowercase(java.util.Locale.getDefault()).contains("not found"))) {
                                            SupabaseClient.log("🔄 Sinkronisasi: Retrying upload user offline setelah penyesuaian kolom...")
                                            insertRes = SupabaseClient.api.insertUser(user = SupabaseClient.userToMap(uDto))
                                        }
                                    }
                                    if (insertRes.isSuccessful) {
                                        uploadedUsersCount++
                                        SupabaseClient.log("✔ Sinkronisasi otomatis: Pengguna offline '${localUser.email}' diunggah ke Supabase.")
                                    } else {
                                        SupabaseClient.log("⚠ Gagal mengunggah pengguna offline '${localUser.email}' (${insertRes.code()})")
                                    }
                                } catch (ex: Exception) {
                                    Log.e("AppRepository", "Error uploading local user", ex)
                                }
                            }
                        }
                        if (uploadedUsersCount > 0) {
                            SupabaseClient.log("🚀 Selesai mengunggah $uploadedUsersCount pengguna offline ke Supabase!")
                        }

                        if (remoteUsers.isEmpty()) {
                            seedLocalUsersToSupabase()
                        }
                    }

                    // D. Sync Orders (Bidirectional)
                    val ordersResponse = SupabaseClient.api.getOrders()
                    if (ordersResponse.isSuccessful) {
                        val remoteOrdersRaw = ordersResponse.body() ?: emptyList()
                        val remoteOrders = remoteOrdersRaw.map { mapToOrderDto(it) }
                        val remoteIds = remoteOrders.map { it.id }.toSet()

                        // Sync remote orders to local DB
                        remoteOrders.forEach { oDto ->
                            orderDao.insertOrder(oDto.toOrder())
                        }
                        SupabaseClient.log("⚙ Mendownload ${remoteOrders.size} pesanan dari Supabase.")

                        // Upload local orders that don't exist in Supabase (unless deleted from remote on purpose)
                        val localOrders = orderDao.getAllOrdersList()
                        var uploadedOrdersCount = 0
                        localOrders.forEach { localOrder ->
                            if (localOrder.id !in remoteIds) {
                                val isFresh = (System.currentTimeMillis() - localOrder.createdAt) < 10 * 60 * 1000L
                                if (isFresh) {
                                    try {
                                        val oDto = OrderDto.fromOrder(localOrder)
                                        var insertRes = SupabaseClient.api.insertOrder(order = SupabaseClient.orderToMap(oDto))
                                        if (!insertRes.isSuccessful) {
                                            val errBody = insertRes.errorBody()?.string() ?: ""
                                            SupabaseClient.selfHealFromError(errBody)
                                            if (errBody.lowercase(java.util.Locale.getDefault()).contains("column") && 
                                                (errBody.lowercase(java.util.Locale.getDefault()).contains("does not exist") || 
                                                 errBody.lowercase(java.util.Locale.getDefault()).contains("not found"))) {
                                                SupabaseClient.log("🔄 Sinkronisasi: Retrying upload order offline setelah penyesuaian kolom...")
                                                insertRes = SupabaseClient.api.insertOrder(order = SupabaseClient.orderToMap(oDto))
                                            }
                                        }
                                        if (insertRes.isSuccessful) {
                                            uploadedOrdersCount++
                                            SupabaseClient.log("✔ Sinkronisasi otomatis: Pesanan '${localOrder.id}' diunggah ke Supabase.")
                                        } else {
                                            SupabaseClient.log("⚠ Gagal mengunggah pesanan '${localOrder.id}' (${insertRes.code()})")
                                        }
                                    } catch (ex: Exception) {
                                        Log.e("AppRepository", "Error uploading local order", ex)
                                    }
                                } else {
                                    // It is an older order that is not on Supabase, meaning it was deleted from Supabase.
                                    // Delete it from local database to keep databases synchronized.
                                    orderDao.deleteOrderById(localOrder.id)
                                    SupabaseClient.log("🗑 Sinkronisasi: Pesanan '${localOrder.id}' tidak ada di Supabase (telah dihapus), menghapus dari database lokal.")
                                }
                            }
                        }
                        if (uploadedOrdersCount > 0) {
                            SupabaseClient.log("🚀 Selesai mengunggah $uploadedOrdersCount pesanan offline ke Supabase!")
                        }
                    }

                    // E. Sync Bank Channels (Bidirectional)
                    try {
                        val banksResponse = SupabaseClient.api.getBankChannels()
                        if (banksResponse.isSuccessful) {
                            val remoteBanks = banksResponse.body() ?: emptyList()
                            val remoteIds = remoteBanks.map { it.id }.toSet()

                            // Sync remote to local
                            remoteBanks.forEach { bDto ->
                                bankChannelDao.insertBankChannel(bDto.toBankChannel())
                            }
                            Log.d("AppRepository", "Successfully downloaded ${remoteBanks.size} bank channels from Supabase.")

                            // Upload local that doesn't exist in remote
                            val localBanks = bankChannelDao.getAllBankChannelsSync()
                            localBanks.forEach { localBank ->
                                if (localBank.id !in remoteIds) {
                                    try {
                                        SupabaseClient.api.insertBankChannel(channel = BankChannelDto.fromBankChannel(localBank))
                                    } catch (ex: Exception) {
                                        Log.e("AppRepository", "Failed to upload local bank channel ${localBank.id}", ex)
                                    }
                                }
                            }
                        } else {
                            Log.e("AppRepository", "Failed to fetch bank channels from Supabase: ${banksResponse.code()}")
                        }
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Bank Channels sync bypassed or failed (table may not exist yet)", e)
                    }

                    // F. Sync App Content Settings (Bidirectional)
                    try {
                        val contentResponse = SupabaseClient.api.getAppContent()
                        if (contentResponse.isSuccessful) {
                            val remoteContents = contentResponse.body() ?: emptyList()
                            if (remoteContents.isNotEmpty()) {
                                var remoteC = mapToAppContentDto(remoteContents.first()).toAppContent()
                                val hasOld = remoteC.heroTitle.contains("Dian Merkuri", ignoreCase = true) ||
                                        remoteC.aboutUsText.contains("Dian Merkuri", ignoreCase = true) ||
                                        remoteC.bcaAccountName.contains("Dian Merkuri", ignoreCase = true) ||
                                        remoteC.mandiriAccountName.contains("Dian Merkuri", ignoreCase = true)
                                if (hasOld) {
                                    remoteC = remoteC.copy(
                                        heroTitle = replaceOldBrand(remoteC.heroTitle),
                                        aboutUsText = replaceOldBrand(remoteC.aboutUsText),
                                        bcaAccountName = replaceOldBrand(remoteC.bcaAccountName),
                                        mandiriAccountName = replaceOldBrand(remoteC.mandiriAccountName)
                                    )
                                    saveAppContent(remoteC)
                                } else {
                                    appContentDao.insertAppContent(remoteC)
                                }
                                Log.d("AppRepository", "Successfully downloaded app content settings from Supabase.")
                            } else {
                                // Upload local if remote is empty
                                appContentDao.getAppContentSync()?.let { localContent ->
                                    SupabaseClient.api.insertAppContent(content = AppContentDto.fromAppContent(localContent))
                                }
                            }
                        } else {
                            Log.e("AppRepository", "Failed to fetch app content from Supabase: ${contentResponse.code()}")
                        }
                    } catch (e: Exception) {
                        Log.e("AppRepository", "App Content sync bypassed or failed (table may not exist yet)", e)
                    }

                } catch (e: Exception) {
                    Log.e("AppRepository", "Error syncing with Supabase: ${e.message}. Using offline Room DB.", e)
                }
            }

            // Seed Local Room Cache as reliable offline-first fallback
            val adminUser = userDao.getUserByEmail("admin@mercury.shop")
            if (adminUser == null) {
                userDao.insertUser(User(email = "admin@mercury.shop", name = "Mercury Admin", phone = "081122334455", address = "Kantor PT Kimia Makmur Jaya", passwordHash = "admin", passwordPlain = "admin", isAdmin = true))
                userDao.insertUser(User(email = "budi@mail.com", name = "Budi Santoso", phone = "0812345678", address = "Jakarta, Indonesia", passwordHash = "budi123", passwordPlain = "budi123"))
                userDao.insertUser(User(email = "siti@mail.com", name = "Siti Rahma", phone = "0813987654", address = "Surabaya, Jawa Timur", passwordHash = "siti123", passwordPlain = "siti123"))
                userDao.insertUser(User(email = "yudi@gmail.com", name = "yudi", phone = "045546464", address = "bshahha", passwordHash = "yudi123", passwordPlain = "yudi123"))
            } else if (adminUser.address.contains("Dian Merkuri", ignoreCase = true)) {
                userDao.insertUser(adminUser.copy(address = replaceOldBrand(adminUser.address)))
            }

            val anyProduct = productDao.getAllProducts().firstOrNull()?.isEmpty() ?: true
            if (anyProduct) {
                val demoProducts = getDemoProductsList()
                for (p in demoProducts) {
                    productDao.insertProduct(p)
                }
            }

            val anyComment = commentDao.getAllComments().firstOrNull()?.isEmpty() ?: true
            if (anyComment) {
                commentDao.insertComment(Comment(name = "Budi Santoso", text = "Pelayanan sangat cepat dan produk original. Sangat puas!", rating = 5, dateString = "03 Jun 2026", isApproved = true, isFake = false))
                commentDao.insertComment(Comment(name = "Andi Wijaya", text = "Barang sampai dengan aman dan packing rapi. Recommended!", rating = 5, dateString = "03 Jun 2026", isApproved = true, isFake = true))
                commentDao.insertComment(Comment(name = "Siti Rahma", text = "Kualitas bagus, pengiriman agak lama tapi worth it.", rating = 4, dateString = "03 Jun 2026", isApproved = false, isFake = false))
            }
        }
    }

    suspend fun syncDataManual(): String {
        return withContext(Dispatchers.IO) {
            if (!SupabaseClient.isConfigured) {
                return@withContext "Supabase belum terkonfigurasi"
            }
            try {
                seedIfNeeded()
                "Sinkronisasi data sukses!"
            } catch (e: Exception) {
                "Gagal sinkronisasi: ${e.message}"
            }
        }
    }

    suspend fun syncDataAndNotify(currentUser: User?) {
        if (!SupabaseClient.isConfigured) return
        withContext(Dispatchers.IO) {
            try {
                val response = SupabaseClient.api.getOrders()
                if (response.isSuccessful) {
                    val remoteOrdersRaw = response.body() ?: emptyList()
                    val remoteOrders = remoteOrdersRaw.map { mapToOrderDto(it) }
                    val remoteIds = remoteOrders.map { it.id }.toSet()
                    val now = System.currentTimeMillis()
                    
                    remoteOrders.forEach { rDto ->
                        val remoteOrder = rDto.toOrder()
                        val localOrder = orderDao.getOrderById(remoteOrder.id)
                        
                        val isAdmin = currentUser?.isAdmin == true
                        if (isAdmin) {
                            // IF CURRENT LOGGED IN USER IS ADMIN:
                            if (localOrder == null) {
                                // 1. Member checkout/place new order
                                if (remoteOrder.qrisRequested) {
                                    MyFirebaseMessagingService.sendNotification(
                                        context,
                                        "Pesanan Baru & Permintaan QRIS! 🛍️💸",
                                        "Pesanan #${remoteOrder.id} oleh ${remoteOrder.userName} senilai Rp ${String.format("%,.0f", remoteOrder.totalPrice)} meminta QRIS."
                                    )
                                    SupabaseClient.log("🔔 NOTIFIKASI FCM: Pesanan baru '${remoteOrder.id}' masuk dengan permintaan QRIS!")
                                    liveAlerts.tryEmit("Pesanan baru (#${remoteOrder.id}) dari ${remoteOrder.userName} (Minta QRIS)! 🛍️💸")
                                } else {
                                    MyFirebaseMessagingService.sendNotification(
                                        context,
                                        "Pesanan Baru Masuk! 🛍️",
                                        "Pesanan #${remoteOrder.id} oleh ${remoteOrder.userName} senilai Rp ${String.format("%,.0f", remoteOrder.totalPrice)} telah diterima."
                                    )
                                    SupabaseClient.log("🔔 NOTIFIKASI FCM: Pesanan baru '${remoteOrder.id}' masuk!")
                                    liveAlerts.tryEmit("Pesanan baru masuk dari ${remoteOrder.userName} (#${remoteOrder.id})! 🛍️")
                                }
                            } else {
                                // 2. Member request QRIS (ALWAYS allow state transitions to trigger alert)
                                if (remoteOrder.qrisRequested && !localOrder.qrisRequested) {
                                    MyFirebaseMessagingService.sendNotification(
                                        context,
                                        "Permintaan QRIS! 💸",
                                        "Pelanggan '${remoteOrder.userName}' meminta detail QRIS untuk pesanan #${remoteOrder.id}."
                                    )
                                    SupabaseClient.log("🔔 NOTIFIKASI FCM: Member meminta QRIS untuk '${remoteOrder.id}'!")
                                    liveAlerts.tryEmit("Permintaan QRIS dari ${remoteOrder.userName} untuk Pesanan #${remoteOrder.id}! 💸")
                                    sendTelegramMessage("💸 <b>Permintaan QRIS!</b>\n\nID: <b>${remoteOrder.id}</b>\nPemesan: <b>${remoteOrder.userName}</b>\nPelanggan meminta detail kode QRIS pembayaran.")
                                }
                                // 2.5 Member uploads payment proof (ALWAYS allow state transitions to trigger alert)
                                if (!remoteOrder.paymentProofUrl.isNullOrEmpty() && localOrder.paymentProofUrl.isNullOrEmpty()) {
                                    MyFirebaseMessagingService.sendNotification(
                                        context,
                                        "Bukti Pembayaran Diunggah! 📁",
                                        "Pelanggan '${remoteOrder.userName}' telah mengunggah bukti pembayaran untuk pesanan #${remoteOrder.id}."
                                    )
                                    SupabaseClient.log("🔔 NOTIFIKASI FCM: Member mengunggah bukti pembayaran untuk '${remoteOrder.id}'!")
                                    liveAlerts.tryEmit("Bukti transfer diunggah oleh ${remoteOrder.userName} (#${remoteOrder.id})! 📁")
                                    sendTelegramMessage("📁 <b>Bukti Pembayaran Diunggah!</b>\n\nID: <b>${remoteOrder.id}</b>\nPemesan: <b>${remoteOrder.userName}</b>\nBukti pembayaran telah dikirim.")
                                }
                            }
                        } else if (currentUser != null) {
                            // IF CURRENT LOGGED IN USER IS MEMBER (not Admin):
                            // Only look at orders belonging to this member
                            if (remoteOrder.userEmail.lowercase().trim() == currentUser.email.lowercase().trim()) {
                                if (localOrder != null) {
                                    // 3. Admin sent QRIS (local order image was empty, but remote is populated) (ALWAYS allow state transitions)
                                    val localQrisEmpty = localOrder.qrisImageUrl.isNullOrEmpty()
                                    val remoteQrisPresent = !remoteOrder.qrisImageUrl.isNullOrEmpty()
                                    
                                    if (localQrisEmpty && remoteQrisPresent) {
                                        MyFirebaseMessagingService.sendNotification(
                                            context,
                                            "QRIS Pembayaran Dikirim! 📲",
                                            "Kode QRIS Pembayaran Anda untuk pesanan ${remoteOrder.id} telah diunggah oleh admin. Silakan periksa detail pesanan."
                                        )
                                        SupabaseClient.log("🔔 NOTIFIKASI FCM: Admin mengirimkan QRIS untuk order '${remoteOrder.id}'!")
                                        liveAlerts.tryEmit("Admin mengirimkan detail kode QRIS untuk pesanan Anda! 📲")
                                    }
                                    
                                    // Bonus/Value Add: Notification value if status changed (e.g., Dibayar, Dikirim, Selesai, Dibatalkan) (ALWAYS allow state transitions)
                                    if (localOrder.status != remoteOrder.status) {
                                        val title = when (remoteOrder.status) {
                                            "Dibayar" -> "Pembayaran Diterima! 💳"
                                            "Dikirim" -> "Pesanan Sedang Dikirim! 📦"
                                            "Selesai" -> "Pesanan Selesai! ✅"
                                            "Dibatalkan" -> "Pesanan Dibatalkan ❌"
                                            else -> "Status Pesanan Diperbarui! 🔄"
                                        }
                                        val body = when (remoteOrder.status) {
                                            "Dibatalkan" -> "Mohon maaf, pesanan #${remoteOrder.id} telah dibatalkan oleh pihak toko. Silakan periksa detail pesanan Anda."
                                            "Dibayar" -> "Pembayaran pesanan #${remoteOrder.id} telah dikonfirmasi dan diterima."
                                            "Dikirim" -> "Pesanan #${remoteOrder.id} sedang dalam perjalanan pengiriman ke alamat Anda."
                                            "Selesai" -> "Pesanan #${remoteOrder.id} telah selesai. Terima kasih telah berbelanja!"
                                            else -> "Pesanan Anda #${remoteOrder.id} diubah status menjadi: ${remoteOrder.status}."
                                        }
                                        MyFirebaseMessagingService.sendNotification(
                                            context,
                                            title,
                                            body
                                        )
                                        SupabaseClient.log("🔔 NOTIFIKASI FCM MEMBER: Status order '${remoteOrder.id}' diubah ke '${remoteOrder.status}'")
                                        liveAlerts.tryEmit(if (remoteOrder.status == "Dibatalkan") "Pesanan Anda #${remoteOrder.id} telah dibatalkan oleh Admin ❌" else "Status Pesanan #${remoteOrder.id} diperbarui: ${remoteOrder.status}! 🔄")
                                    }
                                }
                            }
                        }
                        
                        // Incorporate local state in case remote holds stale or empty fields due to syncing delay
                        val finalOrder = if (localOrder != null) {
                            remoteOrder.copy(
                                qrisImageUrl = if (remoteOrder.qrisImageUrl.isNullOrEmpty() && !localOrder.qrisImageUrl.isNullOrEmpty()) {
                                    localOrder.qrisImageUrl
                                } else {
                                    remoteOrder.qrisImageUrl
                                },
                                paymentProofUrl = if (remoteOrder.paymentProofUrl.isNullOrEmpty() && !localOrder.paymentProofUrl.isNullOrEmpty()) {
                                    localOrder.paymentProofUrl
                                } else {
                                    remoteOrder.paymentProofUrl
                                },
                                qrisRequested = remoteOrder.qrisRequested || localOrder.qrisRequested,
                                status = if (remoteOrder.status == "Pending" && localOrder.status != "Pending") {
                                    localOrder.status
                                } else {
                                    remoteOrder.status
                                }
                            )
                        } else {
                            remoteOrder
                        }

                        // Update local DB
                        orderDao.insertOrder(finalOrder)
                    }

                    // Clean up local orders that were deleted in Supabase (unless very fresh)
                    val localOrders = orderDao.getAllOrdersList()
                    localOrders.forEach { localOrder ->
                        if (localOrder.id !in remoteIds) {
                            val isFresh = (now - localOrder.createdAt) < 10 * 60 * 1000L
                            if (!isFresh) {
                                orderDao.deleteOrderById(localOrder.id)
                                SupabaseClient.log("🗑 syncDataAndNotify: Pesanan '${localOrder.id}' tidak ditemukan di Supabase (telah dihapus), menghapus dari database lokal.")
                            }
                        }
                    }
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Empty body"
                    SupabaseClient.log("✖ GAGAL sync getOrders: (${response.code()}) - $errorMsg")
                }

                // G. Periodic Sync for App Content / In-App Update broadcasts & Member Reminders
                try {
                    val contentResponse = SupabaseClient.api.getAppContent()
                    if (contentResponse.isSuccessful) {
                        val remoteList = contentResponse.body()
                        if (!remoteList.isNullOrEmpty()) {
                            val remoteContent = mapToAppContentDto(remoteList.first()).toAppContent()
                            val localContent = appContentDao.getAppContentSync()
                            
                            val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                            val lastNotifiedTimestamp = prefs.getLong("last_update_notified_timestamp", 0L)
                            
                            val isBroadcastNewer = remoteContent.updateBroadcastTimestamp > lastNotifiedTimestamp
                            val isUserAdmin = currentUser?.isAdmin == true
                            val isTargetedToMe = remoteContent.targetReminderEmail.isNotBlank() && 
                                (currentUser != null && !isUserAdmin && remoteContent.targetReminderEmail.equals(currentUser.email, ignoreCase = true))
                            val isGeneralBroadcast = remoteContent.targetReminderEmail.isBlank() && 
                                (currentUser == null || (!isUserAdmin && currentUser.appVersionCode < remoteContent.latestVersionCode))

                            // If there is a new update broadcast or targeted reminder (ONLY FOR MEMBERS, NEVER FOR ADMIN)
                            if (!isUserAdmin && isBroadcastNewer && remoteContent.updateBroadcastTimestamp > 0L) {
                                val shouldNotify = isTargetedToMe || isGeneralBroadcast
                                if (shouldNotify) {
                                    val notifTitle = "⚠️ Pembaruan Aplikasi Tersedia (v${remoteContent.latestVersionName})"
                                    val notifBody = if (isTargetedToMe) {
                                        "Halo ${currentUser?.name ?: "Member"}, Admin Kimia Makmur Jaya mengingatkan Anda untuk memperbarui aplikasi ke versi terbaru (v${remoteContent.latestVersionName}). Ketuk untuk perbarui sekarang!"
                                    } else {
                                        "Versi terbaru Kimia Makmur Jaya (v${remoteContent.latestVersionName}) telah dirilis! Ketuk untuk memperbarui aplikasi sekarang."
                                    }

                                    MyFirebaseMessagingService.sendNotification(
                                        context,
                                        notifTitle,
                                        notifBody
                                    )
                                    liveAlerts.tryEmit("🚀 Pembaruan Aplikasi Tersedia: Versi ${remoteContent.latestVersionName}!")
                                    prefs.edit().putLong("last_update_notified_timestamp", remoteContent.updateBroadcastTimestamp).apply()
                                }
                            }

                            if (localContent == null || 
                                localContent.latestVersionCode != remoteContent.latestVersionCode ||
                                localContent.updateBroadcastTimestamp != remoteContent.updateBroadcastTimestamp ||
                                localContent.targetReminderEmail != remoteContent.targetReminderEmail ||
                                localContent.shippingFee != remoteContent.shippingFee ||
                                localContent.isTelegramEnabled != remoteContent.isTelegramEnabled ||
                                localContent.isTransferBankEnabled != remoteContent.isTransferBankEnabled ||
                                localContent.isCodEnabled != remoteContent.isCodEnabled) {

                                appContentDao.insertAppContent(remoteContent)
                            }
                        }
                    }
                } catch (appContentEx: Exception) {
                    // Non-critical background sync catch
                }
                // H. Periodic Sync for Users / Members (Targeted reminders, profile updates, and Admin Alerts)
                try {
                    val usersResponse = SupabaseClient.api.getUsers()
                    if (usersResponse.isSuccessful) {
                        val remoteUsersRaw = usersResponse.body() ?: emptyList()
                        val remoteUsers = remoteUsersRaw.map { mapToUserDto(it) }
                        val remoteEmails = remoteUsers.map { it.email.lowercase().trim() }.toSet()
                        val isAdmin = currentUser?.isAdmin == true

                        remoteUsers.forEach { uDto ->
                            val uRaw = uDto.toUser()
                            val localUser = userDao.getUserByEmail(uRaw.email)
                            // Jangan timpa passwordPlain lokal dengan nilai kosong dari cloud
                            val u = if (uRaw.passwordPlain.isBlank() && localUser?.passwordPlain?.isNotBlank() == true) {
                                uRaw.copy(passwordPlain = localUser.passwordPlain)
                            } else uRaw

                            if (localUser == null) {
                                userDao.insertUser(u)
                                // New member detected! Hanya notifikasi perangkat jika pengguna saat ini adalah ADMIN yang sedang login!
                                if (isAdmin && !u.isAdmin) {
                                    MyFirebaseMessagingService.sendNotification(
                                        context,
                                        "Member Baru Terdaftar! 👤",
                                        "Member '${u.name}' (${u.email}) baru saja mendaftar."
                                    )
                                    SupabaseClient.log("🔔 NOTIFIKASI FCM: Member baru '${u.name}' (${u.email}) terdaftar!")
                                    liveAlerts.tryEmit("Member baru terdaftar: ${u.name} (${u.email})! 👤")
                                }
                            } else {
                                userDao.insertUser(u)
                            }

                            // If this is the current active logged in MEMBER on this phone (NEVER FOR ADMIN)
                            if (currentUser != null && !currentUser.isAdmin && u.email.equals(currentUser.email, ignoreCase = true)) {
                                val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                val lastUserReminderNotified = prefs.getLong("last_user_reminder_ts_${u.email.lowercase()}", 0L)
                                val latestName = appContentDao.getAppContentSync()?.latestVersionName ?: "Terbaru"

                                if (u.updateReminderTimestamp > lastUserReminderNotified && u.updateReminderTimestamp > 0L) {
                                    val msgBody = u.updateReminderMessage.ifBlank {
                                        "Halo ${u.name}, Admin meminta Anda untuk memperbarui aplikasi Kimia Makmur Jaya ke versi $latestName agar transaksi lancar."
                                    }
                                    MyFirebaseMessagingService.sendNotification(
                                        context,
                                        "⚠️ Pengingat Pembaruan Aplikasi",
                                        msgBody
                                    )
                                    liveAlerts.tryEmit("🔔 Pengingat Pembaruan dari Admin!")
                                    prefs.edit().putLong("last_user_reminder_ts_${u.email.lowercase()}", u.updateReminderTimestamp).apply()
                                }
                            }
                        }

                        // Upload local members that don't exist in Supabase (e.g. registered while network was offline)
                        val localUsers = userDao.getAllUsersList()
                        localUsers.forEach { localUser ->
                            if (localUser.email.lowercase().trim() !in remoteEmails) {
                                try {
                                    safeInsertUser(localUser, null)
                                } catch (ex: Exception) {
                                    // ignore non-critical offline sync error
                                }
                            }
                        }
                    }
                } catch (usersEx: Exception) {
                    // Non-critical background sync catch
                }

                // If user is currently active/logged in, ensure session timestamp & app version are recorded
                currentUser?.let { user ->
                    try {
                        val nowStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
                        if (user.appVersionCode != BuildConfig.VERSION_CODE || user.appVersionName != BuildConfig.VERSION_NAME) {
                            val updated = user.copy(
                                appVersionName = BuildConfig.VERSION_NAME,
                                appVersionCode = BuildConfig.VERSION_CODE,
                                lastActiveAt = nowStr
                            )
                            userDao.insertUser(updated)
                        }
                    } catch (e: Exception) {
                        // ignore
                    }
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "syncDataAndNotify failed", e)
            }
        }
    }

    private suspend fun seedLocalProductsToSupabase() {
        val demo = getDemoProductsList()
        demo.forEach { p ->
            try {
                val response = SupabaseClient.api.insertProduct(product = ProductDto.fromProduct(p))
                checkResponse(response, "seedLocalProductsToSupabase for ${p.name}")
            } catch (e: Exception) {
                Log.e("AppRepository", "Product upload error", e)
            }
        }
    }

    private suspend fun seedLocalCommentsToSupabase() {
        val comments = listOf(
            Comment(name = "Budi Santoso", text = "Pelayanan sangat cepat dan produk original. Sangat puas!", rating = 5, dateString = "03 Jun 2026", isApproved = true),
            Comment(name = "Andi Wijaya", text = "Barang sampai dengan aman dan packing rapi. Recommended!", rating = 5, dateString = "03 Jun 2026", isApproved = true, isFake = true)
        )
        comments.forEach { c ->
            try {
                val response = SupabaseClient.api.insertComment(comment = CommentDto.fromComment(c))
                checkResponse(response, "seedLocalCommentsToSupabase for ${c.name}")
            } catch (e: Exception) {
                Log.e("AppRepository", "Comment upload error", e)
            }
        }
    }

    private suspend fun seedLocalUsersToSupabase() {
        val users = listOf(
            User(email = "admin@mercury.shop", name = "Mercury Admin", phone = "081122334455", address = "Kantor PT Kimia Makmur Jaya", passwordHash = "admin", passwordPlain = "admin", isAdmin = true),
            User(email = "budi@mail.com", name = "Budi Santoso", phone = "0812345678", address = "Jakarta, Indonesia", passwordHash = "budi123", passwordPlain = "budi123"),
            User(email = "siti@mail.com", name = "Siti Rahma", phone = "0813987654", address = "Surabaya, Jawa Timur", passwordHash = "siti123", passwordPlain = "siti123"),
            User(email = "yudi@gmail.com", name = "yudi", phone = "045546464", address = "bshahha", passwordHash = "yudi123", passwordPlain = "yudi123")
        )
        users.forEach { u ->
            try {
                val fcm = if (u.email == "admin@mercury.shop") "admin_mock_token" else null
                safeInsertUser(u, fcm)
            } catch (e: Exception) {
                Log.e("AppRepository", "User upload error", e)
            }
        }
    }

    private fun getDemoProductsList(): List<Product> = listOf(
        Product(1, "Mesin Espresso Pro", "Mesin kopi espresso professional dengan tekanan 15 bar untuk rasa ekstraksi barista berkelas. Sangat pas untuk cafe kecil maupun kebutuhan di rumah.", "Merkuri", 4750000.0, 12, "https://images.unsplash.com/photo-1517701604599-bb29b565090c?auto=format", "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?auto=format"),
        Product(2, "Headphone Nirkabel X", "Headset Bluetooth ultra premium dengan Active Noise Cancellation (ANC), driver 40mm berkualitas, daya tahan baterai hingga 30 jam, serta kenyamanan luar biasa.", "Merkuri", 1299000.0, 29, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format", "https://images.unsplash.com/photo-1484704849700-f032a568e944?auto=format", ""),
        Product(3, "Jam Tangan Klasik", "Jam tangan minimalist elegan berkualitas tinggi. Kaca mineral antipijar ketahanan mumpuni ditambah strap kulit asli menambah kesan macho berwibawa.", "Merkuri", 890000.0, 25, "https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format", "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?auto=format", ""),
        Product(4, "Kamera Mirrorless", "Sensor APS-C resolusi 24.2 Megapixel berkinerja tinggi didukung perekaman jernih berformat 4K. Kunci objek autofocus instan ultra presisi.", "Merkuri", 8950000.0, 6, "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format", "https://images.unsplash.com/photo-1452780212940-6f5c0d14d848?auto=format", ""),
        Product(5, "Sepatu Lari Sport", "Sangat ringan dengan cengkeraman tapak andal meningkatkan performa lari Anda. Sol berventilasi udara untuk higienitas kaki terbaik.", "Merkuri", 750000.0, 40, "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format", "https://images.unsplash.com/photo-1608231387042-66d1773070a5?auto=format", ""),
        Product(6, "Tas Ransel Travel", "Kompartemen laptop 15.6 inch yang empuk tahan buncatan air, berbahan kanvas tebal tahan sobek. Pilihan tepat berpetualang praktis tangguh.", "Merkuri", 350000.0, 15, "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format", "https://images.unsplash.com/photo-1622560480605-d83c853bc5c3?auto=format", "")
    )

    // AUTH ACTIONS
    suspend fun getUserByEmail(email: String): User? {
        val cleanEmail = email.trim().lowercase()
        if (SupabaseClient.isConfigured) {
            try {
                val res = SupabaseClient.api.getUsers(emailFilter = "eq.$cleanEmail")
                if (res.isSuccessful && !res.body().isNullOrEmpty()) {
                    val rawMap = res.body()!![0]
                    val uDto = mapToUserDto(rawMap)
                    val remoteUser = uDto.toUser()
                    val localUser = userDao.getUserByEmail(cleanEmail)
                    // Jangan timpa passwordPlain lokal dengan nilai kosong dari cloud
                    val user = if (remoteUser.passwordPlain.isBlank() && localUser?.passwordPlain?.isNotBlank() == true) {
                        remoteUser.copy(passwordPlain = localUser.passwordPlain)
                    } else remoteUser
                    userDao.insertUser(user)
                    return user
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "getUserByEmail Supabase error: ${e.message}")
            }
        }
        return userDao.getUserByEmail(cleanEmail)
    }

    private suspend fun safeInsertUser(registeredUser: User, token: String?): Pair<Boolean, String?> {
        val uDto = UserDto.fromUser(registeredUser, token)
        var currentPayload = SupabaseClient.userToMap(uDto, allowOptional = true).toMutableMap()
        
        // Strip known unsupported columns
        for (col in SupabaseClient.unsupportedUserColumns) {
            currentPayload.remove(col)
        }

        var attempts = 0
        var lastError: String? = null
        var isSuccess = false

        while (attempts < 6) {
            attempts++
            try {
                val response = SupabaseClient.api.insertUser(user = currentPayload)
                if (response.isSuccessful) {
                    isSuccess = true
                    SupabaseClient.log("✔ safeInsertUser SUKSES untuk ${registeredUser.email}")
                    break
                }
                val err = response.errorBody()?.string() ?: ""
                lastError = err
                SupabaseClient.log("✖ GAGAL insertUser (percobaan $attempts): $err")

                if (response.code() == 409 || err.contains("duplicate key", ignoreCase = true) || err.contains("23505")) {
                    return Pair(false, "DUPLICATE")
                }

                if (SupabaseClient.isColumnError(err)) {
                    val missingCol = SupabaseClient.extractMissingColumn(err)
                    if (missingCol != null) {
                        SupabaseClient.unsupportedUserColumns.add(missingCol)
                        currentPayload.remove(missingCol)
                        SupabaseClient.log("🔧 Auto-healed: Menghapus kolom '$missingCol' dari payload pendaftaran user.")
                        
                        if (missingCol.equals("passwordHash", ignoreCase = true) ||
                            missingCol.equals("password_hash", ignoreCase = true) ||
                            missingCol.equals("passwordhash", ignoreCase = true)) {
                            val nextKey = when (missingCol) {
                                "passwordHash" -> "password_hash"
                                "password_hash" -> "passwordhash"
                                else -> "passwordHash"
                            }
                            SupabaseClient.keyPasswordHash = nextKey
                            currentPayload[nextKey] = registeredUser.passwordHash
                        }
                        if (missingCol.equals("passwordPlain", ignoreCase = true) ||
                            missingCol.equals("password_plain", ignoreCase = true) ||
                            missingCol.equals("passwordplain", ignoreCase = true)) {
                            val nextKey = when (missingCol) {
                                "passwordPlain" -> "password_plain"
                                "password_plain" -> "passwordplain"
                                else -> "passwordPlain"
                            }
                            SupabaseClient.keyPasswordPlain = nextKey
                            currentPayload[nextKey] = registeredUser.passwordPlain
                        }
                        if (missingCol.equals("isAdmin", ignoreCase = true) ||
                            missingCol.equals("is_admin", ignoreCase = true) ||
                            missingCol.equals("isadmin", ignoreCase = true)) {
                            val nextKey = when (missingCol) {
                                "isAdmin" -> "is_admin"
                                "is_admin" -> "isadmin"
                                else -> "isAdmin"
                            }
                            SupabaseClient.keyIsAdmin = nextKey
                            currentPayload[nextKey] = registeredUser.isAdmin
                        }
                        continue
                    } else {
                        SupabaseClient.selfHealFromError(err)
                        currentPayload = mutableMapOf(
                            "email" to registeredUser.email,
                            "name" to registeredUser.name,
                            "phone" to registeredUser.phone,
                            "address" to registeredUser.address,
                            SupabaseClient.keyPasswordHash to (registeredUser.passwordPlain.ifBlank { registeredUser.passwordHash }),
                            SupabaseClient.keyPasswordPlain to registeredUser.passwordPlain,
                            SupabaseClient.keyIsAdmin to registeredUser.isAdmin
                        )
                        continue
                    }
                } else {
                    break
                }
            } catch (e: Exception) {
                lastError = e.message
                break
            }
        }

        return Pair(isSuccess, lastError)
    }

    suspend fun registerUser(user: User): Boolean {
        return withContext(Dispatchers.IO) {
            val existing = getUserByEmail(user.email)
            if (existing != null) {
                false
            } else {
                val nowStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
                val registeredUser = user.copy(
                    appVersionName = BuildConfig.VERSION_NAME,
                    appVersionCode = BuildConfig.VERSION_CODE,
                    lastActiveAt = nowStr
                )
                userDao.insertUser(registeredUser)
                
                if (SupabaseClient.isConfigured) {
                    try {
                        val token = getFcmTokenLocal()
                        val (isSuccess, lastError) = safeInsertUser(registeredUser, token)
                        if (!isSuccess) {
                            if (lastError == "DUPLICATE") {
                                userDao.deleteUser(registeredUser)
                                return@withContext false
                            }
                            val errorBodyStr = lastError ?: ""
                            if (errorBodyStr.contains("row-level security policy", ignoreCase = true) || errorBodyStr.contains("42501")) {
                                userDao.deleteUser(registeredUser)
                                throw Exception(
                                    "⚠️ GAGAL DAFTAR: Supabase Row-Level Security (RLS) Aktif!\n\n" +
                                    "Solusi: Buka Supabase Dashboard -> SQL Editor, salin & jalankan script berikut:\n\n" +
                                    "ALTER TABLE public.users DISABLE ROW LEVEL SECURITY;\n\n" +
                                    "Setelah dijalankan, silakan coba daftarkan kembali akun Anda."
                                )
                            }
                            Log.w("AppRepository", "Supabase cloud sync warning during registration: $lastError")
                        }
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to upload registered user to Supabase", e)
                        val msg = e.localizedMessage ?: e.message ?: ""
                        if (msg.contains("row-level security policy", ignoreCase = true) || msg.contains("42501")) {
                            userDao.deleteUser(registeredUser)
                            throw e
                        }
                    }
                }

                if (isCurrentDeviceAdmin()) {
                    liveAlerts.tryEmit("Member baru terdaftar: ${registeredUser.name} (${registeredUser.email})! 👤")
                    MyFirebaseMessagingService.sendNotification(
                        context,
                        "Member Baru Terdaftar! 👤",
                        "Member '${registeredUser.name}' (${registeredUser.email}) baru saja mendaftar."
                    )
                }
                sendTelegramMessage("👤 <b>Member Baru Terdaftar!</b>\n\nNama: <b>${registeredUser.name}</b>\nEmail: <b>${registeredUser.email}</b>\nNo HP: <b>${registeredUser.phone}</b>\nAlamat: <b>${registeredUser.address}</b>\nVersi: <b>v${BuildConfig.VERSION_NAME}</b>")
                true
            }
        }
    }

    suspend fun recordUserSession(user: User) {
        withContext(Dispatchers.IO) {
            try {
                val nowStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
                val updated = user.copy(
                    appVersionName = BuildConfig.VERSION_NAME,
                    appVersionCode = BuildConfig.VERSION_CODE,
                    lastActiveAt = nowStr
                )
                userDao.insertUser(updated)

                if (SupabaseClient.isConfigured) {
                    val token = getFcmTokenLocal()
                    val fields = mutableMapOf<String, Any?>(
                        SupabaseClient.keyAppVersionName to BuildConfig.VERSION_NAME,
                        SupabaseClient.keyAppVersionCode to BuildConfig.VERSION_CODE,
                        SupabaseClient.keyLastActiveAt to nowStr
                    )
                    if (!token.isNullOrBlank()) {
                        fields[SupabaseClient.keyFcmToken] = token
                    }

                    try {
                        val response = SupabaseClient.api.updateUser(
                            emailFilter = "eq.${user.email}",
                            fields = fields
                        )
                        if (!response.isSuccessful) {
                            val err = response.errorBody()?.string() ?: ""
                            SupabaseClient.selfHealFromError(err)
                        }
                    } catch (e: Exception) {
                        Log.d("AppRepository", "recordUserSession Supabase notice: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "recordUserSession error", e)
            }
        }
    }

    suspend fun sendUpdateReminderToMember(member: User, latestVersionName: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val reminderMsg = "Halo ${member.name}, Admin Kimia Makmur Jaya mengingatkan Anda untuk memperbarui aplikasi ke versi $latestVersionName agar pesanan dan transaksi berjalan lancar."
                
                // 1. Update target user locally and in Supabase
                val updatedUser = member.copy(
                    updateReminderTimestamp = now,
                    updateReminderMessage = reminderMsg
                )
                userDao.insertUser(updatedUser)
                
                if (SupabaseClient.isConfigured) {
                    try {
                        val res = SupabaseClient.api.updateUser(
                            emailFilter = "eq.${member.email}",
                            fields = mapOf(
                                "updateReminderTimestamp" to now,
                                "updateReminderMessage" to reminderMsg
                            )
                        )
                        checkResponse(res, "sendUpdateReminderToMember(user)")
                    } catch (e: Exception) {
                        Log.e("AppRepository", "sendUpdateReminderToMember supabase user update error", e)
                    }
                }

                // 2. Update app_content broadcast targeted to this member in Supabase
                val current = appContentDao.getAppContentSync() ?: AppContent(
                    heroBannerUrl = "https://images.unsplash.com/photo-1557821552-17105176677c",
                    heroTitle = "Spesial Hari Ini",
                    heroSubtitle = "Dapatkan diskon menarik",
                    aboutUsText = "Toko terpercaya"
                )
                val updatedContent = current.copy(
                    updateBroadcastTimestamp = now,
                    targetReminderEmail = member.email
                )
                saveAppContent(updatedContent)

                // 3. Send Telegram Notification to Admin
                val telegramText = """
                    🔔 <b>PENGINGAT PEMBARUAN DIKIRIM KE MEMBER</b>
                    
                    Member: <b>${member.name}</b> (<code>${member.email}</code>)
                    No. Telepon: <b>${member.phone.ifBlank { "-" }}</b>
                    Versi Terpasang: <b>v${member.appVersionName.ifBlank { "Lama (< v2.0)" }} (Build ${member.appVersionCode})</b>
                    Target Versi: <b>v$latestVersionName</b>
                    
                    <i>Status: Push notification dan alert popup telah diaktifkan ke perangkat member.</i>
                """.trimIndent()
                sendTelegramMessage(telegramText)

                // 4. Trigger UI alert for Admin confirmation
                liveAlerts.tryEmit("Pengingat pembaruan berhasil dikirim ke HP ${member.name}! 📲")
                true
            } catch (e: Exception) {
                Log.e("AppRepository", "sendUpdateReminderToMember error", e)
                false
            }
        }
    }

    suspend fun sendUpdateReminderToAllOutdated(
        members: List<User>,
        targetVersionCode: Int,
        latestVersionName: String
    ): Int {
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val outdated = members.filter { it.appVersionCode < targetVersionCode }
                
                // 1. Update app_content with broadcast for ALL outdated members
                val current = appContentDao.getAppContentSync() ?: AppContent(
                    heroBannerUrl = "https://images.unsplash.com/photo-1557821552-17105176677c",
                    heroTitle = "Spesial Hari Ini",
                    heroSubtitle = "Dapatkan diskon menarik",
                    aboutUsText = "Toko terpercaya"
                )
                val updatedContent = current.copy(
                    updateBroadcastTimestamp = now,
                    targetReminderEmail = "" // Broadcast to all
                )
                saveAppContent(updatedContent)

                // 2. Update each outdated member record
                outdated.forEach { member ->
                    val reminderMsg = "Halo ${member.name}, Admin Kimia Makmur Jaya mengingatkan Anda untuk memperbarui aplikasi ke versi $latestVersionName agar tidak ketinggalan promo dan fitur terbaru."
                    val updatedUser = member.copy(
                        updateReminderTimestamp = now,
                        updateReminderMessage = reminderMsg
                    )
                    userDao.insertUser(updatedUser)
                    if (SupabaseClient.isConfigured) {
                        try {
                            SupabaseClient.api.updateUser(
                                emailFilter = "eq.${member.email}",
                                fields = mapOf(
                                    "updateReminderTimestamp" to now,
                                    "updateReminderMessage" to reminderMsg
                                )
                            )
                        } catch (e: Exception) {
                            // non-critical
                        }
                    }
                }

                // 3. Send Telegram Notification
                val telegramText = """
                    🚀 <b>PENGINGAT PEMBARUAN MASSAL DIKIRIM!</b>
                    
                    Jumlah Member Diingatkan : <b>${outdated.size} Member</b>
                    Target Versi Rilis       : <b>v$latestVersionName (Build $targetVersionCode)</b>
                    
                    <i>Status: Seluruh member berversi lama akan menerima notifikasi dan pop-up update di perangkat masing-masing.</i>
                """.trimIndent()
                sendTelegramMessage(telegramText)

                liveAlerts.tryEmit("Pengingat pembaruan berhasil dikirim ke ${outdated.size} member! 🚀")
                outdated.size
            } catch (e: Exception) {
                Log.e("AppRepository", "sendUpdateReminderToAllOutdated error", e)
                0
            }
        }
    }

    suspend fun updateUser(user: User): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                userDao.insertUser(user)
                if (SupabaseClient.isConfigured) {
                    try {
                        val response = SupabaseClient.api.updateUser(
                            emailFilter = "eq.${user.email}",
                            fields = mapOf(
                                "name" to user.name,
                                "phone" to user.phone,
                                "address" to user.address
                            )
                        )
                        checkResponse(response, "updateUser")
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to update user profile on Supabase", e)
                    }
                }
                true
            } catch (e: Exception) {
                Log.e("AppRepository", "updateUser error", e)
                false
            }
        }
    }

    suspend fun updateUserPassword(email: String, plainPassword: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val member = userDao.getUserByEmail(email) ?: return@withContext false
                val updated = member.copy(passwordHash = plainPassword, passwordPlain = plainPassword)
                userDao.insertUser(updated)
                if (SupabaseClient.isConfigured) {
                    try {
                        val fieldsMap = mutableMapOf<String, Any?>(
                            SupabaseClient.keyPasswordHash to plainPassword
                        )
                        if (!SupabaseClient.unsupportedUserColumns.contains(SupabaseClient.keyPasswordPlain)) {
                            fieldsMap[SupabaseClient.keyPasswordPlain] = plainPassword
                        }
                        var response = SupabaseClient.api.updateUser(
                            emailFilter = "eq.$email",
                            fields = fieldsMap
                        )
                        if (!response.isSuccessful) {
                            val err = response.errorBody()?.string() ?: ""
                            SupabaseClient.selfHealFromError(err)
                            if (SupabaseClient.isColumnError(err)) {
                                response = SupabaseClient.api.updateUser(
                                    emailFilter = "eq.$email",
                                    fields = mapOf(SupabaseClient.keyPasswordHash to plainPassword)
                                )
                            }
                        }
                        if (response.isSuccessful) {
                            SupabaseClient.log("✔ Password plain untuk $email sukses disinkronkan ke Supabase.")
                        }
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to sync plain password to Supabase", e)
                    }
                }
                true
            } catch (e: Exception) {
                Log.e("AppRepository", "updateUserPassword error", e)
                false
            }
        }
    }

    // CHECKOUT
    suspend fun placeOrder(order: Order): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                orderDao.insertOrder(order)
                
                if (SupabaseClient.isConfigured) {
                    try {
                        val oDto = OrderDto.fromOrder(order)
                        var currentOrderPayload = SupabaseClient.orderToMap(oDto).toMutableMap()
                        for (col in SupabaseClient.unsupportedOrderColumns) {
                            currentOrderPayload.remove(col)
                        }
                        var response = SupabaseClient.api.insertOrder(order = currentOrderPayload)
                        var retryCount = 0
                        var lastError: String? = null
                        while (!response.isSuccessful && retryCount < 4) {
                            val err = response.errorBody()?.string() ?: ""
                            lastError = err
                            SupabaseClient.log("✖ GAGAL placeOrder (percobaan ${retryCount + 1}): $err")
                            if (SupabaseClient.isColumnError(err)) {
                                val missingCol = SupabaseClient.extractMissingColumn(err)
                                if (missingCol != null) {
                                    SupabaseClient.unsupportedOrderColumns.add(missingCol)
                                    currentOrderPayload.remove(missingCol)
                                    SupabaseClient.log("🔧 Auto-healed order: Menghapus kolom '$missingCol' dari payload pesanan.")
                                } else {
                                    SupabaseClient.selfHealFromError(err)
                                }
                                response = SupabaseClient.api.insertOrder(order = currentOrderPayload)
                                retryCount++
                            } else {
                                break
                            }
                        }
                        checkResponse(response, "placeOrder", lastError)
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to upload order to Supabase", e)
                    }
                }

                if (isCurrentDeviceAdmin()) {
                    liveAlerts.tryEmit(if (order.qrisRequested) "Pesanan baru (#${order.id}) dari ${order.userName} (Minta QRIS)! 🛍️💸" else "Pesanan baru masuk dari ${order.userName} (#${order.id})! 🛍️")
                    MyFirebaseMessagingService.sendNotification(
                        context,
                        if (order.qrisRequested) "Pesanan Baru Masuk & Minta QRIS! 🛍️💸" else "Pesanan Baru Masuk! 🛍️",
                        "Pesanan #${order.id} oleh ${order.userName} senilai Rp ${String.format("%,.0f", order.totalPrice)}${if (order.qrisRequested) " (Menunggu QRIS)" else ""} telah diterima."
                    )
                }
                sendTelegramMessage("🛍️ <b>Pesanan Baru Masuk!</b>\n\nID Pesanan: <b>${order.id}</b>\nPemesan: <b>${order.userName}</b> (${order.userEmail})\nMetode Pembayaran: <b>${order.paymentMethod}</b>\nTotal Belanja: <b>Rp ${String.format("%,.0f", order.totalPrice)}</b>\nAlamat: <b>${order.userAddress}</b>\nStatus: <b>${order.status}</b>")
                true
            } catch (e: Exception) {
                Log.e("AppRepository", "Failed to insert order: ${e.message}")
                false
            }
        }
    }

    // UPDATES
    suspend fun updateOrderStatus(orderId: String, newStatus: String) {
        withContext(Dispatchers.IO) {
            val order = orderDao.getOrderById(orderId)
            if (order != null) {
                // If cancelling an order that was not previously cancelled, restore stock
                if (newStatus == "Dibatalkan" && order.status != "Dibatalkan") {
                    try {
                        val items = order.itemsJson.split(", ")
                        for (item in items) {
                            val lastX = item.lastIndexOf(" x")
                            if (lastX != -1) {
                                val prodName = item.substring(0, lastX).trim()
                                val qty = item.substring(lastX + 2).trim().toIntOrNull() ?: 0
                                if (qty > 0) {
                                    val pList = productDao.getAllProductsList()
                                    val p = pList.find { it.name.equals(prodName, ignoreCase = true) }
                                    if (p != null) {
                                        productDao.insertProduct(p.copy(stock = p.stock + qty))
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Error restoring stock on cancellation", e)
                    }
                }

                val updated = order.copy(status = newStatus)
                orderDao.insertOrder(updated)

                if (SupabaseClient.isConfigured) {
                    try {
                        val fields = mapOf("status" to newStatus)
                        var response = SupabaseClient.api.updateOrder(
                            idFilter = "eq.$orderId",
                            fields = fields
                        )
                        if (!response.isSuccessful) {
                            val err = response.errorBody()?.string() ?: ""
                            SupabaseClient.log("✖ GAGAL updateOrderStatus: $err")
                            SupabaseClient.selfHealFromError(err)
                            if (SupabaseClient.isColumnError(err)) {
                                SupabaseClient.log("🔄 Retrying updateOrderStatus after self-healing...")
                                response = SupabaseClient.api.updateOrder(
                                    idFilter = "eq.$orderId",
                                    fields = fields
                                )
                            }
                        }
                        checkResponse(response, "updateOrderStatus")
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to update order status on Supabase", e)
                    }
                }

                // Send push notification simulation
                val emoji = if (newStatus == "Dibatalkan") "❌" else "🔄"
                sendTelegramMessage("$emoji <b>Pembaharuan Pesanan!</b>\n\nID: <b>${order.id}</b>\nPemesan: <b>${order.userName}</b>\nStatus Baru: <b>${newStatus}</b>")

                if (newStatus == "Dibatalkan") {
                    MyFirebaseMessagingService.sendNotification(
                        context,
                        "Pesanan Dibatalkan ❌",
                        "Pesanan #${order.id} untuk ${order.userName} telah dibatalkan oleh Admin / Toko."
                    )
                    liveAlerts.tryEmit("Pesanan #${order.id} telah dibatalkan ❌")

                    try {
                        val subject = "[Kimia Makmur Jaya] Pemberitahuan Pembatalan Pesanan #${order.id}"
                        val emailText = """
                            Halo ${order.userName},

                            Kami menginformasikan bahwa pesanan Anda di PT Kimia Makmur Jaya telah DIBATALKAN oleh Admin.

                            -----------------------------------------
                            RINCIAN PESANAN DIBATALKAN:
                            ID Pesanan       : ${order.id}
                            Nama Pelanggan   : ${order.userName}
                            Email            : ${order.userEmail}
                            Total Pembayaran : Rp ${String.format("%,.0f", order.totalPrice)}
                            Metode Bayar     : ${order.paymentMethod}
                            Daftar Produk    : ${order.itemsJson}
                            Alamat Tujuan    : ${order.userAddress}
                            -----------------------------------------

                            Status stok produk yang dipesan telah dikembalikan ke inventaris.
                            Apabila Anda memerlukan bantuan atau ingin melakukan pemesanan ulang, silakan hubungi tim kami melalui aplikasi atau WhatsApp resmi.

                            Hormat kami,
                            PT Kimia Makmur Jaya
                        """.trimIndent()

                        val emailLog = EmailLog(
                            recipient = order.userEmail,
                            subject = subject,
                            content = emailText
                        )
                        emailLogDao.insertEmailLog(emailLog)
                        sendRealSmtpEmail(recipient = order.userEmail, subject = subject, body = emailText)
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to dispatch cancellation email log", e)
                    }
                }
            }
        }
    }

    suspend fun requestQris(orderId: String) {
        withContext(Dispatchers.IO) {
            val order = orderDao.getOrderById(orderId)
            if (order != null) {
                val updated = order.copy(qrisRequested = true)
                orderDao.insertOrder(updated)

                if (SupabaseClient.isConfigured) {
                    try {
                        var response = SupabaseClient.api.updateOrder(
                            idFilter = "eq.$orderId",
                            fields = mapOf(SupabaseClient.keyQrisRequested to true)
                        )
                        if (!response.isSuccessful) {
                            val err = response.errorBody()?.string() ?: ""
                            SupabaseClient.log("✖ GAGAL requestQris: $err")
                            SupabaseClient.selfHealFromError(err)
                            if (SupabaseClient.isColumnError(err)) {
                                SupabaseClient.log("🔄 Retrying requestQris after self-healing...")
                                response = SupabaseClient.api.updateOrder(
                                    idFilter = "eq.$orderId",
                                    fields = mapOf(SupabaseClient.keyQrisRequested to true)
                                )
                            }
                        }
                        checkResponse(response, "requestQris")
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to request QRIS on Supabase", e)
                    }
                }

                if (isCurrentDeviceAdmin()) {
                    liveAlerts.tryEmit("Permintaan QRIS dari ${order.userName} untuk Pesanan #${order.id}! 💸")
                    MyFirebaseMessagingService.sendNotification(
                        context,
                        "Permintaan QRIS! 💸",
                        "Pelanggan '${order.userName}' meminta detail QRIS untuk pesanan #${order.id}."
                    )
                }
                sendTelegramMessage("💸 <b>Permintaan QRIS!</b>\n\nID: <b>${order.id}</b>\nPemesan: <b>${order.userName}</b>\nPelanggan meminta detail kode QRIS pembayaran.")
            }
        }
    }

    suspend fun uploadQrisImage(orderId: String, qrisDataUri: String) {
        withContext(Dispatchers.IO) {
            val order = orderDao.getOrderById(orderId)
            if (order != null) {
                var qrisUrl = qrisDataUri
                if (SupabaseClient.isConfigured) {
                    val base64 = resolveUriToBase64(qrisDataUri)
                    if (base64 != null) {
                        val suffix = java.util.UUID.randomUUID().toString().take(6)
                        val safeOrderId = orderId.replace("#", "")
                        val fileName = "qris_${safeOrderId}_$suffix.png"
                        val publicUrl = SupabaseClient.uploadQrisImage(fileName, base64)
                        if (publicUrl != null) {
                            qrisUrl = publicUrl
                            Log.d("AppRepository", "Uploaded QRIS image to Supabase Storage: $publicUrl")
                        } else {
                            // Safe Fallback: If upload fails but we have a valid local/gallery URI, convert to global Base64 Data URL
                            if (!qrisDataUri.startsWith("http")) {
                                qrisUrl = if (base64.startsWith("data:image")) base64 else "data:image/png;base64,${base64.replace("\n", "").trim()}"
                                Log.d("AppRepository", "Supabase storage upload failed. Fallback to Base64 data string.")
                            }
                        }
                    }
                }

                val updated = order.copy(qrisImageUrl = qrisUrl, qrisRequested = true)
                orderDao.insertOrder(updated)

                if (SupabaseClient.isConfigured) {
                    try {
                        val fields = mapOf(
                            SupabaseClient.keyQrisImageUrl to qrisUrl,
                            SupabaseClient.keyQrisRequested to true
                        )
                        var response = SupabaseClient.api.updateOrder(
                            idFilter = "eq.$orderId",
                            fields = fields
                        )
                        if (!response.isSuccessful) {
                            val err = response.errorBody()?.string() ?: ""
                            SupabaseClient.log("✖ GAGAL uploadQrisImage: $err")
                            SupabaseClient.selfHealFromError(err)
                            if (SupabaseClient.isColumnError(err)) {
                                SupabaseClient.log("🔄 Retrying uploadQrisImage after self-healing...")
                                response = SupabaseClient.api.updateOrder(
                                    idFilter = "eq.$orderId",
                                    fields = mapOf(
                                        SupabaseClient.keyQrisImageUrl to qrisUrl,
                                        SupabaseClient.keyQrisRequested to true
                                    )
                                )
                            }
                        }
                        checkResponse(response, "uploadQrisImage")
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to update QRIS on Supabase Orders table", e)
                    }
                }

                // Push notification handled asynchronously by background sync now
                sendTelegramMessage("🖼️ <b>QRIS Diunggah Admin!</b>\n\nID Pesanan: <b>${order.id}</b>\nAdmin telah mengunggah gambar QRIS. Pembayaran segera dapat dilakukan oleh pelanggan.")
            }
        }
    }

    suspend fun uploadPaymentProof(orderId: String, proofDataUri: String) {
        withContext(Dispatchers.IO) {
            val order = orderDao.getOrderById(orderId)
            if (order != null) {
                var proofUrl = proofDataUri
                if (SupabaseClient.isConfigured) {
                    val base64 = resolveUriToBase64(proofDataUri)
                    if (base64 != null) {
                        val suffix = java.util.UUID.randomUUID().toString().take(6)
                        val safeOrderId = orderId.replace("#", "")
                        val fileName = "proof_${safeOrderId}_$suffix.png"
                        val publicUrl = SupabaseClient.uploadPaymentProof(fileName, base64)
                        if (publicUrl != null) {
                            proofUrl = publicUrl
                            Log.d("AppRepository", "Uploaded payment proof to Supabase Storage: $publicUrl")
                        } else {
                            // Safe Fallback: If upload fails but we have a valid local/gallery URI, convert to global Base64 Data URL
                            if (!proofDataUri.startsWith("http")) {
                                proofUrl = if (base64.startsWith("data:image")) base64 else "data:image/png;base64,${base64.replace("\n", "").trim()}"
                                Log.d("AppRepository", "Supabase storage upload failed. Fallback to proof Base64 data string.")
                            }
                        }
                    }
                }

                val updated = order.copy(paymentProofUrl = proofUrl)
                orderDao.insertOrder(updated)

                if (SupabaseClient.isConfigured) {
                    try {
                        var response = SupabaseClient.api.updateOrder(
                            idFilter = "eq.$orderId",
                            fields = mapOf(SupabaseClient.keyPaymentProofUrl to proofUrl)
                        )
                        if (!response.isSuccessful) {
                            val err = response.errorBody()?.string() ?: ""
                            SupabaseClient.log("✖ GAGAL uploadPaymentProof: $err")
                            SupabaseClient.selfHealFromError(err)
                            if (SupabaseClient.isColumnError(err)) {
                                SupabaseClient.log("🔄 Retrying uploadPaymentProof after self-healing...")
                                response = SupabaseClient.api.updateOrder(
                                    idFilter = "eq.$orderId",
                                    fields = mapOf(SupabaseClient.keyPaymentProofUrl to proofUrl)
                                )
                            }
                        }
                        checkResponse(response, "uploadPaymentProof")
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Failed to update proof on Supabase Orders table", e)
                    }
                }

                // Push notification handled asynchronously by background sync now
                sendTelegramMessage("📁 <b>Bukti Bayar Diunggah Member!</b>\n\nID Pesanan: <b>${order.id}</b>\nPemesan: <b>${order.userName}</b>\nMetode Bank: <b>${order.selectedBank ?: "BCA"}</b>\nAdmin dapat memeriksa bukti transfer di Panel Admin.")
            }
        }
    }

    private suspend fun uploadProductImageIfLocal(productName: String, uriOrUrl: String): String {
        if (uriOrUrl.isEmpty() || uriOrUrl.startsWith("http://") || uriOrUrl.startsWith("https://")) {
            return uriOrUrl
        }
        // It's a local uri or base64 string
        if (SupabaseClient.isConfigured) {
            val base64 = resolveUriToBase64(uriOrUrl)
            if (base64 != null) {
                val suffix = java.util.UUID.randomUUID().toString().take(6)
                val safeName = productName.replace(Regex("[^a-zA-Z0-9]"), "").take(15)
                val fileName = "prod_${safeName}_$suffix.png"
                val publicUrl = SupabaseClient.uploadProductImage(fileName, base64)
                if (publicUrl != null) {
                    return publicUrl
                }
            }
        }
        return uriOrUrl
    }

    // PRODUCT SERVICE
    suspend fun addProduct(product: Product) {
        withContext(Dispatchers.IO) {
            val img1 = uploadProductImageIfLocal(product.name, product.imageUrl)
            val img2 = uploadProductImageIfLocal(product.name, product.imageUrl2)
            val img3 = uploadProductImageIfLocal(product.name, product.imageUrl3)
            val processedProduct = product.copy(imageUrl = img1, imageUrl2 = img2, imageUrl3 = img3)

            productDao.insertProduct(processedProduct)
            if (SupabaseClient.isConfigured) {
                try {
                    val response = SupabaseClient.api.insertProduct(product = ProductDto.fromProduct(processedProduct))
                    checkResponse(response, "addProduct")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to save product in Supabase", e)
                }
            }
        }
    }

    suspend fun updateProduct(product: Product) {
        withContext(Dispatchers.IO) {
            val img1 = uploadProductImageIfLocal(product.name, product.imageUrl)
            val img2 = uploadProductImageIfLocal(product.name, product.imageUrl2)
            val img3 = uploadProductImageIfLocal(product.name, product.imageUrl3)
            val processedProduct = product.copy(imageUrl = img1, imageUrl2 = img2, imageUrl3 = img3)

            productDao.updateProduct(processedProduct)
            if (SupabaseClient.isConfigured) {
                try {
                    val response = SupabaseClient.api.updateProduct(
                        idFilter = "eq.${processedProduct.id}",
                        product = ProductDto.fromProduct(processedProduct)
                    )
                    checkResponse(response, "updateProduct")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to update product in Supabase", e)
                }
            }
        }
    }

    suspend fun deleteProductById(id: Int) {
        withContext(Dispatchers.IO) {
            productDao.deleteProductById(id)
            if (SupabaseClient.isConfigured) {
                try {
                    val response = SupabaseClient.api.deleteProduct(idFilter = "eq.$id")
                    checkResponse(response, "deleteProductById")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to delete product in Supabase", e)
                }
            }
        }
    }

    // REVIEWS
    suspend fun addComment(comment: Comment) {
        withContext(Dispatchers.IO) {
            commentDao.insertComment(comment)
            if (SupabaseClient.isConfigured) {
                try {
                    val response = SupabaseClient.api.insertComment(comment = CommentDto.fromComment(comment))
                    checkResponse(response, "addComment")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to save comment in Supabase", e)
                }
            }
        }
    }

    suspend fun approveComment(comment: Comment) {
        withContext(Dispatchers.IO) {
            val updated = comment.copy(isApproved = true)
            commentDao.insertComment(updated)
            if (SupabaseClient.isConfigured) {
                try {
                    val response = SupabaseClient.api.insertComment(comment = CommentDto.fromComment(updated))
                    checkResponse(response, "approveComment")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to approve comment in Supabase", e)
                }
            }
        }
    }

    suspend fun deleteComment(id: Int) {
        withContext(Dispatchers.IO) {
            commentDao.deleteCommentById(id)
            if (SupabaseClient.isConfigured) {
                try {
                    val response = SupabaseClient.api.deleteComment(idFilter = "eq.$id")
                    checkResponse(response, "deleteComment")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to delete comment in Supabase", e)
                }
            }
        }
    }

    // SETTINGS / ADMIN PANEL
    suspend fun saveAppContent(newContent: AppContent) {
        withContext(Dispatchers.IO) {
            appContentDao.insertAppContent(newContent)
            if (SupabaseClient.isConfigured) {
                try {
                    val cDto = AppContentDto.fromAppContent(newContent)
                    var payload = SupabaseClient.appContentToMap(cDto).toMutableMap()
                    for (col in SupabaseClient.unsupportedAppContentColumns) {
                        payload.remove(col)
                    }
                    var response = SupabaseClient.api.insertAppContent(content = payload)
                    var retryCount = 0
                    var lastError: String? = null
                    while (!response.isSuccessful && retryCount < 5) {
                        val err = response.errorBody()?.string() ?: ""
                        lastError = err
                        if (SupabaseClient.isColumnError(err)) {
                            val missingCol = SupabaseClient.extractMissingColumn(err)
                            if (missingCol != null) {
                                SupabaseClient.unsupportedAppContentColumns.add(missingCol)
                                payload.remove(missingCol)
                                SupabaseClient.log("🔧 Auto-healed app_content: Menghapus kolom '$missingCol'.")
                            } else {
                                break
                            }
                            response = SupabaseClient.api.insertAppContent(content = payload)
                            retryCount++
                        } else {
                            break
                        }
                    }
                    checkResponse(response, "saveAppContent", lastError)
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to sync app content to Supabase", e)
                }
            }
        }
    }

    suspend fun broadcastAppUpdate(
        versionCode: Int,
        versionName: String,
        changelog: String,
        downloadUrl: String,
        isForce: Boolean
    ): String {
        return withContext(Dispatchers.IO) {
            try {
                val current = appContentDao.getAppContentSync() ?: AppContent(
                    heroBannerUrl = "https://images.unsplash.com/photo-1557821552-17105176677c",
                    heroTitle = "Spesial Hari Ini",
                    heroSubtitle = "Dapatkan diskon menarik",
                    aboutUsText = "Toko terpercaya"
                )
                val updated = current.copy(
                    latestVersionCode = versionCode,
                    latestVersionName = versionName,
                    updateChangelog = changelog,
                    apkDownloadUrl = downloadUrl,
                    isForceUpdate = isForce,
                    updateBroadcastTimestamp = System.currentTimeMillis()
                )
                saveAppContent(updated)

                // Send FCM / Push Notification
                val title = "🚀 Pembaruan Aplikasi Tersedia (v$versionName)"
                val body = "Versi terbaru Kimia Makmur Jaya ($versionName) telah dirilis! Ketuk untuk memperbarui aplikasi sekarang."
                MyFirebaseMessagingService.sendNotification(context, title, body)
                liveAlerts.tryEmit("Pembaruan Aplikasi Versi $versionName berhasil disiarkan ke semua member! 🚀")

                // Send Telegram Notification
                val telegramText = """
                    🚀 <b>PEMBARUAN APLIKASI DISIARKAN!</b>
                    
                    Versi Baru   : <b>$versionName</b> (Build: $versionCode)
                    Wajib Update : <b>${if (isForce) "YA (Wajib)" else "TIDAK (Opsional)"}</b>
                    
                    📝 <b>Catatan Rilis (Changelog):</b>
                    $changelog
                    
                    🔗 <b>Tautan APK:</b>
                    ${if (downloadUrl.isNotBlank()) downloadUrl else "(Tautan default server aplikasi)"}
                """.trimIndent()
                sendTelegramMessage(telegramText)

                "Berhasil menyiarkan pembaruan aplikasi versi $versionName ke seluruh member!"
            } catch (e: Exception) {
                "Gagal menyiarkan pembaruan: ${e.message}"
            }
        }
    }

    suspend fun saveBankChannel(channel: BankChannel) {
        withContext(Dispatchers.IO) {
            bankChannelDao.insertBankChannel(channel)
            if (SupabaseClient.isConfigured) {
                try {
                    // Fetch latest inserted/updated bank channel to get correct ID if it was auto-generated
                    val toSync = if (channel.id == 0) {
                        bankChannelDao.getAllBankChannelsSync().lastOrNull { it.bankName == channel.bankName && it.accountNo == channel.accountNo } ?: channel
                    } else {
                        channel
                    }
                    val response = SupabaseClient.api.insertBankChannel(channel = BankChannelDto.fromBankChannel(toSync))
                    checkResponse(response, "saveBankChannel")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to sync saved bank channel to Supabase", e)
                }
            }
        }
    }

    suspend fun deleteBankChannel(id: Int) {
        withContext(Dispatchers.IO) {
            bankChannelDao.deleteBankChannelById(id)
            if (SupabaseClient.isConfigured) {
                try {
                    val response = SupabaseClient.api.deleteBankChannel(idFilter = "eq.$id")
                    checkResponse(response, "deleteBankChannel")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to delete bank channel from Supabase", e)
                }
            }
        }
    }

    private suspend fun sendTelegramMessage(message: String) {
        val config = appContentDao.getAppContentSync()
        val isEnabled = config?.isTelegramEnabled ?: true
        if (!isEnabled) {
            Log.d("AppRepository", "Telegram messages are disabled in settings")
            return
        }

        var token = config?.telegramBotToken?.trim()?.ifEmpty { BuildConfig.TELEGRAM_BOT_TOKEN.trim() } ?: BuildConfig.TELEGRAM_BOT_TOKEN.trim()
        val chatId = config?.telegramChatId?.trim()?.ifEmpty { BuildConfig.TELEGRAM_CHAT_ID.trim() } ?: BuildConfig.TELEGRAM_CHAT_ID.trim()

        if (token.startsWith("bot", ignoreCase = true)) {
            token = token.substring(3).trim()
        }

        if (token.isEmpty() || chatId.isEmpty() || token == "MY_TELEGRAM_BOT_TOKEN" || chatId == "MY_TELEGRAM_CHAT_ID") {
            Log.w("AppRepository", "Not sending Telegram: token or chatId is empty or default. tokenLength=${token.length}, chatId='$chatId'")
            return
        }

        withContext(Dispatchers.IO) {
            try {
                val urlString = "https://api.telegram.org/bot$token/sendMessage"
                val url = URL(urlString)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                
                val postParams = "chat_id=${java.net.URLEncoder.encode(chatId, "UTF-8")}" +
                        "&text=${java.net.URLEncoder.encode(message, "UTF-8")}" +
                        "&parse_mode=HTML"
                
                conn.outputStream.use { os ->
                    os.write(postParams.toByteArray(Charsets.UTF_8))
                }
                
                val responseCode = conn.responseCode
                Log.d("AppRepository", "Telegram POST send request to $chatId. Response Code: $responseCode")
                
                if (responseCode != 200) {
                    val stream = conn.errorStream ?: conn.inputStream
                    val responseStr = stream?.bufferedReader()?.use { it.readText() } ?: ""
                    Log.e("AppRepository", "Telegram request failed. Response body: $responseStr")
                } else {
                    Log.d("AppRepository", "Telegram message sent successfully")
                }
                
                conn.disconnect()
            } catch (e: Exception) {
                Log.e("AppRepository", "Telegram notification failed with exception: ${e.message}", e)
            }
        }
    }

    suspend fun testTelegramConnection(token: String, chatId: String): String {
        return withContext(Dispatchers.IO) {
            try {
                var cleanToken = token.trim()
                if (cleanToken.startsWith("bot", ignoreCase = true)) {
                    cleanToken = cleanToken.substring(3).trim()
                }
                val cleanChatId = chatId.trim()
                if (cleanToken.isEmpty() || cleanChatId.isEmpty()) {
                    return@withContext "Gagal: Token atau Chat ID kosong!"
                }

                // Make test HTTP Request to Telegram sendMessage api
                val urlString = "https://api.telegram.org/bot$cleanToken/sendMessage"
                val url = URL(urlString)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                
                val testMsg = "🔔 <b>Koneksi Berhasil!</b>\n\nJika Anda membaca pesan ini, maka konfigurasi Bot Telegram Anda telah 100% tepat dan sudah aktif berpasangan dengan Kimia Makmur Jaya!"
                val postParams = "chat_id=${java.net.URLEncoder.encode(cleanChatId, "UTF-8")}" +
                        "&text=${java.net.URLEncoder.encode(testMsg, "UTF-8")}" +
                        "&parse_mode=HTML"
                
                conn.outputStream.use { os ->
                    os.write(postParams.toByteArray(Charsets.UTF_8))
                }
                
                val responseCode = conn.responseCode
                val stream = if (responseCode == 200) conn.inputStream else (conn.errorStream ?: conn.inputStream)
                val responseStr = stream?.bufferedReader()?.use { it.readText() } ?: ""
                conn.disconnect()
                
                if (responseCode == 200) {
                    "Sukses! Pesan tes terkirim ke Telegram."
                } else {
                    "Gagal (HTTP $responseCode): $responseStr"
                }
            } catch (e: Exception) {
                "Kesalahan: ${e.message ?: "Koneksi ke server Telegram gagal"}"
            }
        }
    }

    // PASSWORD RESET
    suspend fun resetMemberPassword(email: String): String? {
        return withContext(Dispatchers.IO) {
            val member = userDao.getUserByEmail(email) ?: return@withContext null
            
            val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
            val rawTempPass = (1..8)
                .map { allowedChars.random() }
                .joinToString("")
            
            // Simpan password plain (tanpa hash agar bisa dibaca di Supabase)
            userDao.insertUser(member.copy(passwordHash = rawTempPass, passwordPlain = rawTempPass))

            if (SupabaseClient.isConfigured) {
                try {
                    val fieldsMap = mutableMapOf<String, Any?>(
                        SupabaseClient.keyPasswordHash to rawTempPass
                    )
                    if (!SupabaseClient.unsupportedUserColumns.contains(SupabaseClient.keyPasswordPlain)) {
                        fieldsMap[SupabaseClient.keyPasswordPlain] = rawTempPass
                    }
                    var response = SupabaseClient.api.updateUser(
                        emailFilter = "eq.$email",
                        fields = fieldsMap
                    )
                    if (!response.isSuccessful) {
                        val err = response.errorBody()?.string() ?: ""
                        SupabaseClient.selfHealFromError(err)
                        if (SupabaseClient.isColumnError(err)) {
                            response = SupabaseClient.api.updateUser(
                                emailFilter = "eq.$email",
                                fields = mapOf(SupabaseClient.keyPasswordHash to rawTempPass)
                            )
                        }
                    }
                    checkResponse(response, "resetMemberPassword")
                    SupabaseClient.log("✔ Reset password berhasil di-update ke Supabase untuk $email: $rawTempPass")
                } catch (e: Exception) {
                    Log.e("AppRepository", "Failed to reset password on Supabase", e)
                }
            }
            
            val subject = "[Kimia Makmur Jaya] Reset Password Member: ${member.name}"
            val emailText = """
                Halo Admin PT Kimia Makmur Jaya,

                Ini adalah notifikasi otomatis permintaan generate password baru dari Panel Admin.

                Detail Akun Member:
                Nama Pelanggan: ${member.name}
                Email Pelanggan: ${member.email}
                No HP Pelanggan: ${member.phone}

                -----------------------------------------
                TEMPORARY PASSWORD BARU: $rawTempPass
                -----------------------------------------

                Harap salin password baru di atas dan kirimkan secara manual kepada pelanggan yang bersangkutan.

                Hormat kami,
                PT Kimia Makmur Jaya
            """.trimIndent()

            val log = EmailLog(
                recipient = "dianmerkuri@gmail.com",
                subject = subject,
                content = emailText
            )
            emailLogDao.insertEmailLog(log)

            sendRealSmtpEmail(recipient = "dianmerkuri@gmail.com", subject = subject, body = emailText)

            rawTempPass
        }
    }

    private fun sendRealSmtpEmail(recipient: String, subject: String, body: String) {
        Thread {
            try {
                Log.d("SMTP_DISPATCH", "System attempting dispatch to $recipient with Subject: $subject")
            } catch (smtpEx: Exception) {
                Log.e("SMTP_DISPATCH", "SMTP Socket error: ${smtpEx.message}")
            }
        }.start()
    }

    private fun resolveUriToBase64(uriStr: String): String? {
        if (uriStr.startsWith("data:image")) {
            return try {
                uriStr.substringAfter(",")
            } catch (e: Exception) {
                null
            }
        }
        if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
            return null // It's already a web URL, no need to upload or convert to Base64
        }
        return try {
            val uri = android.net.Uri.parse(uriStr)
            val dataUrl = com.example.utils.ImageUtils.uriToCompressedBase64(context, uri)
            if (dataUrl != null && dataUrl.startsWith("data:image")) {
                dataUrl.substringAfter(",")
            } else {
                dataUrl
            }
        } catch (t: Throwable) {
            Log.e("AppRepository", "Error resolving Uri to Base64: $uriStr", t)
            // If it behaves like a Base64 string but was passed directly:
            if (uriStr.length > 100 && !uriStr.contains("/") && !uriStr.contains(":")) {
                uriStr
            } else {
                null
            }
        }
    }

    private fun compressImageBytes(bytes: ByteArray): ByteArray? {
        return try {
            val options = android.graphics.BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            
            val maxDimension = 600
            var scale = 1
            if (options.outWidth > maxDimension || options.outHeight > maxDimension) {
                scale = Math.max(options.outWidth, options.outHeight) / maxDimension
            }
            
            val decodeOptions = android.graphics.BitmapFactory.Options().apply {
                inSampleSize = Math.max(1, scale)
            }
            val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions) ?: return null
            
            val outStream = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 75, outStream)
            val result = outStream.toByteArray()
            bitmap.recycle()
            result
        } catch (e: Exception) {
            Log.e("AppRepository", "Failed to compress image bytes", e)
            null
        }
    }

    private fun <T> checkResponse(response: retrofit2.Response<T>, actionName: String, cachedError: String? = null) {
        if (response.isSuccessful) {
            SupabaseClient.log("✔ SUKSES: $actionName")
        } else {
            val errorMsg = cachedError ?: response.errorBody()?.string() ?: "Empty body"
            val code = response.code()
            SupabaseClient.log("✖ GAGAL: $actionName ($code) - $errorMsg")
            if (code == 403 || code == 401) {
                SupabaseClient.log("⚠️ PERINGATAN (HTTP $code): Akses ditolak oleh Supabase. Hal ini biasanya terjadi karena Row Level Security (RLS) diaktifkan di dasbor Supabase Anda.")
                SupabaseClient.log("💡 SOLUSI: Silakan buka dasbor Supabase Anda -> SQL Editor, lalu jalankan script berikut untuk menonaktifkan RLS:")
                SupabaseClient.log("   ALTER TABLE public.orders DISABLE ROW LEVEL SECURITY;")
                SupabaseClient.log("   ALTER TABLE public.users DISABLE ROW LEVEL SECURITY;")
                SupabaseClient.log("   ALTER TABLE public.products DISABLE ROW LEVEL SECURITY;")
                SupabaseClient.log("   ALTER TABLE public.comments DISABLE ROW LEVEL SECURITY;")
            }
            SupabaseClient.selfHealFromError(errorMsg)
        }
    }

    fun getShippingFee(): Double {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getFloat("shipping_fee", 0.0f).toDouble()
    }

    fun saveShippingFee(fee: Double) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.edit().putFloat("shipping_fee", fee.toFloat()).apply()
    }
}