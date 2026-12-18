package ru.zv.flowercare.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.zv.flowercare.data.Plant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantListScreen(
    plants: List<Plant>,
    onWater: (Plant) -> Unit,
    onFeed: (Plant) -> Unit,
    onDelete: (Plant) -> Unit,
    onAdd: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Забота о цветах") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Text("+")
            }
        }
    ) { innerPadding ->
        if (plants.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Пока нет растений 🌱\nНажми «+», чтобы добавить",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(plants, key = { it.id }) { plant ->
                    PlantCard(
                        plant = plant,
                        onWater = { onWater(plant) },
                        onFeed = { onFeed(plant) },
                        onDelete = { onDelete(plant) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlantCard(
    plant: Plant,
    onWater: () -> Unit,
    onFeed: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(plant.name, style = MaterialTheme.typography.titleLarge)

            Spacer(Modifier.height(8.dp))

            val nextWater = nextDate(plant.lastWater, plant.waterDays)
            val feedText = if (plant.feedDays > 0 && plant.lastFeed != null) {
                val nextFeed = nextDate(plant.lastFeed, plant.feedDays)
                "🌿 Подкормка: ${whenText(nextFeed)}"
            } else {
                "🌿 Подкормка: не нужна"
            }
            Text("💧 Полив: ${whenText(nextWater)}")
            Text(feedText)

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onWater) { Text("💧 Полила") }
                if (plant.feedDays > 0) {
                    FilledTonalButton(onClick = onFeed) { Text("🌿 Подкормила") }
                }
                FilledTonalButton(onClick = onDelete) { Text("🗑") }
            }
        }
    }
}

private fun nextDate(lastIso: String?, days: Int): LocalDate? {
    if (lastIso == null || days <= 0) return null
    return LocalDate.parse(lastIso).plusDays(days.toLong())
}

private fun whenText(d: LocalDate?): String {
    if (d == null) return "не нужно"
    val diff = ChronoUnit.DAYS.between(LocalDate.now(), d)
    return when {
        diff < 0 -> "просрочено на ${-diff} дн. ❗"
        diff == 0L -> "сегодня ❗"
        diff == 1L -> "завтра"
        else -> "через $diff дн."
    }
}