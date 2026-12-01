package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        WatchHistoryEntity::class,
        CustomPlaylistEntity::class,
        CustomChannelEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VexoraDatabase : RoomDatabase() {
    abstract fun vexoraDao(): VexoraDao

    companion object {
        @Volatile
        private var INSTANCE: VexoraDatabase? = null

        fun getInstance(context: Context): VexoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VexoraDatabase::class.java,
                    "vexora_tv_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
