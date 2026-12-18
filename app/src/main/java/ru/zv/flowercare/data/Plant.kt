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
    val lastWater: String,          // ISO-дата: "2026-12-17"
    val lastFeed: String? = null    // null, если подкормка не нужна
)