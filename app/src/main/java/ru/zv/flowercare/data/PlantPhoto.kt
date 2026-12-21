package ru.zv.flowercare.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "plant_photos",
    foreignKeys = [
        ForeignKey(
            entity = Plant::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("plantId")]
)
data class PlantPhoto(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val plantId: String,
    val uri: String,
    val date: String,
    val caption: String = ""
)