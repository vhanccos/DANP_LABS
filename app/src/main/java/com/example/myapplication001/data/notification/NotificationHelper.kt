package com.example.myapplication001.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.myapplication001.MainActivity

data class NotificationContent(
    val type: String,
    val title: String,
    val body: String,
    val navigateTo: String
)

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "ecommerce_notifications"
        const val CHANNEL_NAME = "Notificaciones de la Tienda"
        const val TAG = "NotificationHelper"

        // Tipos de notificación
        const val TYPE_NEW_PRODUCT = "new_product"
        const val TYPE_SPECIAL_OFFER = "special_offer"
        const val TYPE_PRICE_DROP = "price_drop"

        // Intent extras
        const val EXTRA_NAV_ROUTE = "navigation_route"
        const val EXTRA_NOTIFICATION_TYPE = "notification_type"
    }

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para notificaciones del e-commerce"
                enableVibration(true)
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "createNotificationChannel: canal creado exitosamente")
        }
    }

    fun getFCMToken() {
        com.google.firebase.messaging.FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "FCM Token: ${task.result}")
                } else {
                    Log.w(TAG, "Error al obtener FCM Token", task.exception)
                }
            }
    }

    fun showNotification(notification: NotificationContent) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_ROUTE, notification.navigateTo)
            putExtra(EXTRA_NOTIFICATION_TYPE, notification.type)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val iconRes = when (notification.type) {
            TYPE_NEW_PRODUCT -> android.R.drawable.ic_dialog_info
            TYPE_SPECIAL_OFFER -> android.R.drawable.ic_dialog_alert
            TYPE_PRICE_DROP -> android.R.drawable.ic_dialog_info
            else -> android.R.drawable.ic_dialog_info
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(iconRes)
            .setContentTitle(notification.title)
            .setContentText(notification.body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            NotificationManagerCompat.from(context)
                .notify(System.currentTimeMillis().toInt(), builder.build())
            Log.d(TAG, "showNotification: notificación '${notification.type}' mostrada")
        } catch (e: SecurityException) {
            Log.e(TAG, "showNotification: permiso denegado para notificar", e)
        }
    }
}
