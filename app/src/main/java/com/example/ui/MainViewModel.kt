package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.MutableState
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = AppRepository(db, application)

    // Reactive State Flows
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allComments: StateFlow<List<Comment>> = repository.allComments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedComments: StateFlow<List<Comment>> = repository.approvedComments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMembers: StateFlow<List<User>> = repository.allMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appContent: StateFlow<AppContent?> = repository.appContent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allBankChannels: StateFlow<List<BankChannel>> = repository.allBankChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emailLogs: StateFlow<List<EmailLog>> = repository.emailLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diagnosticsLogs: StateFlow<List<String>> = SupabaseClient.diagnosticsLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Session State
    val currentUser = MutableStateFlow<User?>(null)
    val cart = MutableStateFlow<Map<Product, Int>>(emptyMap()) // Product to count mapping
    val shippingFee: StateFlow<Double> = repository.appContent
        .map { it?.shippingFee ?: repository.getShippingFee() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getShippingFee())
    val selectedCategory = MutableStateFlow("Semua")
    
    // Notifications / Messaging toast indicators
    val uiMessage = MutableStateFlow<String?>(null)
    val latestLiveAlert = MutableStateFlow<String?>(null)

    init {
        try {
            com.example.data.SupabaseClient.init(getApplication())
        } catch (e: Exception) {
            Log.e("MainViewModel", "Failed to init SupabaseClient with custom prefs", e)
        }

        viewModelScope.launch {
            try {
                repository.seedIfNeeded()
            } catch (e: Exception) {
                Log.e("MainViewModel", "Seeding failed: ${e.message}")
            }
        }

        // Auto-login from persistent SharedPreferences storage
        viewModelScope.launch {
            try {
                val prefs = getApplication<Application>().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
                val savedEmail = prefs.getString("logged_in_email", null)
                if (!savedEmail.isNullOrEmpty()) {
                    val user = repository.getUserByEmail(savedEmail)
                    if (user != null) {
                        // Jika member lama belum memiliki password plain (masih hash lama),
                        // paksa logout otomatis agar mereka login ulang dan password plain langsung tersimpan ke Supabase
                        if (!user.isAdmin && user.passwordPlain.isBlank()) {
                            prefs.edit().remove("logged_in_email").apply()
                            currentUser.value = null
                            uiMessage.value = "Sesi telah berakhir untuk pembaruan akun. Silakan login kembali."
                            Log.d("MainViewModel", "Forced logout legacy user with blank plain password: ${user.email}")
                        } else {
                            currentUser.value = user
                            repository.recordUserSession(user)
                            Log.d("MainViewModel", "Auto-login success for: ${user.email}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Auto-login failed", e)
            }
        }

        // Periodic Background Sync for Real-Time Push Notifications & Order Alerts
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(4000) // Fetch updates every 4 seconds
                try {
                    repository.syncDataAndNotify(currentUser.value)
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Periodic background notifications sync failed", e)
                }
            }
        }

        // Collect live in-app notifications
        viewModelScope.launch {
            repository.liveAlerts.collect { alert ->
                uiMessage.value = alert
                latestLiveAlert.value = alert
                if (alert.contains("Pembaruan", ignoreCase = true) || alert.contains("Update", ignoreCase = true)) {
                    updateDismissedForSession.value = false
                }
                playSuccessSound()
            }
        }

        // Watch for update broadcasts to reopen update modal if new broadcast arrives
        viewModelScope.launch {
            repository.appContent.collect { content ->
                val isUserAdmin = currentUser.value?.isAdmin == true
                if (!isUserAdmin && content != null && content.latestVersionCode > com.example.BuildConfig.VERSION_CODE && content.updateBroadcastTimestamp > 0L) {
                    val prefs = getApplication<Application>().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
                    val lastSeenBroadcast = prefs.getLong("last_seen_broadcast_modal_ts", 0L)
                    if (content.updateBroadcastTimestamp > lastSeenBroadcast) {
                        val currentEmail = currentUser.value?.email
                        val isTargetedToMe = content.targetReminderEmail.isBlank() || (currentEmail != null && content.targetReminderEmail.equals(currentEmail, ignoreCase = true))
                        if (isTargetedToMe) {
                            updateDismissedForSession.value = false
                            prefs.edit().putLong("last_seen_broadcast_modal_ts", content.updateBroadcastTimestamp).apply()
                        }
                    }
                }
            }
        }
    }

    // Helper to filter products by selected category
    val filteredProducts: Flow<List<Product>> = combine(allProducts, selectedCategory) { products, cat ->
        if (cat == "Semua") products else products.filter { it.category == cat }
    }

    // AUTH ACTIONS
    fun playSuccessSound() {
        try {
            val context = getApplication<Application>()
            var notificationUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
            if (notificationUri == null) {
                notificationUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_RINGTONE)
            }
            val ringtone = android.media.RingtoneManager.getRingtone(context, notificationUri)
            ringtone?.play()
        } catch (e: Exception) {
            Log.e("MainViewModel", "Failed to play success sound", e)
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            val cleanEmail = email.trim().lowercase()
            val user = repository.getUserByEmail(cleanEmail)
            if (user == null) {
                onFailure("Email tidak terdaftar")
            } else {
                val hashedInput = hashPassword(password)
                val isMatch = user.passwordPlain == password ||
                              user.passwordHash == password ||
                              user.passwordHash == hashedInput
                if (isMatch) {
                    if (user.passwordPlain.isBlank() || user.passwordHash != password) {
                        repository.updateUserPassword(cleanEmail, password)
                    }
                    currentUser.value = user.copy(passwordHash = password, passwordPlain = password)
                    repository.recordUserSession(user)
                    try {
                        val prefs = getApplication<Application>().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
                        prefs.edit().putString("logged_in_email", cleanEmail).apply()
                    } catch (e: Exception) {
                        Log.e("MainViewModel", "Failed to save login email", e)
                    }
                    playSuccessSound()
                    onSuccess()
                } else {
                    onFailure("Password salah")
                }
            }
        }
    }

    fun register(name: String, email: String, phone: String, address: String, password: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            val sanitizedEmail = sanitizeInput(email).lowercase()
            val sanitizedName = sanitizeInput(name)
            val sanitizedPhone = sanitizeInput(phone)
            val sanitizedAddress = sanitizeInput(address)

            val newUser = User(
                email = sanitizedEmail,
                name = sanitizedName,
                phone = sanitizedPhone,
                address = sanitizedAddress,
                passwordHash = password, // Simpan password plain (tidak di-hash agar bisa dilihat di Supabase)
                passwordPlain = password,
                isAdmin = false
            )

            try {
                val success = repository.registerUser(newUser)
                if (success) {
                    currentUser.value = newUser
                    try {
                        val prefs = getApplication<Application>().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
                        prefs.edit().putString("logged_in_email", sanitizedEmail).apply()
                    } catch (e: Exception) {
                        Log.e("MainViewModel", "Failed to save login email", e)
                    }
                    playSuccessSound()
                    onSuccess()
                } else {
                    onFailure("Email sudah digunakan!")
                }
            } catch (e: Exception) {
                onFailure(e.localizedMessage ?: e.message ?: "Gagal registrasi ke Supabase")
            }
        }
    }

    fun updateAddress(newAddress: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val sanitizedAddress = sanitizeInput(newAddress)
            val updatedUser = user.copy(address = sanitizedAddress)
            repository.updateUser(updatedUser)
            currentUser.value = updatedUser
            uiMessage.value = "Alamat sukses diperbarui!"
        }
    }

    fun logout() {
        currentUser.value = null
        cart.value = emptyMap()
        try {
            val prefs = getApplication<Application>().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
            prefs.edit().remove("logged_in_email").apply()
        } catch (e: Exception) {
            Log.e("MainViewModel", "Failed to clear login email", e)
        }
    }

    fun syncDataWithSupabase(onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.syncDataManual()
            uiMessage.value = result
            onComplete(result)
        }
    }

    // CART ACTIONS
    fun addToCart(product: Product, qty: Int = 1) {
        val currentMap = cart.value.toMutableMap()
        val existingCount = currentMap[product] ?: 0
        val targetCount = existingCount + qty
        if (product.stock >= targetCount) {
            currentMap[product] = targetCount
            cart.value = currentMap
            uiMessage.value = if (qty == 1) "${product.name} ditambahkan ke keranjang" else "$qty x ${product.name} ditambahkan"
        } else {
            uiMessage.value = "Stok tidak mencukupi"
        }
    }

    fun removeFromCart(product: Product) {
        val currentMap = cart.value.toMutableMap()
        val existingCount = currentMap[product] ?: 0
        if (existingCount > 1) {
            currentMap[product] = existingCount - 1
        } else {
            currentMap.remove(product)
        }
        cart.value = currentMap
    }

    fun deleteFromCart(product: Product) {
        val currentMap = cart.value.toMutableMap()
        currentMap.remove(product)
        cart.value = currentMap
    }

    fun clearCart() {
        cart.value = emptyMap()
    }

    // CHECKOUT ORDER
    fun checkout(paymentMethod: String, selectedBank: String?, shippingAddress: String, onSuccess: () -> Unit) {
        val user = currentUser.value ?: return
        val currentCart = cart.value
        if (currentCart.isEmpty()) return

        viewModelScope.launch {
            val orderId = "#ord-" + UUID.randomUUID().toString().take(8)
            val shippingFeeAmount = repository.getShippingFee()
            val total = currentCart.map { it.key.price * it.value }.sum() + shippingFeeAmount

            // Prepare dynamic item lists representation
            val itemJsonDesc = currentCart.entries.joinToString(", ") { "${it.key.name} x${it.value}" }

            val sanitizedAddress = sanitizeInput(shippingAddress)

            // If the user's saved address was empty, save this address to profile!
            if (user.address.isEmpty() && sanitizedAddress.isNotEmpty()) {
                val updatedUser = user.copy(address = sanitizedAddress)
                repository.updateUser(updatedUser)
                currentUser.value = updatedUser
            }

            val order = Order(
                id = orderId,
                userEmail = user.email,
                userName = user.name,
                userPhone = user.phone,
                userAddress = sanitizedAddress,
                itemsJson = itemJsonDesc,
                totalPrice = total,
                paymentMethod = paymentMethod,
                status = "Pending",
                selectedBank = selectedBank
            )

            val saved = repository.placeOrder(order)
            if (saved) {
                // Reduce product stocks in Db
                currentCart.forEach { (p, quantity) ->
                    val freshP = db.productDao().getProductById(p.id)
                    if (freshP != null) {
                        db.productDao().insertProduct(freshP.copy(stock = (freshP.stock - quantity).coerceAtLeast(0)))
                    }
                }
                clearCart()
                onSuccess()
            }
        }
    }

    fun uploadPaymentProof(orderId: String, proofDataUri: String) {
        viewModelScope.launch {
            repository.uploadPaymentProof(orderId, proofDataUri)
            uiMessage.value = "Bukti pembayaran sukses terkirim via upload file!"
            currentUser.value?.let { repository.syncDataAndNotify(it) }
        }
    }

    // REVIEWS
    fun submitComment(rating: Int, text: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val fmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            val dateStr = fmt.format(Date()) // exact timestamp automatic append

            repository.addComment(
                Comment(
                    name = user.name,
                    text = sanitizeInput(text),
                    rating = rating,
                    dateString = dateStr,
                    isApproved = false, // Must be approved by admin before appearing in list/testimonials
                    isFake = false
                )
            )
            uiMessage.value = "Ulasan dikirim! Menunggu moderasi Admin."
        }
    }

    // ADMIN OPERATIONS
    fun addProductAdmin(
        name: String,
        description: String,
        category: String,
        price: Double,
        stock: Int,
        imageUrl: String,
        imageUrl2: String = "",
        imageUrl3: String = ""
    ) {
        viewModelScope.launch {
            val newP = Product(
                name = sanitizeInput(name),
                description = sanitizeInput(description),
                category = category,
                price = price,
                stock = stock,
                imageUrl = imageUrl.ifEmpty { "https://images.unsplash.com/photo-1517701604599-bb29b565090c?auto=format" },
                imageUrl2 = imageUrl2,
                imageUrl3 = imageUrl3
            )
            repository.addProduct(newP)
            uiMessage.value = "Product berhasil ditambahkan"
        }
    }

    fun updateProductAdmin(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
            uiMessage.value = "Product berhasil diubah"
        }
    }

    fun deleteProductAdmin(productId: Int) {
        viewModelScope.launch {
            repository.deleteProductById(productId)
            uiMessage.value = "Product berhasil dihapus"
        }
    }

    fun approveCommentAdmin(comment: Comment) {
        viewModelScope.launch {
            repository.approveComment(comment)
            uiMessage.value = "Ulasan disetujui untuk ditampilkan"
        }
    }

    fun deleteCommentAdmin(commentId: Int) {
        viewModelScope.launch {
            repository.deleteComment(commentId)
            uiMessage.value = "Ulasan berhasil dihapus"
        }
    }

    // FAKE COMMENT INJECTOR (Form to inject 5-star reviews with custom names, fake avatars, date & text)
    fun injectFakeReview(name: String, text: String, dateStr: String, rating: Int = 5) {
        viewModelScope.launch {
            val sanitizedName = sanitizeInput(name)
            val sanitizedText = sanitizeInput(text)
            
            repository.addComment(
                Comment(
                    name = sanitizedName,
                    text = sanitizedText,
                    rating = rating,
                    dateString = dateStr.ifEmpty { "03 Jun 2026" },
                    isApproved = true, // Approved immediately
                    isFake = true
                )
            )
            uiMessage.value = "Komentar buatan berhasil disuntikkan!"
        }
    }

    fun updateOrderStatusAdmin(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            uiMessage.value = "Status pesanan diubah ke $newStatus"
            currentUser.value?.let { repository.syncDataAndNotify(it) }
        }
    }

    // QRIS HANDLER
    fun requestQrisCustomer(orderId: String) {
        viewModelScope.launch {
            repository.requestQris(orderId)
            uiMessage.value = "Permintaan QRIS dikirim ke Admin."
            currentUser.value?.let { repository.syncDataAndNotify(it) }
        }
    }

    fun uploadQrisAdmin(orderId: String, qrCodeBase64: String) {
        viewModelScope.launch {
            repository.uploadQrisImage(orderId, qrCodeBase64)
            uiMessage.value = "QRIS Diunggah untuk Pesanan $orderId"
            currentUser.value?.let { repository.syncDataAndNotify(it) }
        }
    }

    fun syncOrders(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.seedIfNeeded()
                repository.syncDataAndNotify(currentUser.value)
            } catch (e: Exception) {
                Log.e("MainViewModel", "syncOrders failed", e)
            } finally {
                onComplete()
            }
        }
    }

    fun sendUpdateReminder(member: User, latestVersionName: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.sendUpdateReminderToMember(member, latestVersionName)
            if (success) {
                uiMessage.value = "Pengingat pembaruan terkirim ke ${member.name} 🔔"
            } else {
                uiMessage.value = "Gagal mengirim pengingat"
            }
            onDone(success)
        }
    }

    fun sendUpdateReminderToAllOutdated(members: List<User>, targetVersionCode: Int, latestVersionName: String, onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val sentCount = repository.sendUpdateReminderToAllOutdated(members, targetVersionCode, latestVersionName)
            if (sentCount > 0) {
                uiMessage.value = "Pengingat update berhasil dikirim ke $sentCount member! 🚀"
            } else {
                uiMessage.value = "Tidak ada member versi lama yang perlu diingatkan."
            }
            onDone(sentCount)
        }
    }

    // CONTENT WRITER
    val telegramTestResult = MutableStateFlow<String?>(null)

    fun testTelegramConnection(token: String, chatId: String) {
        viewModelScope.launch {
            telegramTestResult.value = "Sedang mengirim pesan tes..."
            val result = repository.testTelegramConnection(token, chatId)
            telegramTestResult.value = result
        }
    }

    fun clearTelegramTestResult() {
        telegramTestResult.value = null
    }

    fun updateAppContentAdmin(content: AppContent) {
        viewModelScope.launch {
            repository.saveAppContent(content)
            uiMessage.value = "Konten App berhasil diperbarui"
        }
    }

    fun updateShippingFee(fee: Double) {
        viewModelScope.launch {
            val currentContent = repository.appContent.firstOrNull() ?: AppContent(
                heroBannerUrl = "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?auto=format&fit=crop&q=80&w=800",
                heroTitle = "PT Kimia Makmur Jaya",
                heroSubtitle = "Mitra terpercaya untuk produk berkualitas.\nProfesional, bersih, dan berani.",
                aboutUsText = "PT Kimia Makmur Jaya berkomitmen menyajikan produk berkualitas tinggi dengan integritas profesional, proses kerja yang bersih, serta inovasi yang berani di pasar Indonesia."
            )
            val updated = currentContent.copy(shippingFee = fee)
            repository.saveAppContent(updated)
            repository.saveShippingFee(fee)
        }
    }

    // BANK CHANNELS WRITER
    fun saveBankChannelAdmin(channel: BankChannel) {
        viewModelScope.launch {
            repository.saveBankChannel(channel)
            uiMessage.value = if (channel.id == 0) "Metode pembayaran bank baru ditambahkan!" else "Rekening bank berhasil diperbarui!"
        }
    }

    fun deleteBankChannelAdmin(id: Int) {
        viewModelScope.launch {
            repository.deleteBankChannel(id)
            uiMessage.value = "Rekening bank berhasil dihapus!"
        }
    }

    // SMTP PASSWORD RESET
    fun resetPasswordAdmin(email: String, onFinished: (String?) -> Unit) {
        viewModelScope.launch {
            val tempPassword = repository.resetMemberPassword(email)
            if (tempPassword != null) {
                uiMessage.value = "Password baru terkirim otomatis ke dianmerkuri@gmail.com"
                onFinished(tempPassword)
            } else {
                uiMessage.value = "Gagal mereset password baru"
                onFinished(null)
            }
        }
    }

    fun updateSupabaseConfig(url: String, key: String) {
        com.example.data.SupabaseClient.updateConfig(getApplication(), url, key)
        viewModelScope.launch {
            try {
                repository.seedIfNeeded()
                repository.syncDataAndNotify(currentUser.value)
            } catch (e: Exception) {
                Log.e("MainViewModel", "Sync after config update failed", e)
            }
        }
    }

    // ==========================================
    // APP UPDATE OTA / IN-APP DOWNLOADER ENGINE
    // ==========================================
    val isDownloadingUpdate = mutableStateOf(false)
    val updateDownloadProgress = mutableStateOf(0f)
    val updateErrorMessage = mutableStateOf<String?>(null)
    val updateDismissedForSession = mutableStateOf(false)

    fun broadcastAppUpdateAdmin(
        versionCode: Int,
        versionName: String,
        changelog: String,
        downloadUrl: String,
        isForce: Boolean,
        onComplete: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.broadcastAppUpdate(versionCode, versionName, changelog, downloadUrl, isForce)
            uiMessage.value = result
            onComplete(result)
        }
    }

    fun startInAppUpdate(context: android.content.Context, downloadUrl: String, versionName: String) {
        if (isDownloadingUpdate.value) return
        isDownloadingUpdate.value = true
        updateDownloadProgress.value = 0f
        updateErrorMessage.value = null

        viewModelScope.launch {
            com.example.utils.AppUpdateManager.downloadAndInstallApk(
                context = context,
                url = downloadUrl,
                versionName = versionName,
                onProgress = { progress ->
                    updateDownloadProgress.value = progress
                },
                onComplete = {
                    isDownloadingUpdate.value = false
                    updateDownloadProgress.value = 1f
                },
                onError = { errorMsg ->
                    isDownloadingUpdate.value = false
                    updateErrorMessage.value = errorMsg
                    uiMessage.value = errorMsg
                }
            )
        }
    }

    fun dismissUpdateDialog() {
        updateDismissedForSession.value = true
    }
}
