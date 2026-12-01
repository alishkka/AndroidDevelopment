package com.example.capitallog.data.notification

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

// SIS7 Step 6. Сервис создаёт сам Android, а не Koin,
// поэтому здесь обращаться к Firebase.* напрямую — нормально.
class PushService : FirebaseMessagingService() {

    // Firebase выдал устройству новый токен — сохраняем его рядом с uid.
    override fun onNewToken(token: String) {
        Log.d("FCM", "new token: $token")
        val uid = Firebase.auth.currentUser?.uid ?: return
        Firebase.firestore.collection("users").document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())
    }

    // Вызывается, когда приложение открыто (в фоне уведомление показывает система).
    // Строим уведомление сами — через канал и проверку POST_NOTIFICATIONS из лекции 11.
    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: return
        val body = message.notification?.body ?: message.data["body"].orEmpty()
        try {
            AndroidReminderNotifier(applicationContext, PUSH_NOTIFICATION_ID).show(title, body)
        } catch (e: SecurityException) {
            // Пользователь запретил уведомления — просто пропускаем.
            Log.w("FCM", "Notifications are not allowed", e)
        }
    }
}
