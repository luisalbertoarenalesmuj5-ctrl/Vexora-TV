package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "CHANNEL" or "SERIES"
    val title: String,
    val subtitle: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "CHANNEL" or "EPISODE"
    val seriesId: String?,
    val title: String,
    val subtitle: String,
    val streamUrl: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_playlists")
data class CustomPlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sourceUrl: String,
    val channelCount: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_channels")
data class CustomChannelEntity(
    @PrimaryKey val id: String,
    val playlistId: String,
    val number: String,
    val name: String,
    val categoryName: String,
    val country: String,
    val language: String,
    val streamUrl: String,
    val logoUrl: String?
)

@Entity(tableName = "custom_media")
data class CustomMediaEntity(
    @PrimaryKey val id: String,
    val title: String,
    val genreName: String,
    val mediaUrl: String,
    val notes: String,
    val addedAt: Long = System.currentTimeMillis()
)
