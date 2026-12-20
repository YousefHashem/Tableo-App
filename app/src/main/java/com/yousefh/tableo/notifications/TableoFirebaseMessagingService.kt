package com.yousefh.tableo.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.yousefh.tableo.R

class TableoFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {}

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = message.notification?.title ?: "Reservation Confirmed"
        val body = message.notification?.body ?: buildFallbackBody(data) ?: return

        showConfirmationNotification(
            title = title,
            body = body,
            notificationId = data["publicReference"]?.hashCode() ?: System.currentTimeMillis().toInt(),
        )
    }

    private fun buildFallbackBody(data: Map<String, String>): String? {
        if (data["type"] != "RESERVATION_CONFIRMED") return null
        val restaurant = data["restaurantName"] ?: return null
        val date = data["date"] ?: return null
        val time = data["startTime"] ?: return null
        val guests = data["guestCount"] ?: return null
        val ref = data["publicReference"] ?: return null
        return "$restaurant · $date at $time for $guests guests (Ref: $ref)"
    }

    private fun showConfirmationNotification(
        title: String,
        body: String,
        notificationId: Int,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannelCreated()

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo_icon)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(notificationId, notification)
    }

    private fun ensureChannelCreated() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Reservation Confirmations",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Booking confirmation notifications from Tableo"
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "tableo_confirmations"
    }
}