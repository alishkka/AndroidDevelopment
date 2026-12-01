package com.example.capitallog.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.capitallog.MainActivity
import com.example.capitallog.R

// Абстракция над уведомлениями: ViewModel не знает про Android API,
// а в тестах её можно подменить фейком.
interface ReminderNotifier {
    // Бросает SecurityException, если уведомления запрещены пользователем.
    fun show(title: String, text: String)
}

// notificationId: напоминание и push-сообщения не должны затирать друг друга.
class AndroidReminderNotifier(
    private val context: Context,
    private val notificationId: Int = REMINDER_NOTIFICATION_ID,
) : ReminderNotifier {

    override fun show(title: String, text: String) {
        // На Android 13+ нужно runtime-разрешение POST_NOTIFICATIONS.
        // На старых версиях пользователь мог выключить уведомления в настройках.
        val permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        val manager = NotificationManagerCompat.from(context)
        if (!permissionGranted || !manager.areNotificationsEnabled()) {
            throw SecurityException("Notifications are not allowed")
        }

        createNotificationChannel(context)

        // Нажатие на уведомление открывает приложение.
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_wallet)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        manager.notify(notificationId, notification)
    }
}

// Канал из лекции 11. Обязателен с Android 8; повторное создание безопасно.
// Создаём его и при старте приложения: FCM показывает push в фоне в этом же канале.
fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val channel = NotificationChannel(
        NOTIFICATION_CHANNEL_ID,
        context.getString(R.string.reminder_channel_name),
        NotificationManager.IMPORTANCE_HIGH,
    )
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
}

// Совпадает с default_notification_channel_id в AndroidManifest.xml.
const val NOTIFICATION_CHANNEL_ID = "investment_reminder"
const val REMINDER_NOTIFICATION_ID = 1001
const val PUSH_NOTIFICATION_ID = 1002
