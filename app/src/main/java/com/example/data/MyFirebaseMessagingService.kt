package com.example.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_SERVICE", "Refreshed token: $token")
        // Save token locally
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("fcm_token", token).apply()
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM_SERVICE", "Message received from: ${remoteMessage.from}")

        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "Kimia Makmur Jaya"
        val body = remoteMessage.notification?.body ?: remoteMessage.data["body"] ?: "Perubahan status transaksi baru"

        sendNotification(this, title, body)
    }

    companion object {
        fun sendNotification(context: Context, title: String, messageBody: String) {
            try {
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channelId = "kimia_makmur_jaya_alerts_v1"
                val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val channel = NotificationChannel(
                        channelId,
                        "Kimia Makmur Jaya Notifikasi",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Notifikasi transaksi, status pembaruan aplikasi dan pengingat"
                        enableLights(true)
                        enableVibration(true)
                        vibrationPattern = longArrayOf(0, 500, 200, 500)
                        lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                        val audioAttributes = android.media.AudioAttributes.Builder()
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                            .build()
                        setSound(defaultSoundUri, audioAttributes)
                    }
                    notificationManager.createNotificationChannel(channel)
                }

                val intent = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                val pendingIntent = PendingIntent.getActivity(
                    context, (System.currentTimeMillis() % 100000).toInt(), intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )

                val notificationBuilder = NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(com.example.R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(messageBody)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(messageBody))
                    .setAutoCancel(true)
                    .setSound(defaultSoundUri)
                    .setVibrate(longArrayOf(0, 500, 200, 500))
                    .setContentIntent(pendingIntent)
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

                val notificationId = (System.currentTimeMillis() % 100000).toInt()
                notificationManager.notify(notificationId, notificationBuilder.build())
                Log.d("FCM_SERVICE", "Notification successfully posted: id=$notificationId, title=$title")
            } catch (e: Exception) {
                Log.e("FCM_SERVICE", "Failed to send notification", e)
            }
        }
    }
}
