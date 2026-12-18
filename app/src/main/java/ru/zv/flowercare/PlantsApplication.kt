package ru.zv.flowercare

import android.app.Application
import ru.zv.flowercare.data.AppDatabase

class PlantsApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.get(this) }
}