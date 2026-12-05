package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ArenaFirestoreRepository
import com.example.data.FirebaseBackendConfig
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class EsportsFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed FCM token received")
        val auth = FirebaseBackendConfig.authOrNull(applicationContext) ?: return
        if (auth.currentUser != null) {
            serviceScope.launch {
                try {
                    val repository = ArenaFirestoreRepository(applicationContext)
                    repository.updateFcmToken(token)
                } catch (e: Exception) {
                    Log.w(TAG, "Unable to persist refreshed FCM token", e)
                }
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        ArenaNotificationHelper.ensureRoomAlertsChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                Log.w(TAG, "Skipping notification display: POST_NOTIFICATIONS not granted")
                return
            }
        }

        val data = remoteMessage.data
        val matchId = data["matchId"].orEmpty()
        val matchTitle = data["matchTitle"]?.takeIf { it.isNotBlank() }

        val title = remoteMessage.notification?.title
            ?: data["title"]
            ?: if (matchTitle != null) "Room Invite Ready: $matchTitle" else "Custom Room Invite Ready!"

        val body = remoteMessage.notification?.body
            ?: data["body"]
            ?: "Stay online in-game! The Admin is sending your direct Custom Room Invite now. Tap to view My Matches."

        showRoomNotification(
            title = title,
            body = body,
            matchId = matchId,
        )
    }

    @SuppressLint("MissingPermission")
    private fun showRoomNotification(
        title: String,
        body: String,
        matchId: String,
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(
                ArenaNotificationHelper.EXTRA_NAV_DESTINATION,
                ArenaNotificationHelper.DEST_MY_MATCHES,
            )
            if (matchId.isNotBlank()) {
                putExtra("matchId", matchId)
            }
        }

        val requestCode = if (matchId.isNotBlank()) matchId.hashCode() else 1001
        val pendingIntent = PendingIntent.getActivity(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, ArenaNotificationHelper.CHANNEL_ID_ROOMS)
            .setSmallIcon(R.drawable.ic_notification_arena)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationId = if (matchId.isNotBlank()) {
            matchId.hashCode()
        } else {
            (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        }

        NotificationManagerCompat.from(this).notify(notificationId, notification)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "EsportsFcmService"
    }
}
