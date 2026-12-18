package ru.zv.flowercare

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.zv.flowercare.reminder.NotificationHelper
import ru.zv.flowercare.reminder.ReminderScheduler
import ru.zv.flowercare.ui.AddPlantScreen
import ru.zv.flowercare.ui.PlantListScreen
import ru.zv.flowercare.ui.PlantViewModel
import ru.zv.flowercare.ui.theme.ЗаботаОЦветахTheme

class MainActivity : ComponentActivity() {
    private val viewModel: PlantViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.createChannel(this)
        requestNotificationPermission()
        requestExactAlarmPermission()

        // Планируем будильник только если разрешение есть
        if (canScheduleExactAlarms()) {
            ReminderScheduler.scheduleNext(this)
        }

        setContent {
            ЗаботаОЦветахTheme {
                var showAdd by remember { mutableStateOf(false) }

                if (showAdd) {
                    AddPlantScreen(
                        onSave = { plant ->
                            viewModel.addPlant(plant)
                            showAdd = false
                        },
                        onCancel = { showAdd = false },
                    )
                } else {
                    PlantListScreen(
                        plants = viewModel.plants,
                        onWater = viewModel::waterPlant,
                        onFeed = viewModel::feedPlant,
                        onDelete = viewModel::deletePlant,
                        onAdd = { showAdd = true },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // После возврата из настроек — если разрешение появилось, планируем будильник
        if (canScheduleExactAlarms()) {
            ReminderScheduler.scheduleNext(this)
        }
    }

    private fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            }
        }
    }

    private fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!canScheduleExactAlarms()) {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        .setData(Uri.parse("package:$packageName"))
                )
            }
        }
    }
}