package ru.zv.flowercare.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Plant::class, PlantPhoto::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
    abstract fun plantPhotoDao(): PlantPhotoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Создаём таблицу фото
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS plant_photos (
                        id TEXT NOT NULL PRIMARY KEY,
                        plantId TEXT NOT NULL,
                        uri TEXT NOT NULL,
                        date TEXT NOT NULL,
                        caption TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(plantId) REFERENCES plants(id) ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_plant_photos_plantId ON plant_photos(plantId)")

                // 2. Переносим старое одиночное фото (если было) в новую таблицу
                db.execSQL("""
                    INSERT INTO plant_photos (id, plantId, uri, date, caption)
                    SELECT lower(hex(randomblob(16))), id, photoUri, lastWater, ''
                    FROM plants WHERE photoUri IS NOT NULL
                """.trimIndent())

                // 3. Пересоздаём таблицу plants без photoUri
                db.execSQL("""
                    CREATE TABLE plants_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        waterDays INTEGER NOT NULL,
                        feedDays INTEGER NOT NULL,
                        lastWater TEXT NOT NULL,
                        lastFeed TEXT,
                        notes TEXT NOT NULL DEFAULT ''
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO plants_new (id, name, waterDays, feedDays, lastWater, lastFeed, notes)
                    SELECT id, name, waterDays, feedDays, lastWater, lastFeed, notes FROM plants
                """.trimIndent())
                db.execSQL("DROP TABLE plants")
                db.execSQL("ALTER TABLE plants_new RENAME TO plants")
            }
        }

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flowercare.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}