package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LocalReadingProgressEntity::class,
        LocalFavoriteEntity::class,
        LocalNoteEntity::class,
        CachedAyahEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QuranAppDatabase : RoomDatabase() {
    abstract fun quranLocalDao(): QuranLocalDao

    companion object {
        @Volatile
        private var INSTANCE: QuranAppDatabase? = null

        fun getInstance(context: Context): QuranAppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuranAppDatabase::class.java,
                    "quran_companion_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
