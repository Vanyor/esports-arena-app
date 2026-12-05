package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import com.example.R
import com.example.data.ArenaFirestoreRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

object ArenaNotificationHelper {
    private const val TAG = "ArenaNotifications"
    const val CHANNEL_ID_ROOMS = "esports_arena_room_alerts"
    const val EXTRA_NAV_DESTINATION = "nav_destination"
    const val DEST_MY_MATCHES = "my_matches"

    private fun isFirebaseInitialized(): Boolean {
        return runCatching { FirebaseApp.getInstance() }.isSuccess
    }

    fun ensureRoomAlertsChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID_ROOMS) != null) return

        val channelName = context.getString(R.string.notification_channel_name_rooms)
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID_ROOMS,
            channelName,
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Instant alerts when your Custom Room Invite is ready or a joined match goes live."
            enableLights(true)
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 250L, 120L, 250L)
            setSound(soundUri, audioAttributes)
        }
        manager.createNotificationChannel(channel)
    }

    suspend fun fetchFcmTokenOrNull(): String? {
        if (!isFirebaseInitialized()) return null
        return try {
            FirebaseMessaging.getInstance().token.await().takeIf { it.isNotBlank() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Unable to fetch FCM token", e)
            null
        }
    }

    suspend fun syncFcmToken(repository: ArenaFirestoreRepository) {
        if (!repository.isConfigured) return
        val token = fetchFcmTokenOrNull() ?: return
        repository.updateFcmToken(token)
            .onFailure { err ->
                Log.w(TAG, "Failed to sync FCM token to Firestore", err)
            }
    }

    fun subscribeToMatchTopic(matchId: String) {
        if (!isFirebaseInitialized()) return
        val topic = buildMatchTopicName(matchId)
        try {
            FirebaseMessaging.getInstance()
                .subscribeToTopic(topic)
                .addOnSuccessListener {
                    Log.d(TAG, "Subscribed to FCM topic: $topic")
                }
                .addOnFailureListener { err ->
                    Log.w(TAG, "Failed to subscribe to FCM topic: $topic", err)
                }
        } catch (e: Exception) {
            Log.w(TAG, "Topic subscription error for $topic", e)
        }
    }

    fun unsubscribeFromMatchTopic(matchId: String) {
        if (!isFirebaseInitialized()) return
        val topic = buildMatchTopicName(matchId)
        try {
            FirebaseMessaging.getInstance()
                .unsubscribeFromTopic(topic)
                .addOnSuccessListener {
                    Log.d(TAG, "Unsubscribed from FCM topic: $topic")
                }
                .addOnFailureListener { err ->
                    Log.w(TAG, "Failed to unsubscribe from FCM topic: $topic", err)
                }
        } catch (e: Exception) {
            Log.w(TAG, "Topic unsubscription error for $topic", e)
        }
    }

    fun buildMatchTopicName(matchId: String): String {
        val sanitized = matchId.replace(Regex("[^a-zA-Z0-9\\-_.~%]"), "_")
        return "match_$sanitized"
    }
}
