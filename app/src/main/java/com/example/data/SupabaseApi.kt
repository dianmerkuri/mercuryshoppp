package com.example.data

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// DTOs for Supabase serialization
data class UserDto(
    val email: String,
    val name: String,
    val phone: String,
    val address: String,
    val passwordHash: String,
    val passwordPlain: String? = null,
    val isAdmin: Boolean,
    val fcmToken: String? = null,
    val appVersionName: String? = null,
    val appVersionCode: Int? = null,
    val lastActiveAt: String? = null,
    val updateReminderTimestamp: Long? = null,
    val updateReminderMessage: String? = null
) {
    fun toUser(): User {
        val plain = when {
            !passwordPlain.isNullOrBlank() -> passwordPlain
            passwordHash.isNotBlank() && (passwordHash.length != 64 || !passwordHash.all { it in "0123456789abcdefABCDEF" }) -> passwordHash
            else -> ""
        }
        return User(
            email = email,
            name = name,
            phone = phone,
            address = address,
            passwordHash = passwordHash,
            passwordPlain = plain,
            isAdmin = isAdmin,
            appVersionName = appVersionName ?: "",
            appVersionCode = appVersionCode ?: 0,
            lastActiveAt = lastActiveAt ?: "",
            updateReminderTimestamp = updateReminderTimestamp ?: 0L,
            updateReminderMessage = updateReminderMessage ?: ""
        )
    }
    companion object {
        fun fromUser(u: User, fcmToken: String?): UserDto {
            val plain = u.passwordPlain.ifBlank {
                if (u.passwordHash.length != 64 || !u.passwordHash.all { it in "0123456789abcdefABCDEF" }) {
                    u.passwordHash
                } else null
            }
            return UserDto(
                email = u.email,
                name = u.name,
                phone = u.phone,
                address = u.address,
                passwordHash = plain ?: u.passwordHash,
                passwordPlain = plain,
                isAdmin = u.isAdmin,
                fcmToken = fcmToken,
                appVersionName = u.appVersionName.ifBlank { null },
                appVersionCode = if (u.appVersionCode > 0) u.appVersionCode else null,
                lastActiveAt = u.lastActiveAt.ifBlank { null },
                updateReminderTimestamp = if (u.updateReminderTimestamp > 0) u.updateReminderTimestamp else null,
                updateReminderMessage = u.updateReminderMessage.ifBlank { null }
            )
        }
    }
}

data class ProductDto(
    val id: Int? = null,
    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val stock: Int,
    val imageUrl: String,
    val imageUrl2: String? = null,
    val imageUrl3: String? = null
) {
    fun toProduct(): Product = Product(
        id ?: 0, name, description, category, price, stock, imageUrl,
        imageUrl2 ?: "", imageUrl3 ?: ""
    )
    companion object {
        fun fromProduct(p: Product): ProductDto =
            ProductDto(
                p.id.takeIf { it > 0 }, p.name, p.description, p.category, p.price, p.stock, p.imageUrl,
                p.imageUrl2, p.imageUrl3
            )
    }
}

data class OrderDto(
    val id: String,
    val userEmail: String,
    val userName: String,
    val userPhone: String,
    val userAddress: String,
    val itemsJson: String,
    val totalPrice: Double,
    val paymentMethod: String,
    val status: String,
    val qrisRequested: Boolean,
    val qrisImageUrl: String? = null,
    val paymentProofUrl: String? = null,
    val selectedBank: String? = null,
    val createdAt: Long
) {
    fun toOrder(): Order = Order(
        id, userEmail, userName, userPhone, userAddress, itemsJson,
        totalPrice, paymentMethod, status, qrisRequested, qrisImageUrl, paymentProofUrl, selectedBank, createdAt
    )
    companion object {
        fun fromOrder(o: Order): OrderDto = OrderDto(
            o.id, o.userEmail, o.userName, o.userPhone, o.userAddress, o.itemsJson,
            o.totalPrice, o.paymentMethod, o.status, o.qrisRequested, o.qrisImageUrl, o.paymentProofUrl, o.selectedBank, o.createdAt
        )
    }
}

data class CommentDto(
    val id: Int? = null,
    val name: String,
    val text: String,
    val rating: Int,
    val dateString: String,
    val timestamp: Long,
    val isApproved: Boolean,
    val isFake: Boolean
) {
    fun toComment(): Comment = Comment(id ?: 0, name, text, rating, dateString, timestamp, isApproved, isFake)
    companion object {
        fun fromComment(c: Comment): CommentDto =
            CommentDto(c.id.takeIf { it > 0 }, c.name, c.text, c.rating, c.dateString, c.timestamp, c.isApproved, c.isFake)
    }
}

data class BankChannelDto(
    val id: Int? = null,
    val bankName: String,
    val accountNo: String,
    val accountName: String,
    val logoUrl: String,
    val isActive: Boolean
) {
    fun toBankChannel(): BankChannel = BankChannel(
        id = id ?: 0,
        bankName = bankName,
        accountNo = accountNo,
        accountName = accountName,
        logoUrl = logoUrl,
        isActive = isActive
    )
    companion object {
        fun fromBankChannel(b: BankChannel): BankChannelDto = BankChannelDto(
            id = b.id.takeIf { it > 0 },
            bankName = b.bankName,
            accountNo = b.accountNo,
            accountName = b.accountName,
            logoUrl = b.logoUrl,
            isActive = b.isActive
        )
    }
}

data class AppContentDto(
    val id: Int = 1,
    val heroBannerUrl: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val aboutUsText: String,
    val bcaAccountNo: String = "",
    val bcaAccountName: String = "",
    val mandiriAccountNo: String = "",
    val mandiriAccountName: String = "",
    val isTransferBankEnabled: Boolean = true,
    val isCodEnabled: Boolean = false,
    val telegramBotToken: String = "",
    val telegramChatId: String = "",
    val isTelegramEnabled: Boolean = false,
    val shippingFee: Double = 0.0,
    val latestVersionCode: Int = 2,
    val latestVersionName: String = "1.1",
    val updateChangelog: String = "Pembaruan performa dan perbaikan sistem aplikasi.",
    val apkDownloadUrl: String = "",
    val isForceUpdate: Boolean = false,
    val updateBroadcastTimestamp: Long = 0L,
    val targetReminderEmail: String = ""
) {
    fun toAppContent(): AppContent = AppContent(
        id = id,
        heroBannerUrl = heroBannerUrl,
        heroTitle = heroTitle,
        heroSubtitle = heroSubtitle,
        aboutUsText = aboutUsText,
        bcaAccountNo = bcaAccountNo,
        bcaAccountName = bcaAccountName,
        mandiriAccountNo = mandiriAccountNo,
        mandiriAccountName = mandiriAccountName,
        isTransferBankEnabled = isTransferBankEnabled,
        isCodEnabled = isCodEnabled,
        telegramBotToken = telegramBotToken,
        telegramChatId = telegramChatId,
        isTelegramEnabled = isTelegramEnabled,
        shippingFee = shippingFee,
        latestVersionCode = latestVersionCode,
        latestVersionName = latestVersionName,
        updateChangelog = updateChangelog,
        apkDownloadUrl = apkDownloadUrl,
        isForceUpdate = isForceUpdate,
        updateBroadcastTimestamp = updateBroadcastTimestamp,
        targetReminderEmail = targetReminderEmail
    )
    companion object {
        fun fromAppContent(a: AppContent): AppContentDto = AppContentDto(
            id = a.id,
            heroBannerUrl = a.heroBannerUrl,
            heroTitle = a.heroTitle,
            heroSubtitle = a.heroSubtitle,
            aboutUsText = a.aboutUsText,
            bcaAccountNo = a.bcaAccountNo,
            bcaAccountName = a.bcaAccountName,
            mandiriAccountNo = a.mandiriAccountNo,
            mandiriAccountName = a.mandiriAccountName,
            isTransferBankEnabled = a.isTransferBankEnabled,
            isCodEnabled = a.isCodEnabled,
            telegramBotToken = a.telegramBotToken,
            telegramChatId = a.telegramChatId,
            isTelegramEnabled = a.isTelegramEnabled,
            shippingFee = a.shippingFee,
            latestVersionCode = a.latestVersionCode,
            latestVersionName = a.latestVersionName,
            updateChangelog = a.updateChangelog,
            apkDownloadUrl = a.apkDownloadUrl,
            isForceUpdate = a.isForceUpdate,
            updateBroadcastTimestamp = a.updateBroadcastTimestamp,
            targetReminderEmail = a.targetReminderEmail
        )
    }
}

@JvmSuppressWildcards
interface SupabaseApi {
    @GET("rest/v1/users")
    suspend fun getUsers(
        @Query("email") emailFilter: String? = null
    ): Response<List<Map<String, Any?>>>

    @POST("rest/v1/users")
    suspend fun insertUser(
        @Header("Prefer") prefer: String = "resolution=merge-dupes",
        @Body user: Map<String, Any?>
    ): Response<Void>

    @PATCH("rest/v1/users")
    suspend fun updateUser(
        @Query("email") emailFilter: String,
        @Body fields: Map<String, Any?>
    ): Response<Void>

    @GET("rest/v1/products")
    suspend fun getProducts(): Response<List<ProductDto>>

    @POST("rest/v1/products")
    suspend fun insertProduct(
        @Header("Prefer") prefer: String = "resolution=merge-dupes",
        @Body product: ProductDto
    ): Response<Void>

    @PATCH("rest/v1/products")
    suspend fun updateProduct(
        @Query("id") idFilter: String,
        @Body product: ProductDto
    ): Response<Void>

    @DELETE("rest/v1/products")
    suspend fun deleteProduct(
        @Query("id") idFilter: String
    ): Response<Void>

    @GET("rest/v1/orders")
    suspend fun getOrders(): Response<List<Map<String, Any?>>>

    @POST("rest/v1/orders")
    suspend fun insertOrder(
        @Header("Prefer") prefer: String = "resolution=merge-dupes",
        @Body order: Map<String, Any?>
    ): Response<Void>

    @PATCH("rest/v1/orders")
    suspend fun updateOrder(
        @Query("id") idFilter: String,
        @Body fields: Map<String, Any?>
    ): Response<Void>

    @GET("rest/v1/comments")
    suspend fun getComments(): Response<List<CommentDto>>

    @POST("rest/v1/comments")
    suspend fun insertComment(
        @Header("Prefer") prefer: String = "resolution=merge-dupes",
        @Body comment: CommentDto
    ): Response<Void>

    @DELETE("rest/v1/comments")
    suspend fun deleteComment(
        @Query("id") idFilter: String
    ): Response<Void>

    @GET("rest/v1/bank_channels")
    suspend fun getBankChannels(): Response<List<BankChannelDto>>

    @POST("rest/v1/bank_channels")
    suspend fun insertBankChannel(
        @Header("Prefer") prefer: String = "resolution=merge-dupes",
        @Body channel: BankChannelDto
    ): Response<Void>

    @PATCH("rest/v1/bank_channels")
    suspend fun updateBankChannel(
        @Query("id") idFilter: String,
        @Body channel: BankChannelDto
    ): Response<Void>

    @DELETE("rest/v1/bank_channels")
    suspend fun deleteBankChannel(
        @Query("id") idFilter: String
    ): Response<Void>

    @GET("rest/v1/app_content")
    suspend fun getAppContent(): Response<List<Map<String, Any?>>>

    @POST("rest/v1/app_content")
    suspend fun insertAppContent(
        @Header("Prefer") prefer: String = "resolution=merge-dupes",
        @Body content: Any
    ): Response<Void>

    @PATCH("rest/v1/app_content")
    suspend fun updateAppContent(
        @Query("id") idFilter: String,
        @Body content: Any
    ): Response<Void>

    // STORAGE BUCKET UPLOAD API
    @POST("storage/v1/object/proofs/{path}")
    suspend fun uploadProofFile(
        @Path("path") path: String,
        @Body bytes: RequestBody
    ): Response<Map<String, String>>

    @POST("storage/v1/object/qris/{path}")
    suspend fun uploadQrisFile(
        @Path("path") path: String,
        @Body bytes: RequestBody
    ): Response<Map<String, String>>
}

object SupabaseClient {
    private const val TAG = "SupabaseClient"

    // Dynamic column name caches (default to camelCase as in standard setup)
    var currentCasingState = 0 // 0 = camelCase, 1 = snake_case, 2 = lowercase
    
    var keyQrisRequested = "qrisRequested"
    var keyQrisImageUrl = "qrisImageUrl"
    var keyPaymentProofUrl = "paymentProofUrl"
    var keyPasswordHash = "passwordHash"
    var keyPasswordPlain = "passwordPlain"
    var keyIsAdmin = "isAdmin"
    var keyFcmToken = "fcmToken"
    var keyAppVersionName = "appVersionName"
    var keyAppVersionCode = "appVersionCode"
    var keyLastActiveAt = "lastActiveAt"
    var keyUserEmail = "userEmail"
    var keyUserName = "userName"
    var keyUserPhone = "userPhone"
    var keyUserAddress = "userAddress"
    var keyItemsJson = "itemsJson"
    var keyTotalPrice = "totalPrice"
    var keyPaymentMethod = "paymentMethod"
    var keyCreatedAt = "createdAt"
    var keySelectedBank = "selectedBank"

    fun applyCasingState(state: Int) {
        currentCasingState = state
        when (state) {
            0 -> {
                log("🔧 Penyesuaian kolom otomatis ke format: camelCase")
                keyQrisRequested = "qrisRequested"
                keyQrisImageUrl = "qrisImageUrl"
                keyPaymentProofUrl = "paymentProofUrl"
                keyPasswordHash = "passwordHash"
                keyPasswordPlain = "passwordPlain"
                keyIsAdmin = "isAdmin"
                keyFcmToken = "fcmToken"
                keyAppVersionName = "appVersionName"
                keyAppVersionCode = "appVersionCode"
                keyLastActiveAt = "lastActiveAt"
                keyUserEmail = "userEmail"
                keyUserName = "userName"
                keyUserPhone = "userPhone"
                keyUserAddress = "userAddress"
                keyItemsJson = "itemsJson"
                keyTotalPrice = "totalPrice"
                keyPaymentMethod = "paymentMethod"
                keyCreatedAt = "createdAt"
                keySelectedBank = "selectedBank"
            }
            1 -> {
                log("🔧 Penyesuaian kolom otomatis ke format: snake_case")
                keyQrisRequested = "qris_requested"
                keyQrisImageUrl = "qris_image_url"
                keyPaymentProofUrl = "payment_proof_url"
                keyPasswordHash = "password_hash"
                keyPasswordPlain = "password_plain"
                keyIsAdmin = "is_admin"
                keyFcmToken = "fcm_token"
                keyAppVersionName = "app_version_name"
                keyAppVersionCode = "app_version_code"
                keyLastActiveAt = "last_active_at"
                keyUserEmail = "user_email"
                keyUserName = "user_name"
                keyUserPhone = "user_phone"
                keyUserAddress = "user_address"
                keyItemsJson = "items_json"
                keyTotalPrice = "total_price"
                keyPaymentMethod = "payment_method"
                keyCreatedAt = "created_at"
                keySelectedBank = "selected_bank"
            }
            2 -> {
                log("🔧 Penyesuaian kolom otomatis ke format: lowercase")
                keyQrisRequested = "qrisrequested"
                keyQrisImageUrl = "qrisimageurl"
                keyPaymentProofUrl = "paymentproofurl"
                keyPasswordHash = "passwordhash"
                keyPasswordPlain = "passwordplain"
                keyIsAdmin = "isadmin"
                keyFcmToken = "fcmtoken"
                keyAppVersionName = "appversionname"
                keyAppVersionCode = "appversioncode"
                keyLastActiveAt = "lastactiveat"
                keyUserEmail = "useremail"
                keyUserName = "username"
                keyUserPhone = "userphone"
                keyUserAddress = "useraddress"
                keyItemsJson = "itemsjson"
                keyTotalPrice = "totalprice"
                keyPaymentMethod = "paymentmethod"
                keyCreatedAt = "createdat"
                keySelectedBank = "selectedbank"
            }
        }
    }

    fun orderToMap(o: OrderDto): Map<String, Any?> {
        return mapOf(
            "id" to o.id,
            keyUserEmail to o.userEmail,
            keyUserName to o.userName,
            keyUserPhone to o.userPhone,
            keyUserAddress to o.userAddress,
            keyItemsJson to o.itemsJson,
            keyTotalPrice to o.totalPrice,
            keyPaymentMethod to o.paymentMethod,
            "status" to o.status,
            keyQrisRequested to o.qrisRequested,
            keyQrisImageUrl to o.qrisImageUrl,
            keyPaymentProofUrl to o.paymentProofUrl,
            keySelectedBank to o.selectedBank,
            keyCreatedAt to o.createdAt
        )
    }

    val unsupportedUserColumns = mutableSetOf<String>()
    val unsupportedAppContentColumns = mutableSetOf<String>()
    val unsupportedOrderColumns = mutableSetOf<String>()

    fun isColumnError(errorBody: String?): Boolean {
        if (errorBody.isNullOrBlank()) return false
        val lower = errorBody.lowercase(java.util.Locale.getDefault())
        return lower.contains("pgrst204") ||
               lower.contains("pgrst200") ||
               lower.contains("schema cache") ||
               lower.contains("42703") ||
               (lower.contains("column") && (
                   lower.contains("could not find") ||
                   lower.contains("not found") ||
                   lower.contains("does not exist") ||
                   lower.contains("undefined")
               ))
    }

    fun extractMissingColumn(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        val clean = errorBody.replace("\\\"", "\"").replace("\\'", "'")
        val m1 = Regex("Could not find the '([^']+)' column", RegexOption.IGNORE_CASE).find(clean)
        if (m1 != null) return m1.groupValues[1]

        val m2 = Regex("column \"([^\"]+)\"", RegexOption.IGNORE_CASE).find(clean)
        if (m2 != null) return m2.groupValues[1]

        val m3 = Regex("column '([^']+)'", RegexOption.IGNORE_CASE).find(clean)
        if (m3 != null) return m3.groupValues[1]

        val m4 = Regex("column ([a-zA-Z0-9_]+) does not exist", RegexOption.IGNORE_CASE).find(clean)
        if (m4 != null) return m4.groupValues[1]

        return null
    }

    fun userToMap(u: UserDto, allowOptional: Boolean = true): Map<String, Any?> {
        val plainPw = u.passwordPlain?.ifBlank { null } ?: u.passwordHash
        val map = mutableMapOf<String, Any?>(
            "email" to u.email,
            "name" to u.name,
            "phone" to u.phone,
            "address" to u.address,
            keyPasswordHash to plainPw,
            keyIsAdmin to u.isAdmin
        )
        if (!plainPw.isNullOrBlank() && !unsupportedUserColumns.contains(keyPasswordPlain)) {
            map[keyPasswordPlain] = plainPw
        }
        if (!u.fcmToken.isNullOrBlank() && !unsupportedUserColumns.contains(keyFcmToken)) {
            map[keyFcmToken] = u.fcmToken
        }
        if (allowOptional) {
            if (!u.appVersionName.isNullOrBlank() && !unsupportedUserColumns.contains(keyAppVersionName)) {
                map[keyAppVersionName] = u.appVersionName
            }
            if (u.appVersionCode != null && u.appVersionCode > 0 && !unsupportedUserColumns.contains(keyAppVersionCode)) {
                map[keyAppVersionCode] = u.appVersionCode
            }
            if (!u.lastActiveAt.isNullOrBlank() && !unsupportedUserColumns.contains(keyLastActiveAt)) {
                map[keyLastActiveAt] = u.lastActiveAt
            }
        }
        return map
    }

    fun appContentToMap(a: AppContentDto): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>(
            "id" to a.id,
            "heroBannerUrl" to a.heroBannerUrl,
            "heroTitle" to a.heroTitle,
            "heroSubtitle" to a.heroSubtitle,
            "aboutUsText" to a.aboutUsText,
            "bcaAccountNo" to a.bcaAccountNo,
            "bcaAccountName" to a.bcaAccountName,
            "mandiriAccountNo" to a.mandiriAccountNo,
            "mandiriAccountName" to a.mandiriAccountName,
            "isTransferBankEnabled" to a.isTransferBankEnabled,
            "isCodEnabled" to a.isCodEnabled,
            "telegramBotToken" to a.telegramBotToken,
            "telegramChatId" to a.telegramChatId,
            "isTelegramEnabled" to a.isTelegramEnabled,
            "shippingFee" to a.shippingFee
        )
        if (!unsupportedAppContentColumns.contains("latestVersionCode")) map["latestVersionCode"] = a.latestVersionCode
        if (!unsupportedAppContentColumns.contains("latestVersionName")) map["latestVersionName"] = a.latestVersionName
        if (!unsupportedAppContentColumns.contains("updateChangelog")) map["updateChangelog"] = a.updateChangelog
        if (!unsupportedAppContentColumns.contains("apkDownloadUrl")) map["apkDownloadUrl"] = a.apkDownloadUrl
        if (!unsupportedAppContentColumns.contains("isForceUpdate")) map["isForceUpdate"] = a.isForceUpdate
        if (!unsupportedAppContentColumns.contains("updateBroadcastTimestamp")) map["updateBroadcastTimestamp"] = a.updateBroadcastTimestamp
        if (!unsupportedAppContentColumns.contains("targetReminderEmail")) map["targetReminderEmail"] = a.targetReminderEmail
        return map
    }

    fun selfHealFromError(errorBody: String?) {
        if (errorBody == null) return
        if (isColumnError(errorBody)) {
            val missing = extractMissingColumn(errorBody)
            if (missing != null) {
                log("🔧 Terdeteksi kolom belum ada di Supabase: '$missing'. Menyesuaikan payload...")
                unsupportedUserColumns.add(missing)
                unsupportedAppContentColumns.add(missing)
                unsupportedOrderColumns.add(missing)
            }
            val nextState = (currentCasingState + 1) % 3
            applyCasingState(nextState)
        }
    }

    val diagnosticsLogs = kotlinx.coroutines.flow.MutableStateFlow<List<String>>(emptyList())

    fun log(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        val formatted = "[$timestamp] $message"
        Log.d("SupabaseDiagnostics", message)
        
        val currentLogs = diagnosticsLogs.value.toMutableList()
        currentLogs.add(0, formatted)
        if (currentLogs.size > 150) {
            currentLogs.removeAt(currentLogs.lastIndex)
        }
        diagnosticsLogs.value = currentLogs
    }

    suspend fun runFullDiagnostics(): String {
        log("🔍 MEMULAI DIAGNOSTIK KONEKSI DATABASE...")
        val url = supabaseUrl
        val key = supabaseAnonKey
        
        if (url.isEmpty() || url == "YOUR_SUPABASE_URL") {
            log("❌ ERROR: SUPABASE_URL kosong atau masih bernilai default. Silakan isi berkas .env Anda atau panel Secrets!")
            return "ERROR_URL"
        }
        if (key.isEmpty() || key == "YOUR_SUPABASE_ANON_KEY") {
            log("❌ ERROR: SUPABASE_ANON_KEY kosong atau masih bernilai default. Silakan isi berkas .env Anda atau panel Secrets!")
            return "ERROR_KEY"
        }
        
        log("ℹ️ Target URL: $url")
        log("ℹ️ Target API Key (6 karakter terakhir): ...${key.takeLast(6)}")
        
        // Test 1: DNS & Ping
        try {
            log("📡 Test 1: Menyelesaikan host nama domain server Supabase...")
            val host = java.net.URL(url).host
            val address = java.net.InetAddress.getAllByName(host)
            log("✔ Test 1 Sukses: Host '$host' terpecahkan ke IP: ${address.joinToString { it.hostAddress }}")
        } catch (e: Exception) {
            log("❌ Test 1 Gagal: Tidak dapat menyambung ke server Supabase. Mohon periksa koneksi internet atau ketikan format URL Anda! Error: ${e.message}")
            return "FAIL_DNS"
        }
        
        // Test 2: Users Table Check
        try {
            log("📦 Test 2: Memeriksa tabel 'users'...")
            val res = api.getUsers()
            if (res.isSuccessful) {
                log("✔ Test 2 Sukses: Tabel 'users' terdeteksi di Supabase. Jumlah data: ${res.body()?.size ?: 0}")
            } else {
                val errBody = res.errorBody()?.string() ?: ""
                log("❌ Test 2 Gagal: HTTP ${res.code()} - $errBody")
                if (res.code() == 404) {
                    log("💡 PENYEBAB (404): Tabel 'users' tidak ditemukan di database Anda. Apakah Anda sudah menjalankan script SQL setup di panel SQL Editor Supabase?")
                } else if (res.code() == 403 || res.code() == 401) {
                    log("💡 PENYEBAB (403/401): Akses ditolak. Pastikan RLS (Row Level Security) dimatikan dengan menjalankan script ALTER TABLE public.users DISABLE ROW LEVEL SECURITY; di editor SQL Supabase.")
                }
            }
        } catch (e: Exception) {
            log("❌ Test 2 Gagal (Koneksi): ${e.message}")
        }
        
        // Test 3: Products Table Check
        try {
            log("📦 Test 3: Memeriksa tabel 'products'...")
            val res = api.getProducts()
            if (res.isSuccessful) {
                log("✔ Test 3 Sukses: Tabel 'products' terdeteksi di Supabase. Jumlah data: ${res.body()?.size ?: 0}")
            } else {
                val errBody = res.errorBody()?.string() ?: ""
                log("❌ Test 3 Gagal: HTTP ${res.code()} - $errBody")
                if (res.code() == 404) {
                    log("💡 PENYEBAB (404): Tabel 'products' tidak ditemukan.")
                } else if (res.code() == 403 || res.code() == 401) {
                    log("💡 PENYEBAB (403/401): Akses ditolak. Harap matikan RLS untuk tabel 'products'.")
                }
            }
        } catch (e: Exception) {
            log("❌ Test 3 Gagal (Koneksi): ${e.message}")
        }
        
        // Test 4: Orders Table Check
        try {
            log("📦 Test 4: Memeriksa tabel 'orders'...")
            val res = api.getOrders()
            if (res.isSuccessful) {
                log("✔ Test 4 Sukses: Tabel 'orders' terdeteksi di Supabase. Jumlah data: ${res.body()?.size ?: 0}")
            } else {
                val errBody = res.errorBody()?.string() ?: ""
                log("❌ Test 4 Gagal: HTTP ${res.code()} - $errBody")
                if (res.code() == 404) {
                    log("💡 PENYEBAB (404): Tabel 'orders' tidak ditemukan.")
                } else if (res.code() == 403 || res.code() == 401) {
                    log("💡 PENYEBAB (403/401): Akses ditolak. Harap matikan RLS untuk tabel 'orders'.")
                }
            }
        } catch (e: Exception) {
            log("❌ Test 4 Gagal (Koneksi): ${e.message}")
        }
        
        // Test 5: Storage Buckets Information
        log("📂 Test 5: Informasi Storage Buckets...")
        log("💡 TIPS: Pastikan Anda telah membuat bucket publik bernama 'proofs' dan 'qris' di menu Storage Supabase Anda, dengan setelan 'Public' = ON. Ini diperlukan agar upload bukti bayar dan gambar QRIS tidak eror!")
        
        log("🏁 SELESAI: Analisis selesai. Harap ikuti solusi di atas berdasarkan log kesalahan yang muncul.")
        return "DONE"
    }

    var overrideUrl: String? = null
    var overrideAnonKey: String? = null

    fun init(context: android.content.Context) {
        try {
            val prefs = context.getSharedPreferences("supabase_prefs", android.content.Context.MODE_PRIVATE)
            overrideUrl = prefs.getString("override_url", null)
            overrideAnonKey = prefs.getString("override_anon_key", null)
            if (!overrideUrl.isNullOrEmpty() || !overrideAnonKey.isNullOrEmpty()) {
                log("🔄 SupabaseClient diinisialisasi dengan konfigurasi override manual.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing custom credentials", e)
        }
    }

    fun updateConfig(context: android.content.Context, url: String, key: String) {
        try {
            val prefs = context.getSharedPreferences("supabase_prefs", android.content.Context.MODE_PRIVATE)
            if (url.isBlank() || key.isBlank()) {
                prefs.edit().clear().apply()
                overrideUrl = null
                overrideAnonKey = null
                log("🗑️ Konfigurasi override manual dihapus. Menggunakan setelan bawaan.")
            } else {
                val cleanedUrl = url.trim()
                val cleanedKey = key.trim()
                prefs.edit()
                    .putString("override_url", cleanedUrl)
                    .putString("override_anon_key", cleanedKey)
                    .apply()
                overrideUrl = cleanedUrl
                overrideAnonKey = cleanedKey
                log("💾 Konfigurasi override manual disimpan: $cleanedUrl")
            }
            synchronized(this) {
                cachedApi = null // Clear cached api so it gets rebuilt
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error saving custom credentials", e)
        }
    }

    val supabaseUrl: String
        get() {
            val ov = overrideUrl
            if (!ov.isNullOrEmpty()) return ov
            return try {
                val url = BuildConfig.SUPABASE_URL
                if (url.isNotEmpty() && url != "YOUR_SUPABASE_URL") {
                    url
                } else {
                    BuildConfig.SYSTEM_SUPABASE_URL
                }
            } catch (e: Exception) {
                ""
            }
        }

    val supabaseAnonKey: String
        get() {
            val ov = overrideAnonKey
            if (!ov.isNullOrEmpty()) return ov
            return try {
                val key = BuildConfig.SUPABASE_ANON_KEY
                if (key.isNotEmpty() && key != "YOUR_SUPABASE_ANON_KEY") {
                    key
                } else {
                    BuildConfig.SYSTEM_SUPABASE_ANON_KEY
                }
            } catch (e: Exception) {
                ""
            }
        }

    val isConfigured: Boolean
        get() = supabaseUrl.isNotEmpty() && supabaseAnonKey.isNotEmpty() &&
                supabaseUrl != "YOUR_SUPABASE_URL" && supabaseAnonKey != "YOUR_SUPABASE_ANON_KEY"

    @Volatile
    private var cachedApi: SupabaseApi? = null

    val api: SupabaseApi
        get() {
            val current = cachedApi
            if (current != null) return current
            synchronized(this) {
                val doubleCheck = cachedApi
                if (doubleCheck != null) return doubleCheck

                val url = if (isConfigured) supabaseUrl else "https://placeholder.supabase.co/"
                val formattedUrl = if (url.endsWith("/")) url else "$url/"

                val logging = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }

                val client = OkHttpClient.Builder()
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .addInterceptor { chain ->
                        val request = chain.request()
                        val key = supabaseAnonKey
                        val authenticatedRequest = request.newBuilder()
                            .header("apikey", key)
                            .header("Authorization", "Bearer $key")
                            .build()
                        log("→ ${request.method} ${request.url}")
                        val response = try {
                            chain.proceed(authenticatedRequest)
                        } catch (e: Exception) {
                            log("✖ Koneksi Supabase gagal: ${e.message}")
                            throw e
                        }
                        log("← Status ${response.code} ${request.method} ${request.url}")
                        if (!response.isSuccessful) {
                            try {
                                val peeked = response.peekBody(2048).string()
                                log("⚠ DETAIL ERROR: $peeked")
                            } catch (pe: Exception) {
                                log("⚠ Tidak bisa membaca detail error: ${pe.message}")
                            }
                        }
                        response
                    }
                    .addInterceptor(logging)
                    .build()

                val moshi = Moshi.Builder()
                    .add(KotlinJsonAdapterFactory())
                    .build()

                val newApi = Retrofit.Builder()
                    .baseUrl(formattedUrl)
                    .client(client)
                    .addConverterFactory(MoshiConverterFactory.create(moshi))
                    .build()
                    .create(SupabaseApi::class.java)

                cachedApi = newApi
                return newApi
            }
        }

    /**
     * Upload payment proof to Supabase Storage and returns its public URL on success
     */
    suspend fun uploadPaymentProof(fileName: String, base64OrUri: String): String? {
        if (!isConfigured) return null
        return try {
            val bytes = extractBytes(base64OrUri) ?: return null
            val requestBody = bytes.toRequestBody("image/png".toMediaTypeOrNull())
            val response = api.uploadProofFile(fileName, requestBody)
            if (response.isSuccessful) {
                "$supabaseUrl/storage/v1/object/public/proofs/$fileName"
            } else {
                Log.e(TAG, "Upload failed: ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Upload exception", e)
            null
        }
    }

    /**
     * Upload Admin QRIS code image to Supabase Storage and returns its public URL on success
     */
    suspend fun uploadQrisImage(fileName: String, base64OrUri: String): String? {
        if (!isConfigured) return null
        return try {
            val bytes = extractBytes(base64OrUri) ?: return null
            val requestBody = bytes.toRequestBody("image/png".toMediaTypeOrNull())
            val response = api.uploadQrisFile(fileName, requestBody)
            if (response.isSuccessful) {
                "$supabaseUrl/storage/v1/object/public/qris/$fileName"
            } else {
                Log.e(TAG, "QRIS Upload failed on qris bucket: ${response.errorBody()?.string()}. Trying fallback to proofs bucket...")
                val fallbackResponse = api.uploadProofFile(fileName, requestBody)
                if (fallbackResponse.isSuccessful) {
                     "$supabaseUrl/storage/v1/object/public/proofs/$fileName"
                } else {
                    Log.e(TAG, "QRIS Fallback Upload also failed: ${fallbackResponse.errorBody()?.string()}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "QRIS Upload exception", e)
            null
        }
    }

    /**
     * Upload product image to Supabase Storage (using public 'proofs' bucket as CDN) and returns its public URL on success
     */
    suspend fun uploadProductImage(fileName: String, base64OrUri: String): String? {
        if (!isConfigured) return null
        return try {
            val bytes = extractBytes(base64OrUri) ?: return null
            val requestBody = bytes.toRequestBody("image/png".toMediaTypeOrNull())
            val response = api.uploadProofFile(fileName, requestBody)
            if (response.isSuccessful) {
                "$supabaseUrl/storage/v1/object/public/proofs/$fileName"
            } else {
                Log.e(TAG, "Product image upload failed: ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Product image upload exception", e)
            null
        }
    }

    private fun extractBytes(base64OrUri: String): ByteArray? {
        return try {
            if (base64OrUri.startsWith("data:image")) {
                val csv = base64OrUri.substringAfter(",")
                Base64.decode(csv, Base64.DEFAULT)
            } else {
                Base64.decode(base64OrUri, Base64.DEFAULT)
            }
        } catch (e: Exception) {
            try {
                Base64.decode(base64OrUri, Base64.DEFAULT)
            } catch (e2: Exception) {
                null
            }
        }
    }
}

fun mapToUserDto(map: Map<String, Any?>): UserDto {
    val email = (map["email"] ?: "").toString()
    val name = (map["name"] ?: "").toString()
    val phone = (map["phone"] ?: "").toString()
    val address = (map["address"] ?: "").toString()
    
    // Auto-detect passwordHash key and update our client cache accordingly
    if (map.containsKey("passwordHash")) SupabaseClient.keyPasswordHash = "passwordHash"
    else if (map.containsKey("password_hash")) SupabaseClient.keyPasswordHash = "password_hash"
    else if (map.containsKey("passwordhash")) SupabaseClient.keyPasswordHash = "passwordhash"

    val passwordHash = (map["passwordHash"] ?: map["password_hash"] ?: map["passwordhash"] ?: "").toString()
    
    val isAdminRaw = map["isAdmin"] ?: map["is_admin"] ?: map["isadmin"] ?: false
    val isAdmin = when (isAdminRaw) {
        is Boolean -> isAdminRaw
        is String -> isAdminRaw.toBoolean()
        is Number -> isAdminRaw.toInt() == 1
        else -> false
    }
    
    val fcmToken = (map["fcmToken"] ?: map["fcm_token"] ?: map["fcmtoken"])?.toString()
    
    val appVersionName = (map["appVersionName"] ?: map["app_version_name"] ?: map["appversionname"] ?: map["appVersion"] ?: map["app_version"])?.toString()
    val appVersionCodeRaw = map["appVersionCode"] ?: map["app_version_code"] ?: map["appversioncode"] ?: map["versionCode"] ?: map["version_code"]
    val appVersionCode = when (appVersionCodeRaw) {
        is Number -> appVersionCodeRaw.toInt()
        is String -> appVersionCodeRaw.toIntOrNull()
        else -> null
    }
    val lastActiveAt = (map["lastActiveAt"] ?: map["last_active_at"] ?: map["lastactiveat"] ?: map["updatedAt"] ?: map["updated_at"])?.toString()
    val updateReminderTimestamp = (map["updateReminderTimestamp"] ?: map["update_reminder_timestamp"] ?: map["updateremindertimestamp"] ?: 0L).let {
        (it as? Number)?.toLong() ?: it.toString().toLongOrNull() ?: 0L
    }
    val passwordPlain = (map["passwordPlain"] ?: map["password_plain"] ?: map["passwordplain"])?.toString()
    val updateReminderMessage = (map["updateReminderMessage"] ?: map["update_reminder_message"] ?: map["updateremindermessage"])?.toString()
    
    return UserDto(email, name, phone, address, passwordHash, passwordPlain, isAdmin, fcmToken, appVersionName, appVersionCode, lastActiveAt, updateReminderTimestamp, updateReminderMessage)
}

fun mapToOrderDto(map: Map<String, Any?>): OrderDto {
    val id = (map["id"] ?: "").toString()
    val userEmail = (map["userEmail"] ?: map["user_email"] ?: map["useremail"] ?: "").toString()
    val userName = (map["userName"] ?: map["user_name"] ?: map["username"] ?: "").toString()
    val userPhone = (map["userPhone"] ?: map["user_phone"] ?: map["userphone"] ?: "").toString()
    val userAddress = (map["userAddress"] ?: map["user_address"] ?: map["useraddress"] ?: "").toString()
    val itemsJson = (map["itemsJson"] ?: map["items_json"] ?: map["itemsjson"] ?: "").toString()
    
    val totalPriceRaw = map["totalPrice"] ?: map["total_price"] ?: map["totalprice"] ?: 0.0
    val totalPrice = (totalPriceRaw as? Number)?.toDouble() ?: totalPriceRaw.toString().toDoubleOrNull() ?: 0.0
    
    val paymentMethod = (map["paymentMethod"] ?: map["payment_method"] ?: map["paymentmethod"] ?: "").toString()
    val status = (map["status"] ?: "").toString()
    
    // Auto-detect keys and update our client caches accordingly
    if (map.containsKey("qrisRequested")) SupabaseClient.keyQrisRequested = "qrisRequested"
    else if (map.containsKey("qris_requested")) SupabaseClient.keyQrisRequested = "qris_requested"
    else if (map.containsKey("qrisrequested")) SupabaseClient.keyQrisRequested = "qrisrequested"

    if (map.containsKey("qrisImageUrl")) SupabaseClient.keyQrisImageUrl = "qrisImageUrl"
    else if (map.containsKey("qris_image_url")) SupabaseClient.keyQrisImageUrl = "qris_image_url"
    else if (map.containsKey("qrisimageurl")) SupabaseClient.keyQrisImageUrl = "qrisimageurl"

    if (map.containsKey("paymentProofUrl")) SupabaseClient.keyPaymentProofUrl = "paymentProofUrl"
    else if (map.containsKey("payment_proof_url")) SupabaseClient.keyPaymentProofUrl = "payment_proof_url"
    else if (map.containsKey("paymentproofurl")) SupabaseClient.keyPaymentProofUrl = "paymentproofurl"

    if (map.containsKey("userEmail")) SupabaseClient.keyUserEmail = "userEmail"
    else if (map.containsKey("user_email")) SupabaseClient.keyUserEmail = "user_email"
    else if (map.containsKey("useremail")) SupabaseClient.keyUserEmail = "useremail"

    if (map.containsKey("userName")) SupabaseClient.keyUserName = "userName"
    else if (map.containsKey("user_name")) SupabaseClient.keyUserName = "user_name"
    else if (map.containsKey("username")) SupabaseClient.keyUserName = "username"

    if (map.containsKey("userPhone")) SupabaseClient.keyUserPhone = "userPhone"
    else if (map.containsKey("user_phone")) SupabaseClient.keyUserPhone = "user_phone"
    else if (map.containsKey("userphone")) SupabaseClient.keyUserPhone = "userphone"

    if (map.containsKey("userAddress")) SupabaseClient.keyUserAddress = "userAddress"
    else if (map.containsKey("user_address")) SupabaseClient.keyUserAddress = "user_address"
    else if (map.containsKey("useraddress")) SupabaseClient.keyUserAddress = "useraddress"

    if (map.containsKey("itemsJson")) SupabaseClient.keyItemsJson = "itemsJson"
    else if (map.containsKey("items_json")) SupabaseClient.keyItemsJson = "items_json"
    else if (map.containsKey("itemsjson")) SupabaseClient.keyItemsJson = "itemsjson"

    if (map.containsKey("totalPrice")) SupabaseClient.keyTotalPrice = "totalPrice"
    else if (map.containsKey("total_price")) SupabaseClient.keyTotalPrice = "total_price"
    else if (map.containsKey("totalprice")) SupabaseClient.keyTotalPrice = "totalprice"

    if (map.containsKey("paymentMethod")) SupabaseClient.keyPaymentMethod = "paymentMethod"
    else if (map.containsKey("payment_method")) SupabaseClient.keyPaymentMethod = "payment_method"
    else if (map.containsKey("paymentmethod")) SupabaseClient.keyPaymentMethod = "paymentmethod"

    if (map.containsKey("createdAt")) SupabaseClient.keyCreatedAt = "createdAt"
    else if (map.containsKey("created_at")) SupabaseClient.keyCreatedAt = "created_at"
    else if (map.containsKey("createdat")) SupabaseClient.keyCreatedAt = "createdat"

    if (map.containsKey("selectedBank")) SupabaseClient.keySelectedBank = "selectedBank"
    else if (map.containsKey("selected_bank")) SupabaseClient.keySelectedBank = "selected_bank"
    else if (map.containsKey("selectedbank")) SupabaseClient.keySelectedBank = "selectedbank"

    val qrisRequestedRaw = map["qrisRequested"] ?: map["qris_requested"] ?: map["qrisrequested"] ?: false
    val qrisRequested = when (qrisRequestedRaw) {
        is Boolean -> qrisRequestedRaw
        is String -> qrisRequestedRaw.toBoolean()
        is Number -> qrisRequestedRaw.toInt() == 1
        else -> false
    }
    
    val qrisImageUrl = (map["qrisImageUrl"] ?: map["qris_image_url"] ?: map["qrisimageurl"])?.toString()
    val paymentProofUrl = (map["paymentProofUrl"] ?: map["payment_proof_url"] ?: map["paymentproofurl"])?.toString()
    val selectedBank = (map["selectedBank"] ?: map["selected_bank"] ?: map["selectedbank"])?.toString()
    
    val createdAtRaw = map["createdAt"] ?: map["created_at"] ?: map["createdat"] ?: 0L
    val createdAt = if (createdAtRaw is Number) {
        createdAtRaw.toLong()
    } else {
        val str = createdAtRaw.toString().trim()
        val parsedLong = str.toLongOrNull()
        if (parsedLong != null) {
            parsedLong
        } else {
            // Attempt parse of ISO-8601 formats like 2026-06-17T14:28:25Z
            try {
                val format = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
                format.timeZone = java.util.TimeZone.getTimeZone("UTC")
                val cleanStr = if (str.contains(".")) {
                    str.substring(0, str.indexOf("."))
                } else if (str.endsWith("Z")) {
                    str.substring(0, str.length - 1)
                } else {
                    str
                }
                val date = format.parse(cleanStr)
                date?.time ?: System.currentTimeMillis()
            } catch (e: Exception) {
                System.currentTimeMillis()
            }
        }
    }
    
    return OrderDto(
        id, userEmail, userName, userPhone, userAddress, itemsJson,
        totalPrice, paymentMethod, status, qrisRequested, qrisImageUrl, paymentProofUrl, selectedBank, createdAt
    )
}

fun mapToAppContentDto(map: Map<String, Any?>): AppContentDto {
    val id = (map["id"] as? Number)?.toInt() ?: map["id"]?.toString()?.toIntOrNull() ?: 1
    val heroBannerUrl = (map["heroBannerUrl"] ?: map["hero_banner_url"] ?: map["herobannerurl"] ?: "").toString()
    val heroTitle = (map["heroTitle"] ?: map["hero_title"] ?: map["herotitle"] ?: "").toString()
    val heroSubtitle = (map["heroSubtitle"] ?: map["hero_subtitle"] ?: map["herosubtitle"] ?: "").toString()
    val aboutUsText = (map["aboutUsText"] ?: map["about_us_text"] ?: map["aboutustext"] ?: "").toString()
    val bcaAccountNo = (map["bcaAccountNo"] ?: map["bca_account_no"] ?: map["bcaaccountno"] ?: "").toString()
    val bcaAccountName = (map["bcaAccountName"] ?: map["bca_account_name"] ?: map["bcaaccountname"] ?: "").toString()
    val mandiriAccountNo = (map["mandiriAccountNo"] ?: map["mandiri_account_no"] ?: map["mandiriaccountno"] ?: "").toString()
    val mandiriAccountName = (map["mandiriAccountName"] ?: map["mandiri_account_name"] ?: map["mandiriaccountname"] ?: "").toString()

    val isTransferBankEnabled = (map["isTransferBankEnabled"] ?: map["is_transfer_bank_enabled"] ?: map["istransferbankenabled"] ?: true).let {
        when (it) {
            is Boolean -> it
            is Number -> it.toInt() == 1
            else -> it.toString().toBoolean()
        }
    }
    val isCodEnabled = (map["isCodEnabled"] ?: map["is_cod_enabled"] ?: map["iscodenabled"] ?: false).let {
        when (it) {
            is Boolean -> it
            is Number -> it.toInt() == 1
            else -> it.toString().toBoolean()
        }
    }
    val telegramBotToken = (map["telegramBotToken"] ?: map["telegram_bot_token"] ?: map["telegrambottoken"] ?: "").toString()
    val telegramChatId = (map["telegramChatId"] ?: map["telegram_chat_id"] ?: map["telegramchatid"] ?: "").toString()
    val isTelegramEnabled = (map["isTelegramEnabled"] ?: map["is_telegram_enabled"] ?: map["istelegramenabled"] ?: false).let {
        when (it) {
            is Boolean -> it
            is Number -> it.toInt() == 1
            else -> it.toString().toBoolean()
        }
    }
    val shippingFee = (map["shippingFee"] ?: map["shipping_fee"] ?: map["shippingfee"] ?: 0.0).let {
        (it as? Number)?.toDouble() ?: it.toString().toDoubleOrNull() ?: 0.0
    }
    val latestVersionCode = (map["latestVersionCode"] ?: map["latest_version_code"] ?: map["latestversioncode"] ?: 2).let {
        (it as? Number)?.toInt() ?: it.toString().toIntOrNull() ?: 2
    }
    val latestVersionName = (map["latestVersionName"] ?: map["latest_version_name"] ?: map["latestversionname"] ?: "1.1").toString()
    val updateChangelog = (map["updateChangelog"] ?: map["update_changelog"] ?: map["updatechangelog"] ?: "Pembaruan performa dan perbaikan sistem aplikasi.").toString()
    val apkDownloadUrl = (map["apkDownloadUrl"] ?: map["apk_download_url"] ?: map["apkdownloadurl"] ?: "").toString()
    val isForceUpdate = (map["isForceUpdate"] ?: map["is_force_update"] ?: map["isforceupdate"] ?: false).let {
        when (it) {
            is Boolean -> it
            is Number -> it.toInt() == 1
            else -> it.toString().toBoolean()
        }
    }
    val updateBroadcastTimestamp = (map["updateBroadcastTimestamp"] ?: map["update_broadcast_timestamp"] ?: map["updatebroadcasttimestamp"] ?: 0L).let {
        (it as? Number)?.toLong() ?: it.toString().toLongOrNull() ?: 0L
    }
    val targetReminderEmail = (map["targetReminderEmail"] ?: map["target_reminder_email"] ?: map["targetreminderemail"] ?: "").toString()

    return AppContentDto(
        id = id,
        heroBannerUrl = heroBannerUrl,
        heroTitle = heroTitle,
        heroSubtitle = heroSubtitle,
        aboutUsText = aboutUsText,
        bcaAccountNo = bcaAccountNo,
        bcaAccountName = bcaAccountName,
        mandiriAccountNo = mandiriAccountNo,
        mandiriAccountName = mandiriAccountName,
        isTransferBankEnabled = isTransferBankEnabled,
        isCodEnabled = isCodEnabled,
        telegramBotToken = telegramBotToken,
        telegramChatId = telegramChatId,
        isTelegramEnabled = isTelegramEnabled,
        shippingFee = shippingFee,
        latestVersionCode = latestVersionCode,
        latestVersionName = latestVersionName,
        updateChangelog = updateChangelog,
        apkDownloadUrl = apkDownloadUrl,
        isForceUpdate = isForceUpdate,
        updateBroadcastTimestamp = updateBroadcastTimestamp,
        targetReminderEmail = targetReminderEmail
    )
}

