package com.sahabatmuslim.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LocationEntity::class,
        PrayerAlarmEntity::class,
        SurahEntity::class,
        AyahEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao
    abstract fun prayerAlarmDao(): PrayerAlarmDao
    abstract fun quranDao(): QuranDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                val created = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sahabat_muslim.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                instance = created
                created
            }
        }
    }
}
