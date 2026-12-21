package ru.zv.flowercare.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val waterDays: Int,
    val feedDays: Int,
    val lastWater: String,
    val lastFeed: String? = null,
    val notes: String = ""
)