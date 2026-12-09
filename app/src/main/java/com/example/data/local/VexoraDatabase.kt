package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        WatchHistoryEntity::class,
        CustomPlaylistEntity::class,
        CustomChannelEntity::class,
        CustomMediaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class VexoraDatabase : RoomDatabase() {
    abstract fun vexoraDao(): VexoraDao

    companion object {
        @Volatile
        private var INSTANCE: VexoraDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_media` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `genreName` TEXT NOT NULL,
                        `mediaUrl` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `addedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): VexoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VexoraDatabase::class.java,
                    "vexora_tv_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
