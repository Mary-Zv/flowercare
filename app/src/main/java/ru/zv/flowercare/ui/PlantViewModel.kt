package ru.zv.flowercare.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.zv.flowercare.PlantsApplication
import ru.zv.flowercare.data.Plant
import java.time.LocalDate

class PlantViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = (app as PlantsApplication).database.plantDao()

    var plants by mutableStateOf<List<Plant>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            dao.getAll().collect { plants = it }
        }
    }

    fun waterPlant(plant: Plant) {
        viewModelScope.launch {
            dao.update(plant.copy(lastWater = LocalDate.now().toString()))
        }
    }

    fun addPlant(plant: Plant) {
        viewModelScope.launch { dao.insert(plant) }
    }

    fun feedPlant(plant: Plant) {
        viewModelScope.launch {
            dao.update(plant.copy(lastFeed = LocalDate.now().toString()))
        }
    }

    fun deletePlant(plant: Plant) {
        viewModelScope.launch { dao.delete(plant) }
    }
}