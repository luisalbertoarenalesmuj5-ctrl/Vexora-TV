package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VexoraDao {

    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    suspend fun deleteFavorite(itemId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE itemId = :itemId)")
    suspend fun isFavorite(itemId: String): Boolean

    @Query("SELECT * FROM watch_history ORDER BY lastWatchedAt DESC LIMIT 30")
    fun observeWatchHistory(): Flow<List<WatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchHistory(entry: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE itemId = :itemId")
    suspend fun deleteWatchHistoryItem(itemId: String)

    @Query("DELETE FROM watch_history")
    suspend fun clearWatchHistory()

    @Query("SELECT * FROM custom_playlists ORDER BY addedAt DESC")
    fun observeCustomPlaylists(): Flow<List<CustomPlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: CustomPlaylistEntity)

    @Query("DELETE FROM custom_playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)

    @Query("SELECT * FROM custom_channels ORDER BY number ASC")
    fun observeCustomChannels(): Flow<List<CustomChannelEntity>>

    @Query("SELECT * FROM custom_channels ORDER BY number ASC")
    suspend fun getAllCustomChannels(): List<CustomChannelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomChannels(channels: List<CustomChannelEntity>)

    @Query("DELETE FROM custom_channels WHERE playlistId = :playlistId")
    suspend fun deleteChannelsForPlaylist(playlistId: String)

    @Query("DELETE FROM custom_channels WHERE id IN (:ids)")
    suspend fun deleteCustomChannelsByIds(ids: List<String>)

    @Query("SELECT * FROM custom_media ORDER BY addedAt DESC")
    fun observeCustomMedia(): Flow<List<CustomMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomMedia(media: CustomMediaEntity)

    @Query("DELETE FROM custom_media WHERE id = :mediaId")
    suspend fun deleteCustomMedia(mediaId: String)
}
