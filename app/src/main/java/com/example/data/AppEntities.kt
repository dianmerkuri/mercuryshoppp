package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.security.MessageDigest

// Password Hashing helper (SHA-256)
fun hashPassword(password: String): String {
    return try {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        hash.joinToString("") { "%02x".format(it) }
    } catch (e: Exception) {
        password // Fallback in case of absolute failure, though SHA-256 is standard on Android
    }
}

// XSS Sanitization helper
fun sanitizeInput(input: String): String {
    return input
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#x27;")
        .replace("&", "&amp;")
        .trim()
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey val email: String,
    val name: String,
    val phone: String,
    val address: String,
    val passwordHash: String,
    val passwordPlain: String = "",
    val isAdmin: Boolean = false,
    val appVersionName: String = "",
    val appVersionCode: Int = 0,
    val lastActiveAt: String = "",
    val updateReminderTimestamp: Long = 0L,
    val updateReminderMessage: String = ""
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // e.g. "Elektronik", "Audio", "Fashion"
    val price: Double,
    val stock: Int,
    val imageUrl: String,
    val imageUrl2: String = "",
    val imageUrl3: String = ""
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val id: String, // e.g. "#ord-4a63e9b7"
    val userEmail: String,
    val userName: String,
    val userPhone: String,
    val userAddress: String,
    val itemsJson: String, // JSON representation of simple order items for flexibility
    val totalPrice: Double,
    val paymentMethod: String, // "Transfer Bank" or "COD"
    val status: String, // "Pending", "Dibayar", "Dikirim", "Selesai"
    val qrisRequested: Boolean = false,
    val qrisImageUrl: String? = null,
    val paymentProofUrl: String? = null,
    val selectedBank: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val text: String,
    val rating: Int, // 1 to 5
    val dateString: String, // exact formatted timestamp
    val timestamp: Long = System.currentTimeMillis(),
    val isApproved: Boolean = false,
    val isFake: Boolean = false // user generated reviews (Approved by Admin) vs Fake Review form
)

@Entity(tableName = "app_content")
data class AppContent(
    @PrimaryKey val id: Int = 1,
    val heroBannerUrl: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val aboutUsText: String,
    val bcaAccountNo: String = "1234567890",
    val bcaAccountName: String = "PT Kimia Makmur Jaya",
    val mandiriAccountNo: String = "1370098765432",
    val mandiriAccountName: String = "PT Kimia Makmur Jaya",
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
)

@Entity(tableName = "email_logs")
data class EmailLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recipient: String,
    val subject: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "bank_channels")
data class BankChannel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bankName: String,
    val accountNo: String,
    val accountName: String,
    val logoUrl: String = "",
    val isActive: Boolean = true
)