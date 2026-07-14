package com.example.myapplication001.data.notification

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    private lateinit var notificationHelper: NotificationHelper

    override fun onCreate() {
        super.onCreate()
        notificationHelper = NotificationHelper(this)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "onNewToken: nuevo FCM Token: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        Log.d(TAG, "onMessageReceived: mensaje recibido")

        val data = message.data
        val type = data["type"] ?: NotificationHelper.TYPE_NEW_PRODUCT
        val title = data["title"] ?: message.notification?.title ?: "Notificación"
        val body = data["body"] ?: message.notification?.body ?: ""
        val productId = data["productId"] ?: ""

        Log.d(TAG, "onMessageReceived: type=$type, title=$title, body=$body, productId=$productId")

        val notification = createNotificationContent(type, title, body, productId)

        // Si la app está en primer plano, mostrar notificación manualmente
        notificationHelper.showNotification(notification)
    }

    private fun createNotificationContent(
        type: String,
        title: String,
        body: String,
        productId: String = ""
    ): NotificationContent {
        val navigateTo = when (type) {
            NotificationHelper.TYPE_NEW_PRODUCT -> "home"
            NotificationHelper.TYPE_SPECIAL_OFFER -> "home"
            NotificationHelper.TYPE_PRICE_DROP -> "detail/$productId"
            else -> "home"
        }

        return NotificationContent(
            type = type,
            title = title,
            body = body,
            navigateTo = navigateTo
        )
    }

    companion object {
        private const val TAG = "FCMService"
    }
}
