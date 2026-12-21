package ru.zv.flowercare.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantPhotoDao {
    @Query("SELECT * FROM plant_photos WHERE plantId = :plantId ORDER BY date DESC")
    fun getForPlant(plantId: String): Flow<List<PlantPhoto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: PlantPhoto)

    @Update
    suspend fun update(photo: PlantPhoto)

    @Delete
    suspend fun delete(photo: PlantPhoto)
}