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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.zv.flowercare.data.Plant
import ru.zv.flowercare.reminder.NotificationHelper
import ru.zv.flowercare.reminder.ReminderScheduler
import ru.zv.flowercare.reminder.SettingsStore
import ru.zv.flowercare.ui.AddPlantScreen
import ru.zv.flowercare.ui.PlantDetailScreen
import ru.zv.flowercare.ui.PlantListScreen
import ru.zv.flowercare.ui.PlantViewModel
import ru.zv.flowercare.ui.SettingsScreen
import ru.zv.flowercare.ui.theme.ЗаботаОЦветахTheme

class MainActivity : ComponentActivity() {
    private val viewModel: PlantViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.createChannel(this)
        requestNotificationPermission()
        requestExactAlarmPermission()

        if (canScheduleExactAlarms()) {
            ReminderScheduler.scheduleNext(this)
        }

        setContent {
            ЗаботаОЦветахTheme {
                var showForm by remember { mutableStateOf(false) }
                var editingPlant by remember { mutableStateOf<Plant?>(null) }
                var openedPlantId by remember { mutableStateOf<String?>(null) }
                var showSettings by remember { mutableStateOf(false) }
                var settingsHour by remember { mutableStateOf(SettingsStore.getHour(this)) }
                var settingsMinute by remember { mutableStateOf(SettingsStore.getMinute(this)) }

                val openedPlant = openedPlantId?.let { id ->
                    viewModel.plants.find { it.id == id }
                }

                when {
                    showSettings -> {
                        SettingsScreen(
                            hour = settingsHour,
                            minute = settingsMinute,
                            onBack = { showSettings = false },
                            onTimeChange = { h, m ->
                                SettingsStore.setTime(this, h, m)
                                settingsHour = h
                                settingsMinute = m
                                ReminderScheduler.scheduleNext(this)
                            },
                        )
                    }

                    showForm -> {
                        AddPlantScreen(
                            initial = editingPlant,
                            existingNames = viewModel.plants
                                .filter { it.id != editingPlant?.id }
                                .map { it.name }
                                .toSet(),
                            onSave = { plant ->
                                if (editingPlant == null) {
                                    viewModel.addPlant(plant)
                                } else {
                                    viewModel.updatePlant(plant)
                                }
                                showForm = false
                                editingPlant = null
                            },
                            onCancel = {
                                showForm = false
                                editingPlant = null
                            },
                        )
                    }

                    openedPlant != null -> {
                        val photos by viewModel.photosFor(openedPlant.id)
                            .collectAsState(initial = emptyList())

                        PlantDetailScreen(
                            plant = openedPlant,
                            photos = photos,
                            onBack = { openedPlantId = null },
                            onEdit = {
                                editingPlant = openedPlant
                                showForm = true
                            },
                            onDelete = {
                                viewModel.deletePlant(openedPlant)
                                openedPlantId = null
                            },
                            onUpdateNotes = { notes ->
                                viewModel.updatePlant(openedPlant.copy(notes = notes))
                            },
                            onAddPhoto = { uri, date, caption ->
                                viewModel.addPhoto(openedPlant.id, uri, date, caption)
                            },
                            onDeletePhoto = { photo ->
                                viewModel.deletePhoto(photo)
                            },
                        )
                    }

                    else -> {
                        PlantListScreen(
                            plants = viewModel.plants,
                            onWater = viewModel::waterPlant,
                            onFeed = viewModel::feedPlant,
                            onOpen = { openedPlantId = it.id },
                            onAdd = {
                                editingPlant = null
                                showForm = true
                            },
                            onOpenSettings = { showSettings = true },
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (canScheduleExactAlarms()) {
            ReminderScheduler.scheduleNext(this)
        }
    }

    private fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.canScheduleExactAlarms()
        } else true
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