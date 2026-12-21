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
import ru.zv.flowercare.data.PlantPhoto
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class PlantViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = (app as PlantsApplication).database.plantDao()
    private val photoDao = (app as PlantsApplication).database.plantPhotoDao()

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

    fun feedPlant(plant: Plant) {
        viewModelScope.launch {
            dao.update(plant.copy(lastFeed = LocalDate.now().toString()))
        }
    }

    fun deletePlant(plant: Plant) {
        viewModelScope.launch { dao.delete(plant) }
    }

    fun addPlant(plant: Plant, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            if (dao.countByName(plant.name, "") > 0) {
                onError("Растение с таким названием уже есть")
                return@launch
            }
            dao.insert(plant)
        }
    }

    fun updatePlant(plant: Plant, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            if (dao.countByName(plant.name, plant.id) > 0) {
                onError("Растение с таким названием уже есть")
                return@launch
            }
            dao.update(plant)
        }
    }

    // ---- Фото ----
    fun addPhoto(plantId: String, uri: String, date: String, caption: String) {
        viewModelScope.launch {
            photoDao.insert(
                PlantPhoto(
                    plantId = plantId,
                    uri = uri,
                    date = date,
                    caption = caption
                )
            )
        }
    }

    fun updatePhoto(photo: PlantPhoto) {
        viewModelScope.launch { photoDao.update(photo) }
    }

    fun deletePhoto(photo: PlantPhoto) {
        viewModelScope.launch { photoDao.delete(photo) }
    }

    fun photosFor(plantId: String): Flow<List<PlantPhoto>> =
        photoDao.getForPlant(plantId)
    }
