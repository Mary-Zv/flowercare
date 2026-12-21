package ru.zv.flowercare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.zv.flowercare.data.Plant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantScreen(
    initial: Plant? = null,
    existingNames: Set<String> = emptySet(),
    onSave: (Plant) -> Unit,
    onCancel: () -> Unit,
) {
    val isEdit = initial != null
    val today = LocalDate.now()

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var waterDays by remember { mutableStateOf((initial?.waterDays ?: 7).toString()) }
    var feedDays by remember { mutableStateOf((initial?.feedDays ?: 30).toString()) }
    var waterAgo by remember {
        mutableStateOf(
            initial?.lastWater?.let {
                ChronoUnit.DAYS.between(LocalDate.parse(it), today).coerceAtLeast(0).toString()
            } ?: "0"
        )
    }
    var feedAgo by remember {
        mutableStateOf(
            initial?.lastFeed?.let {
                ChronoUnit.DAYS.between(LocalDate.parse(it), today).coerceAtLeast(0).toString()
            } ?: "0"
        )
    }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (isEdit) "Редактировать цветок" else "Новый цветок") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (error != null) error = null
                },
                label = { Text("Название") },
                placeholder = { Text("Например: Фикус в гостиной") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = error != null,
            )

            OutlinedTextField(
                value = waterDays,
                onValueChange = { waterDays = it.filter { ch -> ch.isDigit() } },
                label = { Text("Поливать каждые ... дней") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            OutlinedTextField(
                value = feedDays,
                onValueChange = { feedDays = it.filter { ch -> ch.isDigit() } },
                label = { Text("Подкармливать каждые ... дней (0 = не нужно)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            OutlinedTextField(
                value = waterAgo,
                onValueChange = { waterAgo = it.filter { ch -> ch.isDigit() } },
                label = { Text("Сколько дней назад поливали? (0 = сегодня)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            OutlinedTextField(
                value = feedAgo,
                onValueChange = { feedAgo = it.filter { ch -> ch.isDigit() } },
                label = { Text("Сколько дней назад подкармливали?") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        val trimmed = name.trim()
                        val wd = waterDays.toIntOrNull()
                        val fd = feedDays.toIntOrNull() ?: 0
                        val wa = waterAgo.toIntOrNull() ?: 0
                        val fa = feedAgo.toIntOrNull() ?: 0

                        when {
                            trimmed.isBlank() -> error = "Введите название"
                            existingNames.any {
                                it.equals(trimmed, ignoreCase = true) &&
                                        it != initial?.name
                            } -> error = "Растение с названием «$trimmed» уже есть"
                            wd == null || wd <= 0 -> error = "Частота полива — число больше 0"
                            else -> {
                                val plant = Plant(
                                    id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                                    name = trimmed,
                                    waterDays = wd,
                                    feedDays = fd,
                                    lastWater = today.minusDays(wa.toLong()).toString(),
                                    lastFeed = if (fd > 0) today.minusDays(fa.toLong()).toString() else null,
                                    notes = initial?.notes ?: ""
                                )
                                onSave(plant)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Сохранить") }

                Button(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                ) { Text("Отмена") }
            }
        }
    }
}