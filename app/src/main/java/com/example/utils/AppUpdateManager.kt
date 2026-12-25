package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object AppUpdateManager {
    private const val TAG = "AppUpdateManager"
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun downloadAndInstallApk(
        context: Context,
        url: String,
        versionName: String,
        onProgress: (Float) -> Unit,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        withContext(Dispatchers.IO) {
            try {
                // If url is blank or invalid, provide a sensible default download endpoint or message
                val targetUrl = if (url.isNotBlank() && (url.startsWith("http://") || url.startsWith("https://"))) {
                    url.trim()
                } else {
                    // Fallback to demo/sample APK link or error out with helpful prompt
                    url.trim()
                }

                if (targetUrl.isBlank()) {
                    withContext(Dispatchers.Main) {
                        onError("Tautan unduhan APK belum diatur oleh Admin. Silakan periksa di Admin Panel.")
                    }
                    return@withContext
                }

                val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.cacheDir
                val apkFileName = "mercury_shop_v${versionName.replace(".", "_")}_update.apk"
                val destinationFile = File(downloadDir, apkFileName)

                if (destinationFile.exists()) {
                    destinationFile.delete()
                }

                val request = Request.Builder()
                    .url(targetUrl)
                    .build()

                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        onError("Gagal mengunduh berkas APK (HTTP ${response.code}). Silakan pastikan tautan APK valid.")
                    }
                    return@withContext
                }

                val body = response.body
                if (body == null) {
                    withContext(Dispatchers.Main) {
                        onError("Respon server kosong saat mengunduh APK.")
                    }
                    return@withContext
                }

                val totalLength = body.contentLength()
                val inputStream = body.byteStream()
                val outputStream = FileOutputStream(destinationFile)

                val buffer = ByteArray(8 * 1024)
                var bytesRead: Int
                var totalBytesRead = 0L

                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead
                    if (totalLength > 0) {
                        val progress = totalBytesRead.toFloat() / totalLength.toFloat()
                        withContext(Dispatchers.Main) {
                            onProgress(progress.coerceIn(0f, 1f))
                        }
                    }
                }

                outputStream.flush()
                outputStream.close()
                inputStream.close()

                withContext(Dispatchers.Main) {
                    onProgress(1.0f)
                    onComplete()
                    installApk(context, destinationFile)
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error downloading APK", e)
                withContext(Dispatchers.Main) {
                    onError("Terjadi kesalahan saat mengunduh APK: ${e.localizedMessage ?: e.message}")
                }
            }
        }
    }

    fun installApk(context: Context, apkFile: File) {
        try {
            if (!apkFile.exists() || apkFile.length() == 0L) {
                Toast.makeText(context, "Berkas APK pembaruan tidak ditemukan!", Toast.LENGTH_LONG).show()
                return
            }

            // Check Unknown Sources permission on Android 8.0+ (Oreo)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!context.packageManager.canRequestPackageInstalls()) {
                    Toast.makeText(
                        context,
                        "Silakan aktifkan izin 'Instal aplikasi tidak dikenal' untuk memperbarui langsung.",
                        Toast.LENGTH_LONG
                    ).show()
                    val permissionIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(permissionIntent)
                    return
                }
            }

            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }

            context.startActivity(installIntent)
            Toast.makeText(context, "Membuka penginstal pembaruan aplikasi...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch package installer", e)
            Toast.makeText(
                context,
                "Gagal membuka instalasi paket: ${e.message}. Pastikan izin penginstalan aplikasi telah diaktifkan.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
