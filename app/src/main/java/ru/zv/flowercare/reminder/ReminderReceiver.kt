package ru.zv.flowercare.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.zv.flowercare.data.AppDatabase
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("ReminderReceiver", "Received!")
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.get(context).plantDao()
                val plants = dao.getAllOnce()
                val today = LocalDate.now()

                val toWater = plants.filter { isDue(it.lastWater, it.waterDays, today) }
                val toFeed = plants.filter { it.feedDays > 0 && isDue(it.lastFeed, it.feedDays, today) }

                if (toWater.isNotEmpty() || toFeed.isNotEmpty()) {
                    NotificationHelper.showReminder(context, toWater, toFeed)
                }
            } finally {
                pendingResult.finish()
            }
        }
        ReminderScheduler.scheduleNext(context)
    }

    private fun isDue(lastIso: String?, days: Int, today: LocalDate): Boolean {
        if (lastIso == null || days <= 0) return false
        val next = LocalDate.parse(lastIso).plusDays(days.toLong())
        return !next.isAfter(today)
    }
}