package com.example.data

import com.example.data.local.CustomChannelEntity
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.VexoraDao
import com.example.data.remote.FirebaseSyncRepository
import com.example.model.ChannelCategory
import com.example.model.CloudUserProfile
import com.example.model.CountryRegion
import com.example.model.CustomPlaylist
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.WatchProgress
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class VexoraRepository(
    private val dao: VexoraDao,
    private val cloudSync: FirebaseSyncRepository,
    private val currentUserId: String,
    private val fetcher: M3uPlaylistFetcher = M3uPlaylistFetcher(),
    private val archiveFetcher: ArchiveCatalogFetcher = ArchiveCatalogFetcher()
) {
    val curatedSeries: List<TvSeries> = CatalogDataSource.curatedSeries

    private val archiveSeriesFlow = MutableStateFlow<List<TvSeries>>(emptyList())
    private val resolvedCuratedFlow = MutableStateFlow<Map<String, List<com.example.model.Episode>>>(emptyMap())
    private val countryLiveChannelsFlow = MutableStateFlow<Map<String, List<TvChannel>>>(emptyMap())
    private val archiveTotalFlow = MutableStateFlow(20_000)

    val allSeries: Flow<List<TvSeries>> = combine(
        archiveSeriesFlow,
        resolvedCuratedFlow
    ) { dynamicSeries, resolvedCurated ->
        val updatedCurated = CatalogDataSource.curatedSeries.map { series ->
            val resolved = resolvedCurated[series.id]
            if (resolved != null) {
                series.copy(
                    episodes = resolved,
                    episodesLoaded = true,
                    creator = "Archive.org • ${resolved.size} ep."
                )
            } else {
                series
            }
        }
        (updatedCurated + dynamicSeries).distinctBy { it.id }
    }

    val archiveTotalAvailable: Flow<Int> = archiveTotalFlow

    val allChannels: Flow<List<TvChannel>> = combine(
        dao.observeCustomChannels(),
        countryLiveChannelsFlow
    ) { customEntities, countryMap ->
        val countryChannels = countryMap.values.flatten()
        (CatalogDataSource.curatedChannels + countryChannels + customEntities.map { it.toDomain() })
            .distinctBy { it.id }
    }

    val userProfile: Flow<CloudUserProfile?> = cloudSync.observeUserProfile(currentUserId)

    val favorites: Flow<List<FavoriteEntity>> = cloudSync.observeFavorites(currentUserId)
        .map { cloudFavs ->
            cloudFavs.sortedByDescending { it.updatedAt?.seconds ?: 0L }.map { cf ->
                FavoriteEntity(
                    itemId = cf.id,
                    itemType = cf.itemType,
                    title = cf.title,
                    subtitle = cf.subtitle,
                    addedAt = (cf.updatedAt?.seconds ?: 0L) * 1000L
                )
            }
        }

    val favoriteIds: Flow<Set<String>> = favorites.map { list ->
        list.map { it.itemId }.toSet()
    }

    val watchHistory: Flow<List<WatchProgress>> = cloudSync.observeWatchHistory(currentUserId)
        .map { list ->
            list.sortedByDescending { it.updatedAt?.seconds ?: 0L }.map { ch ->
                WatchProgress(
                    itemId = ch.id,
                    itemType = ch.itemType,
                    seriesId = ch.seriesId,
                    title = ch.title,
                    subtitle = ch.subtitle,
                    streamUrl = ch.streamUrl,
                    positionMs = ch.positionMs,
                    durationMs = ch.durationMs,
                    lastWatchedAt = (ch.updatedAt?.seconds ?: 0L) * 1000L
                )
            }
        }

    val customPlaylists: Flow<List<CustomPlaylist>> = combine(
        cloudSync.observePlaylists(currentUserId),
        dao.observeCustomPlaylists()
    ) { cloudList, _ ->
        cloudList.sortedByDescending { it.updatedAt?.seconds ?: 0L }.map { cp ->
            CustomPlaylist(
                id = cp.id,
                name = cp.name,
                sourceUrl = cp.sourceUrl,
                channelCount = cp.channelCount.toInt(),
                addedAt = (cp.updatedAt?.seconds ?: 0L) * 1000L
            )
        }
    }

    suspend fun syncUserProfile(user: FirebaseUser): Result<Unit> =
        cloudSync.ensureUserProfile(user)

    fun getSeriesById(seriesId: String): TvSeries? {
        val curated = curatedSeries.find { it.id == seriesId }
        if (curated != null) {
            val resolved = resolvedCuratedFlow.value[seriesId]
            return if (resolved != null) {
                curated.copy(episodes = resolved, episodesLoaded = true)
            } else {
                curated
            }
        }
        return archiveSeriesFlow.value.find { it.id == seriesId }
    }

    suspend fun loadArchiveSeriesPage(page: Int, genre: SeriesGenre): Result<Int> {
        return archiveFetcher.fetchPublicDomainSeriesPage(
            page = page,
            genreFilter = genre,
            rows = 50
        ).map { pageResult ->
            if (pageResult.totalAvailable > archiveTotalFlow.value) {
                archiveTotalFlow.value = pageResult.totalAvailable
            }
            val existingIds = (curatedSeries.map { it.id } + archiveSeriesFlow.value.map { it.id }).toSet()
            val newItems = pageResult.items.filter { it.id !in existingIds }
            if (newItems.isNotEmpty()) {
                archiveSeriesFlow.value = archiveSeriesFlow.value + newItems
            }
            newItems.size
        }
    }

    suspend fun searchArchiveSeries(query: String): Result<Int> {
        return archiveFetcher.searchPublicDomainSeries(
            searchTerm = query,
            rows = 35
        ).map { pageResult ->
            val existingIds = (curatedSeries.map { it.id } + archiveSeriesFlow.value.map { it.id }).toSet()
            val newItems = pageResult.items.filter { it.id !in existingIds }
            if (newItems.isNotEmpty()) {
                archiveSeriesFlow.value = archiveSeriesFlow.value + newItems
            }
            newItems.size
        }
    }

    suspend fun loadCountryCatalog(country: CountryRegion, page: Int = 1): Result<Unit> {
        if (country == CountryRegion.ALL) return Result.success(Unit)
        val channelsUrl = country.iptvOrgUrl
        if (channelsUrl != null && !countryLiveChannelsFlow.value.containsKey(country.code)) {
            fetcher.fetchAndParse(
                playlistId = "country_${country.code}",
                url = channelsUrl,
                maxChannels = 60
            ).onSuccess { parsed ->
                val mapped = parsed.mapIndexed { idx, entity ->
                    val parsedCategory = runCatching { ChannelCategory.valueOf(entity.categoryName) }
                        .getOrDefault(ChannelCategory.ENTERTAINMENT)
                    TvChannel(
                        id = "cty_${country.code}_${idx + 1}",
                        number = "${country.ordinal + 1}${(idx + 1).toString().padStart(2, '0')}",
                        name = entity.name,
                        category = parsedCategory,
                        country = country.labelEs,
                        language = country.languageLabel,
                        streamUrl = entity.streamUrl,
                        logoUrl = entity.logoUrl,
                        currentProgram = "Señal en vivo de ${country.labelEs}",
                        isLive = true,
                        countryCode = country.code
                    )
                }
                countryLiveChannelsFlow.value = countryLiveChannelsFlow.value + (country.code to mapped)
            }
        }

        return archiveFetcher.fetchCountrySeriesPage(
            country = country,
            page = page,
            rows = 40
        ).map { pageResult ->
            if (pageResult.totalAvailable > archiveTotalFlow.value) {
                archiveTotalFlow.value = pageResult.totalAvailable
            }
            val fetchedById = pageResult.items.associateBy { it.id }
            val updatedExisting = archiveSeriesFlow.value.map { existing ->
                if (existing.id in fetchedById && existing.countryCode == "all") {
                    existing.copy(countryCode = country.code)
                } else {
                    existing
                }
            }
            val existingIds = (curatedSeries.map { it.id } + updatedExisting.map { it.id }).toSet()
            val newItems = pageResult.items.filter { it.id !in existingIds }
            archiveSeriesFlow.value = updatedExisting + newItems
        }
    }

    suspend fun resolveArchiveEpisodes(seriesId: String): Result<Unit> {
        val target = getSeriesById(seriesId) ?: return Result.success(Unit)
        val identifier = target.archiveIdentifier ?: return Result.success(Unit)
        if (target.episodesLoaded) return Result.success(Unit)

        return archiveFetcher.fetchEpisodesForItem(
            seriesId = target.id,
            identifier = identifier,
            fallbackTitle = target.title
        ).map { resolvedEpisodes ->
            val isCurated = curatedSeries.any { it.id == seriesId }
            if (isCurated) {
                resolvedCuratedFlow.value = resolvedCuratedFlow.value + (seriesId to resolvedEpisodes)
            } else {
                archiveSeriesFlow.value = archiveSeriesFlow.value.map { item ->
                    if (item.id == seriesId) {
                        item.copy(
                            episodes = resolvedEpisodes,
                            episodesLoaded = true,
                            creator = "Archive.org • ${resolvedEpisodes.size} ep."
                        )
                    } else {
                        item
                    }
                }
            }
        }
    }

    suspend fun toggleFavorite(
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        currentlyFavorite: Boolean
    ): Result<Unit> {
        return cloudSync.setFavorite(
            userId = currentUserId,
            itemId = itemId,
            itemType = itemType,
            title = title,
            subtitle = subtitle,
            add = !currentlyFavorite
        )
    }

    suspend fun saveWatchProgress(
        itemId: String,
        itemType: String,
        seriesId: String?,
        title: String,
        subtitle: String,
        streamUrl: String,
        positionMs: Long,
        durationMs: Long
    ): Result<Unit> {
        return cloudSync.upsertWatchHistory(
            userId = currentUserId,
            itemId = itemId,
            itemType = itemType,
            seriesId = seriesId,
            title = title,
            subtitle = subtitle,
            streamUrl = streamUrl,
            positionMs = positionMs,
            durationMs = durationMs
        )
    }

    suspend fun clearHistory(): Result<Unit> {
        return cloudSync.clearHistory(currentUserId)
    }

    suspend fun importM3uPlaylist(name: String, url: String): Result<Int> {
        val playlistId = if (url.trim() == CatalogDataSource.PUBLIC_SPANISH_M3U_URL) {
            "iptv_org_es"
        } else {
            cloudSync.sanitizeDocId("pl_${UUID.randomUUID().toString().take(10)}")
        }

        return fetcher.fetchAndParse(playlistId = playlistId, url = url).map { parsedChannels ->
            dao.deleteChannelsForPlaylist(playlistId)
            dao.insertPlaylist(
                CustomPlaylistEntity(
                    id = playlistId,
                    name = name.ifBlank { "Lista IPTV" },
                    sourceUrl = url.trim(),
                    channelCount = parsedChannels.size
                )
            )
            dao.insertCustomChannels(parsedChannels)
            cloudSync.upsertPlaylist(
                userId = currentUserId,
                playlistId = playlistId,
                name = name.ifBlank { "Lista IPTV" },
                sourceUrl = url.trim(),
                channelCount = parsedChannels.size
            )
            parsedChannels.size
        }
    }

    suspend fun deletePlaylist(playlistId: String): Result<Unit> {
        dao.deleteChannelsForPlaylist(playlistId)
        dao.deletePlaylist(playlistId)
        return cloudSync.deletePlaylist(currentUserId, playlistId)
    }

    private fun CustomChannelEntity.toDomain(): TvChannel {
        val parsedCategory = runCatching { ChannelCategory.valueOf(categoryName) }
            .getOrDefault(ChannelCategory.CUSTOM)
        return TvChannel(
            id = id,
            number = number,
            name = name,
            category = parsedCategory,
            country = country,
            language = language,
            streamUrl = streamUrl,
            logoUrl = logoUrl,
            currentProgram = "Transmisión abierta vía lista M3U",
            isLive = true,
            isCustom = true,
            playlistId = playlistId
        )
    }
}
