package ru.zv.flowercare.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import ru.zv.flowercare.data.Plant

object NotificationHelper {
    private const val CHANNEL_ID = "flower_reminders"
    private const val NOTIFICATION_ID = 1001

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Напоминания о цветах",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Напоминания о поливе и подкормке"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showReminder(context: Context, toWater: List<Plant>, toFeed: List<Plant>) {
        createChannel(context)
        val lines = buildList {
            if (toWater.isNotEmpty()) {
                add("💧 Полить: " + toWater.joinToString(", ") { it.name })
            }
            if (toFeed.isNotEmpty()) {
                add("🌿 Подкормить: " + toFeed.joinToString(", ") { it.name })
            }
        }
        val text = lines.joinToString("\n")

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Пора позаботиться о цветах")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }
}