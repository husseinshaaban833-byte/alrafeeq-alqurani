package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LocalReadingProgressEntity::class,
        LocalFavoriteEntity::class,
        LocalNoteEntity::class,
        CachedAyahEntity::class,
        ReadingSessionEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class QuranAppDatabase : RoomDatabase() {
    abstract fun quranLocalDao(): QuranLocalDao

    companion object {
        @Volatile
        private var INSTANCE: QuranAppDatabase? = null

        @Volatile
        private var instanceAppContext: java.lang.ref.WeakReference<Context>? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reading_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        startedAtMillis INTEGER NOT NULL,
                        endedAtMillis INTEGER NOT NULL,
                        durationSeconds INTEGER NOT NULL,
                        startSurahNumber INTEGER NOT NULL,
                        startSurahName TEXT NOT NULL,
                        startAyahNumber INTEGER NOT NULL,
                        startJuzNumber INTEGER NOT NULL,
                        startPageNumber INTEGER NOT NULL,
                        startAyahText TEXT NOT NULL,
                        endSurahNumber INTEGER NOT NULL,
                        endSurahName TEXT NOT NULL,
                        endAyahNumber INTEGER NOT NULL,
                        endJuzNumber INTEGER NOT NULL,
                        endPageNumber INTEGER NOT NULL,
                        endAyahText TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE local_reading_progress ADD COLUMN surahProgressPercent INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE local_favorites ADD COLUMN note TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE local_favorites ADD COLUMN colorTag TEXT NOT NULL DEFAULT 'GREEN'")
                db.execSQL("ALTER TABLE local_favorites ADD COLUMN pageLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE local_favorites ADD COLUMN createdAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE local_favorites SET createdAtMillis = updatedAtMillis WHERE createdAtMillis = 0")
            }
        }

        fun getInstance(context: Context): QuranAppDatabase {
            val appCtx = context.applicationContext ?: context
            val existing = INSTANCE
            if (existing != null && instanceAppContext?.get() === appCtx) {
                return existing
            }
            return synchronized(this) {
                val synced = INSTANCE
                if (synced != null && instanceAppContext?.get() === appCtx) {
                    synced
                } else {
                    Room.databaseBuilder(
                        appCtx,
                        QuranAppDatabase::class.java,
                        "quran_companion_offline.db"
                    )
                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                        .fallbackToDestructiveMigration(dropAllTables = true)
                        .build()
                        .also {
                            INSTANCE = it
                            instanceAppContext = java.lang.ref.WeakReference(appCtx)
                        }
                }
            }
        }
    }
}
