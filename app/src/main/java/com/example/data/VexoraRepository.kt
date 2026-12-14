package com.example.data

import com.example.R
import com.example.data.local.CustomChannelEntity
import com.example.data.local.CustomMediaEntity
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.VexoraDao
import com.example.data.local.WatchHistoryEntity
import com.example.data.remote.FirebaseSyncRepository
import com.example.model.ChannelCategory
import com.example.model.CloudUserProfile
import com.example.model.CountryRegion
import com.example.model.CustomPlaylist
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.WatchProgress
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import java.util.UUID

class VexoraRepository(
    private val dao: VexoraDao,
    private val cloudSync: FirebaseSyncRepository?,
    private val currentUserId: String?,
    private val fetcher: M3uPlaylistFetcher = M3uPlaylistFetcher(),
    private val archiveFetcher: ArchiveCatalogFetcher = ArchiveCatalogFetcher()
) {
    val curatedSeries: List<TvSeries> = CatalogDataSource.curatedSeries

    private val stateMutationMutex = VexoraSessionCatalogStore.stateMutationMutex
    private val feedFetchSemaphore = Semaphore(8)
    private val giantIndexSemaphore = Semaphore(2)
    private val archiveSeriesFlow = VexoraSessionCatalogStore.archiveSeriesFlow
    private val resolvedCuratedFlow = VexoraSessionCatalogStore.resolvedCuratedFlow
    private val countryLiveChannelsFlow = VexoraSessionCatalogStore.countryLiveChannelsFlow
    private val preloadedPublicChannelsFlow = VexoraSessionCatalogStore.preloadedPublicChannelsFlow
    private val extraMirrorsByCanonicalNameFlow = VexoraSessionCatalogStore.extraMirrorsByCanonicalNameFlow
    private val archiveTotalFlow = VexoraSessionCatalogStore.archiveTotalFlow

    val customMedia: Flow<List<TvSeries>> = dao.observeCustomMedia().map { list ->
        list.map { it.toDomainSeries() }
    }

    val allSeries: Flow<List<TvSeries>> = combine(
        archiveSeriesFlow,
        resolvedCuratedFlow,
        customMedia
    ) { dynamicSeries, resolvedCurated, ownMedia ->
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
        (ownMedia + updatedCurated + dynamicSeries).distinctBy { it.id }
    }.flowOn(Dispatchers.Default)

    val archiveTotalAvailable: Flow<Int> = archiveTotalFlow

    data class PublicFeedBatchItem(
        val feedKey: String,
        val url: String,
        val defaultCategory: ChannelCategory,
        val languageLabel: String = "Español / Internacional",
        val maxChannels: Int = 80,
        val prioritizeSports: Boolean = false,
        val prioritizeCategory: ChannelCategory? = null,
        val forcedCountryCode: String? = null,
        val forcedCountryLabel: String? = null,
        val preferredGroups: Set<String> = emptySet(),
        val verifySignalStrength: Boolean = false
    )

    val allChannels: Flow<List<TvChannel>> = combine(
        dao.observeCustomChannels(),
        countryLiveChannelsFlow,
        preloadedPublicChannelsFlow,
        extraMirrorsByCanonicalNameFlow
    ) { customEntities, countryMap, publicChannels, mirrorIndex ->
        val hasCountry = countryMap.isNotEmpty()
        val hasCustom = customEntities.isNotEmpty()
        val hasMirrors = mirrorIndex.isNotEmpty()

        val baseList: List<TvChannel> = if (!hasCountry && !hasCustom) {
            ArrayList<TvChannel>(CatalogDataSource.curatedChannels.size + publicChannels.size).apply {
                addAll(CatalogDataSource.curatedChannels)
                addAll(publicChannels)
            }
        } else {
            val countrySize = if (hasCountry) countryMap.values.sumOf { it.size } else 0
            val merged = ArrayList<TvChannel>(
                CatalogDataSource.curatedChannels.size + countrySize + publicChannels.size + customEntities.size
            )
            merged.addAll(CatalogDataSource.curatedChannels)
            if (hasCountry) {
                for (list in countryMap.values) merged.addAll(list)
            }
            merged.addAll(publicChannels)
            if (hasCustom) {
                for (entity in customEntities) {
                    merged.add(ChannelLogoResolver.enrichChannel(entity.toDomain()))
                }
            }
            ChannelDeduplicator.deduplicate(merged)
        }

        if (!hasMirrors) {
            baseList
        } else {
            baseList.map { channel ->
                val canonical = ChannelDeduplicator.canonicalNameKey(channel.name)
                val extraMirrors = if (ChannelDeduplicator.isGenericPlaceholderName(canonical)) {
                    emptyList()
                } else {
                    mirrorIndex[canonical].orEmpty()
                }
                if (extraMirrors.isEmpty()) {
                    channel
                } else {
                    channel.copy(
                        fallbackStreamUrl = StreamResilienceEngine.mergeBackupUrls(
                            primaryUrl = channel.streamUrl,
                            existingFallback = channel.fallbackStreamUrl,
                            additionalUrls = extraMirrors
                        )
                    )
                }
            }
        }
    }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val userProfile: Flow<CloudUserProfile?> =
        if (cloudSync != null && !currentUserId.isNullOrBlank()) {
            cloudSync.observeUserProfile(currentUserId)
        } else {
            flowOf(null)
        }

    val favorites: Flow<List<FavoriteEntity>> =
        if (cloudSync != null && !currentUserId.isNullOrBlank()) {
            cloudSync.observeFavorites(currentUserId)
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
        } else {
            dao.observeFavorites()
        }

    val favoriteIds: Flow<Set<String>> = favorites.map { list ->
        list.map { it.itemId }.toSet()
    }

    val watchHistory: Flow<List<WatchProgress>> =
        if (cloudSync != null && !currentUserId.isNullOrBlank()) {
            cloudSync.observeWatchHistory(currentUserId)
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
        } else {
            dao.observeWatchHistory().map { list ->
                list.map { wh ->
                    WatchProgress(
                        itemId = wh.itemId,
                        itemType = wh.itemType,
                        seriesId = wh.seriesId,
                        title = wh.title,
                        subtitle = wh.subtitle,
                        streamUrl = wh.streamUrl,
                        positionMs = wh.positionMs,
                        durationMs = wh.durationMs,
                        lastWatchedAt = wh.lastWatchedAt
                    )
                }
            }
        }

    val customPlaylists: Flow<List<CustomPlaylist>> =
        if (cloudSync != null && !currentUserId.isNullOrBlank()) {
            combine(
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
        } else {
            dao.observeCustomPlaylists().map { localList ->
                localList.map { lp ->
                    CustomPlaylist(
                        id = lp.id,
                        name = lp.name,
                        sourceUrl = lp.sourceUrl,
                        channelCount = lp.channelCount,
                        addedAt = lp.addedAt
                    )
                }
            }
        }

    suspend fun syncUserProfile(user: FirebaseUser?): Result<Unit> =
        if (user != null && cloudSync != null) {
            cloudSync.ensureUserProfile(user)
        } else {
            Result.success(Unit)
        }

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

    suspend fun addPersonalMedia(
        title: String,
        genre: SeriesGenre,
        mediaUrl: String,
        notes: String
    ): Result<Unit> = runCatching {
        val cleanTitle = title.trim()
        val cleanUrl = mediaUrl.trim()
        require(cleanTitle.isNotEmpty()) { "Ingresa un título para tu película o video" }
        require(cleanUrl.isNotEmpty()) { "Selecciona un archivo o ingresa un enlace válido" }
        val id = "own_${UUID.randomUUID().toString().take(10)}"
        dao.insertCustomMedia(
            CustomMediaEntity(
                id = id,
                title = cleanTitle,
                genreName = genre.name,
                mediaUrl = cleanUrl,
                notes = notes.trim().ifBlank { "Copia propia agregada por el usuario" }
            )
        )
    }

    suspend fun deletePersonalMedia(mediaId: String): Result<Unit> = runCatching {
        dao.deleteCustomMedia(mediaId)
    }

    suspend fun loadArchiveSeriesPage(page: Int, genre: SeriesGenre, rows: Int = 50): Result<Int> {
        return archiveFetcher.fetchPublicDomainSeriesPage(
            page = page,
            genreFilter = genre,
            rows = rows
        ).mapCatching { pageResult ->
            stateMutationMutex.withLock {
                if (pageResult.totalAvailable > archiveTotalFlow.value) {
                    archiveTotalFlow.value = pageResult.totalAvailable
                }
                val existingIds = (curatedSeries.map { it.id } + archiveSeriesFlow.value.map { it.id }).toSet()
                val newItems = pageResult.items.filter { it.id !in existingIds }
                if (newItems.isNotEmpty()) {
                    archiveSeriesFlow.update { current -> current + newItems }
                }
                newItems.size
            }
        }
    }

    suspend fun searchArchiveSeries(query: String): Result<Int> {
        return archiveFetcher.searchPublicDomainSeries(
            searchTerm = query,
            rows = 35
        ).mapCatching { pageResult ->
            stateMutationMutex.withLock {
                val existingIds = (curatedSeries.map { it.id } + archiveSeriesFlow.value.map { it.id }).toSet()
                val newItems = pageResult.items.filter { it.id !in existingIds }
                if (newItems.isNotEmpty()) {
                    archiveSeriesFlow.update { current -> current + newItems }
                }
                newItems.size
            }
        }
    }

    suspend fun loadPublicChannelFeedsBatch(
        specs: List<PublicFeedBatchItem>,
        maxPreloadedTotal: Int = 60_000,
        skipAlreadyLoaded: Boolean = true
    ): Int {
        val effectiveSpecs = if (skipAlreadyLoaded) {
            specs.filter { it.feedKey !in VexoraSessionCatalogStore.loadedFeedKeys }
        } else {
            specs
        }
        if (effectiveSpecs.isEmpty()) return 0
        val fetched = coroutineScope {
            effectiveSpecs.map { spec ->
                async(Dispatchers.IO) {
                    val isGiantIndex = spec.maxChannels >= 10_000
                    val timeoutMs = if (isGiantIndex) 18_000L else 12_000L
                    val parsed = feedFetchSemaphore.withPermit {
                        suspend fun executeFetch() = kotlinx.coroutines.withTimeoutOrNull(timeoutMs) {
                            fetcher.fetchAndParseWithMirrors(
                                playlistId = "pub_${spec.feedKey}",
                                url = spec.url,
                                maxChannels = spec.maxChannels,
                                skipGeoBlocked = false,
                                prioritizeSports = spec.prioritizeSports,
                                prioritizeCategory = spec.prioritizeCategory,
                                skipWeakSignals = false,
                                requireHttpsSignals = false,
                                preferredGroups = spec.preferredGroups
                            ).getOrNull()
                        }
                        if (isGiantIndex) {
                            giantIndexSemaphore.withPermit { executeFetch() }
                        } else {
                            executeFetch()
                        }
                    } ?: return@async spec to null

                    val sortedChannels = if (spec.verifySignalStrength && parsed.channels.isNotEmpty()) {
                        val verified = fetcher.filterVerifiedStrongSignals(
                            channels = parsed.channels,
                            maxKeep = spec.maxChannels,
                            maxCandidatesToProbe = minOf(maxOf(spec.maxChannels + 20, 60), 90)
                        )
                        if (verified.isNotEmpty()) verified else parsed.channels
                    } else if (parsed.channels.size > spec.maxChannels) {
                        parsed.channels
                            .sortedByDescending { it.streamUrl.startsWith("https://", ignoreCase = true) }
                            .take(spec.maxChannels)
                    } else {
                        parsed.channels
                    }
                    spec to parsed.copy(channels = sortedChannels)
                }
            }.awaitAll()
        }
        return stateMutationMutex.withLock {
            val existingPreloaded = preloadedPublicChannelsFlow.value
            val expectedCap = CatalogDataSource.curatedChannels.size + existingPreloaded.size
            val existingIds = HashSet<String>(expectedCap)
            val existingUrls = HashSet<String>(expectedCap)
            val existingNames = HashSet<String>(expectedCap)
            collectExistingChannelKeys(CatalogDataSource.curatedChannels, existingIds, existingUrls, existingNames)
            collectExistingChannelKeys(existingPreloaded, existingIds, existingUrls, existingNames)

            val mirrorUpdates = mutableMapOf<String, MutableList<String>>()
            val newChannels = mutableListOf<TvChannel>()
            var baseIndex = existingPreloaded.size

            fetched.forEach { (spec, parsedOutput) ->
                if (parsedOutput == null) return@forEach
                VexoraSessionCatalogStore.loadedFeedKeys.add(spec.feedKey)
                parsedOutput.extraMirrorsByCanonicalName.forEach { (k, urls) ->
                    mirrorUpdates.getOrPut(k) { mutableListOf() }.addAll(urls)
                }
                parsedOutput.channels.forEachIndexed { idx, entity ->
                    if (existingPreloaded.size + newChannels.size >= maxPreloadedTotal) return@forEachIndexed
                    val urlKey = ChannelDeduplicator.normalizeStreamUrl(entity.streamUrl)
                    val nameKey = ChannelDeduplicator.canonicalNameKey(entity.name)
                    if (urlKey.isNotEmpty() && !existingUrls.add(urlKey)) return@forEachIndexed
                    if (!ChannelDeduplicator.isGenericPlaceholderName(nameKey) && !existingNames.add(nameKey)) {
                        mirrorUpdates.getOrPut(nameKey) { mutableListOf() }.add(entity.streamUrl)
                        return@forEachIndexed
                    }
                    var candidateId = "pub_${spec.feedKey}_${idx + 1}"
                    if (!existingIds.add(candidateId)) {
                        candidateId = "pub_${spec.feedKey}_${baseIndex + 1}_${idx + 1}"
                        if (!existingIds.add(candidateId)) return@forEachIndexed
                    }
                    val parsedCategory = runCatching { ChannelCategory.valueOf(entity.categoryName) }
                        .getOrDefault(spec.defaultCategory)
                    val finalCategory = if (parsedCategory == ChannelCategory.ENTERTAINMENT) {
                        spec.defaultCategory
                    } else {
                        parsedCategory
                    }
                    val resolvedCountryName = spec.forcedCountryLabel
                        ?: if (entity.country == "Global" && spec.forcedCountryCode != null) {
                            spec.forcedCountryCode.uppercase()
                        } else {
                            entity.country
                        }
                    val baseChannel = TvChannel(
                        id = candidateId,
                        number = (700 + baseIndex + 1).toString(),
                        name = entity.name,
                        category = finalCategory,
                        country = resolvedCountryName,
                        language = spec.languageLabel,
                        streamUrl = entity.streamUrl,
                        logoUrl = entity.logoUrl,
                        currentProgram = "Señal en vivo • ${spec.forcedCountryLabel ?: finalCategory.labelEs}",
                        isLive = true,
                        playlistId = "pub_${spec.feedKey}",
                        countryCode = spec.forcedCountryCode ?: "all"
                    )
                    baseIndex++
                    newChannels.add(
                        ChannelLogoResolver.enrichChannel(
                            baseChannel.copy(
                                countryCode = spec.forcedCountryCode
                                    ?: CatalogCountryExtensions.inferChannelCountryCode(baseChannel)
                            )
                        )
                    )
                }
            }
            if (mirrorUpdates.isNotEmpty()) {
                recordMirrors(mirrorUpdates)
            }
            if (newChannels.isNotEmpty()) {
                preloadedPublicChannelsFlow.update { existing ->
                    existing + newChannels
                }
            }
            newChannels.size
        }
    }

    suspend fun getCurrentChannelsSnapshot(): List<TvChannel> = stateMutationMutex.withLock {
        val publicChannels = preloadedPublicChannelsFlow.value
        val mirrorIndex = extraMirrorsByCanonicalNameFlow.value
        val baseList = ArrayList<TvChannel>(CatalogDataSource.curatedChannels.size + publicChannels.size).apply {
            addAll(CatalogDataSource.curatedChannels)
            addAll(publicChannels)
        }
        if (mirrorIndex.isEmpty()) {
            baseList
        } else {
            baseList.map { channel ->
                val canonical = ChannelDeduplicator.canonicalNameKey(channel.name)
                val extraMirrors = if (ChannelDeduplicator.isGenericPlaceholderName(canonical)) {
                    emptyList()
                } else {
                    mirrorIndex[canonical].orEmpty()
                }
                if (extraMirrors.isEmpty()) {
                    channel
                } else {
                    channel.copy(
                        fallbackStreamUrl = StreamResilienceEngine.mergeBackupUrls(
                            primaryUrl = channel.streamUrl,
                            existingFallback = channel.fallbackStreamUrl,
                            additionalUrls = extraMirrors
                        )
                    )
                }
            }
        }
    }

    suspend fun loadPublicChannelFeed(
        feedKey: String,
        url: String,
        defaultCategory: ChannelCategory,
        languageLabel: String = "Español / Internacional",
        maxChannels: Int = 120,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null,
        forcedCountryCode: String? = null,
        forcedCountryLabel: String? = null,
        preferredGroups: Set<String> = emptySet(),
        verifySignalStrength: Boolean = false
    ): Result<Int> {
        return fetcher.fetchAndParseWithMirrors(
            playlistId = "pub_$feedKey",
            url = url,
            maxChannels = maxChannels,
            skipGeoBlocked = false,
            prioritizeSports = prioritizeSports,
            prioritizeCategory = prioritizeCategory,
            skipWeakSignals = false,
            requireHttpsSignals = false,
            preferredGroups = preferredGroups
        ).mapCatching { parsedOutput ->
            val resolvedChannels = if (verifySignalStrength && parsedOutput.channels.isNotEmpty()) {
                val verified = fetcher.filterVerifiedStrongSignals(
                    channels = parsedOutput.channels,
                    maxKeep = maxChannels,
                    maxCandidatesToProbe = minOf(maxOf(maxChannels + 20, 60), 90)
                )
                if (verified.isNotEmpty()) verified else parsedOutput.channels
            } else {
                parsedOutput.channels
                    .sortedByDescending { it.streamUrl.startsWith("https://", ignoreCase = true) }
                    .take(maxChannels)
            }
            stateMutationMutex.withLock {
                val parsed = resolvedChannels
                val existingPreloaded = preloadedPublicChannelsFlow.value
                val expectedCap = CatalogDataSource.curatedChannels.size + existingPreloaded.size
                val existingIds = HashSet<String>(expectedCap)
                val existingUrls = HashSet<String>(expectedCap)
                val existingNames = HashSet<String>(expectedCap)
                collectExistingChannelKeys(CatalogDataSource.curatedChannels, existingIds, existingUrls, existingNames)
                collectExistingChannelKeys(existingPreloaded, existingIds, existingUrls, existingNames)

                val mirrorUpdates = mutableMapOf<String, MutableList<String>>()
                parsedOutput.extraMirrorsByCanonicalName.forEach { (k, urls) ->
                    mirrorUpdates.getOrPut(k) { mutableListOf() }.addAll(urls)
                }
                val baseIndex = preloadedPublicChannelsFlow.value.size
                val mapped = parsed.mapIndexedNotNull { idx, entity ->
                    val urlKey = ChannelDeduplicator.normalizeStreamUrl(entity.streamUrl)
                    val nameKey = ChannelDeduplicator.canonicalNameKey(entity.name)
                    if (urlKey.isNotEmpty() && !existingUrls.add(urlKey)) return@mapIndexedNotNull null
                    if (!ChannelDeduplicator.isGenericPlaceholderName(nameKey) && !existingNames.add(nameKey)) {
                        mirrorUpdates.getOrPut(nameKey) { mutableListOf() }.add(entity.streamUrl)
                        return@mapIndexedNotNull null
                    }
                    var candidateId = "pub_${feedKey}_${idx + 1}"
                    if (!existingIds.add(candidateId)) {
                        candidateId = "pub_${feedKey}_${baseIndex + 1}_${idx + 1}"
                        if (!existingIds.add(candidateId)) return@mapIndexedNotNull null
                    }
                    val parsedCategory = runCatching { ChannelCategory.valueOf(entity.categoryName) }
                        .getOrDefault(defaultCategory)
                    val finalCategory = if (parsedCategory == ChannelCategory.ENTERTAINMENT) {
                        defaultCategory
                    } else {
                        parsedCategory
                    }
                    val resolvedCountryName = forcedCountryLabel
                        ?: if (entity.country == "Global" && forcedCountryCode != null) {
                            forcedCountryCode.uppercase()
                        } else {
                            entity.country
                        }
                    val baseChannel = TvChannel(
                        id = candidateId,
                        number = (700 + baseIndex + idx + 1).toString(),
                        name = entity.name,
                        category = finalCategory,
                        country = resolvedCountryName,
                        language = languageLabel,
                        streamUrl = entity.streamUrl,
                        logoUrl = entity.logoUrl,
                        currentProgram = "Señal en vivo • ${forcedCountryLabel ?: finalCategory.labelEs}",
                        isLive = true,
                        playlistId = "pub_$feedKey",
                        countryCode = forcedCountryCode ?: "all"
                    )
                    ChannelLogoResolver.enrichChannel(
                        baseChannel.copy(
                            countryCode = forcedCountryCode
                                ?: CatalogCountryExtensions.inferChannelCountryCode(baseChannel)
                        )
                    )
                }
                if (mirrorUpdates.isNotEmpty()) {
                    recordMirrors(mirrorUpdates)
                }
                if (mapped.isNotEmpty()) {
                    preloadedPublicChannelsFlow.update { existing ->
                        ChannelDeduplicator.deduplicate(existing + mapped)
                    }
                }
                mapped.size
            }
        }
    }

    suspend fun loadCountryCatalog(country: CountryRegion, page: Int = 1): Result<Unit> {
        if (country == CountryRegion.ALL) return Result.success(Unit)
        val channelsUrl = country.iptvOrgUrl
        if (channelsUrl != null && !countryLiveChannelsFlow.value.containsKey(country.code)) {
            fetcher.fetchAndParseWithMirrors(
                playlistId = "country_${country.code}",
                url = channelsUrl,
                maxChannels = 1_500,
                skipGeoBlocked = false,
                prioritizeSports = true,
                skipWeakSignals = false,
                requireHttpsSignals = false
            ).onSuccess { parsedOutput ->
                if (parsedOutput.extraMirrorsByCanonicalName.isNotEmpty()) {
                    recordMirrors(parsedOutput.extraMirrorsByCanonicalName)
                }
                val parsed = parsedOutput.channels
                    .sortedByDescending { it.streamUrl.startsWith("https://", ignoreCase = true) }
                val mapped = ChannelDeduplicator.deduplicate(
                    parsed.mapIndexed { idx, entity ->
                        val parsedCategory = runCatching { ChannelCategory.valueOf(entity.categoryName) }
                            .getOrDefault(ChannelCategory.ENTERTAINMENT)
                        ChannelLogoResolver.enrichChannel(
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
                        )
                    }
                )
                stateMutationMutex.withLock {
                    countryLiveChannelsFlow.update { it + (country.code to mapped) }
                }
            }
        }

        return archiveFetcher.fetchCountrySeriesPage(
            country = country,
            page = page,
            rows = 40
        ).mapCatching { pageResult ->
            stateMutationMutex.withLock {
                if (pageResult.totalAvailable > archiveTotalFlow.value) {
                    archiveTotalFlow.value = pageResult.totalAvailable
                }
                val fetchedById = pageResult.items.associateBy { it.id }
                archiveSeriesFlow.update { current ->
                    val updatedExisting = current.map { existing ->
                        if (existing.id in fetchedById && existing.countryCode == "all") {
                            existing.copy(countryCode = country.code)
                        } else {
                            existing
                        }
                    }
                    val existingIds = (curatedSeries.map { it.id } + updatedExisting.map { it.id }).toSet()
                    val newItems = pageResult.items.filter { it.id !in existingIds }
                    updatedExisting + newItems
                }
            }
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
        ).mapCatching { resolvedEpisodes ->
            if (resolvedEpisodes.isEmpty()) return@mapCatching
            stateMutationMutex.withLock {
                val isCurated = curatedSeries.any { it.id == seriesId }
                if (isCurated) {
                    resolvedCuratedFlow.update { it + (seriesId to resolvedEpisodes) }
                } else {
                    archiveSeriesFlow.update { current ->
                        current.map { item ->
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
        }
    }

    suspend fun toggleFavorite(
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        currentlyFavorite: Boolean
    ): Result<Unit> {
        return if (cloudSync != null && !currentUserId.isNullOrBlank()) {
            cloudSync.setFavorite(
                userId = currentUserId,
                itemId = itemId,
                itemType = itemType,
                title = title,
                subtitle = subtitle,
                add = !currentlyFavorite
            )
        } else {
            runCatching {
                if (currentlyFavorite) {
                    dao.deleteFavorite(itemId)
                } else {
                    dao.insertFavorite(
                        FavoriteEntity(
                            itemId = itemId,
                            itemType = itemType,
                            title = title,
                            subtitle = subtitle
                        )
                    )
                }
            }
        }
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
        return if (cloudSync != null && !currentUserId.isNullOrBlank()) {
            cloudSync.upsertWatchHistory(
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
        } else {
            runCatching {
                dao.upsertWatchHistory(
                    WatchHistoryEntity(
                        itemId = itemId,
                        itemType = itemType,
                        seriesId = seriesId,
                        title = title,
                        subtitle = subtitle,
                        streamUrl = streamUrl,
                        positionMs = positionMs,
                        durationMs = durationMs
                    )
                )
            }
        }
    }

    suspend fun clearHistory(): Result<Unit> {
        return if (cloudSync != null && !currentUserId.isNullOrBlank()) {
            cloudSync.clearHistory(currentUserId)
        } else {
            runCatching { dao.clearWatchHistory() }
        }
    }

    suspend fun importM3uPlaylist(name: String, url: String): Result<Int> {
        val cleanUrl = url.trim()
        val matchedPublicFeed = CatalogDataSource.allPublicIptvFeeds.find { it.url == cleanUrl }
        val playlistId = matchedPublicFeed?.feedKey?.let { "pub_$it" } ?: when (cleanUrl) {
            CatalogDataSource.PUBLIC_SPANISH_M3U_URL -> "iptv_org_es"
            CatalogDataSource.PUBLIC_MOVIES_M3U_URL -> "iptv_org_movies"
            CatalogDataSource.PUBLIC_SERIES_M3U_URL -> "iptv_org_series"
            CatalogDataSource.PUBLIC_CLASSIC_M3U_URL -> "iptv_org_classic"
            CatalogDataSource.PUBLIC_SPORTS_M3U_URL -> "iptv_org_sports"
            CatalogDataSource.PUBLIC_GUATEMALA_M3U_URL -> "iptv_org_gt"
            CatalogDataSource.PUBLIC_USA_M3U_URL -> "iptv_org_us"
            CatalogDataSource.PUBLIC_EL_SALVADOR_M3U_URL -> "iptv_org_sv"
            CatalogDataSource.PUBLIC_HONDURAS_M3U_URL -> "iptv_org_hn"
            CatalogDataSource.PUBLIC_COSTA_RICA_M3U_URL -> "iptv_org_cr"
            CatalogDataSource.PUBLIC_PANAMA_M3U_URL -> "iptv_org_pa"
            CatalogDataSource.ACIPTV_TESTCHANNEL_M3U_URL -> "aciptv_testchannel"
            CatalogDataSource.PUBLIC_BRAZIL_M3U_URL -> "iptv_org_br"
            CatalogDataSource.PUBLIC_PORTUGUESE_M3U_URL -> "iptv_org_por"
            CatalogDataSource.IPTV_ORG_INDEX_M3U_URL -> "iptv_org_index"
            CatalogDataSource.FREE_TV_IPTV_M3U_URL -> "free_tv_iptv"
            CatalogDataSource.FREE_TV_USA_M3U_URL -> "free_tv_usa"
            else -> {
                val cleaned = "pl_${UUID.randomUUID().toString().take(10)}"
                cloudSync?.sanitizeDocId(cleaned) ?: cleaned
            }
        }

        val maxLimit = when {
            cleanUrl == CatalogDataSource.IPTV_ORG_INDEX_M3U_URL ||
                cleanUrl == CatalogDataSource.IPTV_ORG_CATEGORY_M3U_URL ||
                cleanUrl == CatalogDataSource.IPTV_ORG_COUNTRY_M3U_URL ||
                cleanUrl == CatalogDataSource.IPTV_ORG_LANGUAGE_M3U_URL -> 25_000
            cleanUrl == CatalogDataSource.ACIPTV_TESTCHANNEL_M3U_URL -> 15_000
            matchedPublicFeed != null -> maxOf(matchedPublicFeed.maxChannels, 5_000)
            else -> 5_000
        }

        return fetcher.fetchAndParseWithMirrors(
            playlistId = playlistId,
            url = cleanUrl,
            maxChannels = maxLimit,
            skipGeoBlocked = false,
            prioritizeSports = true,
            skipWeakSignals = false,
            requireHttpsSignals = false,
            preferredGroups = if (cleanUrl == CatalogDataSource.ACIPTV_TESTCHANNEL_M3U_URL) {
                setOf("Spanish", "Portuguese", "Undefined", "English")
            } else {
                emptySet()
            }
        ).mapCatching { parsedOutput ->
            val parsedChannels = parsedOutput.channels
            val existingPreloaded = preloadedPublicChannelsFlow.value
            val expectedCap = CatalogDataSource.curatedChannels.size + existingPreloaded.size
            val existingIds = HashSet<String>(expectedCap)
            val existingUrls = HashSet<String>(expectedCap)
            val existingNames = HashSet<String>(expectedCap)
            collectExistingChannelKeys(CatalogDataSource.curatedChannels, existingIds, existingUrls, existingNames)
            collectExistingChannelKeys(existingPreloaded, existingIds, existingUrls, existingNames)

            val mirrorUpdates = mutableMapOf<String, MutableList<String>>()
            parsedOutput.extraMirrorsByCanonicalName.forEach { (k, urls) ->
                mirrorUpdates.getOrPut(k) { mutableListOf() }.addAll(urls)
            }
            val uniqueChannels = parsedChannels.filter { entity ->
                val urlKey = ChannelDeduplicator.normalizeStreamUrl(entity.streamUrl)
                val nameKey = ChannelDeduplicator.canonicalNameKey(entity.name)
                val newUrl = urlKey.isEmpty() || existingUrls.add(urlKey)
                val newName = ChannelDeduplicator.isGenericPlaceholderName(nameKey) || existingNames.add(nameKey)
                if (newUrl && !newName) {
                    mirrorUpdates.getOrPut(nameKey) { mutableListOf() }.add(entity.streamUrl)
                }
                newUrl && newName
            }
            if (mirrorUpdates.isNotEmpty()) {
                recordMirrors(mirrorUpdates)
            }

            dao.deleteChannelsForPlaylist(playlistId)
            dao.insertPlaylist(
                CustomPlaylistEntity(
                    id = playlistId,
                    name = name.ifBlank { "Lista IPTV" },
                    sourceUrl = cleanUrl,
                    channelCount = uniqueChannels.size
                )
            )
            if (uniqueChannels.isNotEmpty()) {
                dao.insertCustomChannels(uniqueChannels)
            }
            if (cloudSync != null && !currentUserId.isNullOrBlank()) {
                cloudSync.upsertPlaylist(
                    userId = currentUserId,
                    playlistId = playlistId,
                    name = name.ifBlank { "Lista IPTV" },
                    sourceUrl = cleanUrl,
                    channelCount = uniqueChannels.size
                )
            }
            uniqueChannels.size
        }
    }

    suspend fun deletePlaylist(playlistId: String): Result<Unit> = runCatching {
        dao.deleteChannelsForPlaylist(playlistId)
        dao.deletePlaylist(playlistId)
        if (cloudSync != null && !currentUserId.isNullOrBlank()) {
            cloudSync.deletePlaylist(currentUserId, playlistId).getOrThrow()
        }
    }

    private fun CustomChannelEntity.toDomain(): TvChannel {
        val parsedCategory = runCatching { ChannelCategory.valueOf(categoryName) }
            .getOrDefault(ChannelCategory.ENTERTAINMENT)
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

    private fun CustomMediaEntity.toDomainSeries(): TvSeries {
        val parsedGenre = runCatching { SeriesGenre.valueOf(genreName) }
            .getOrDefault(SeriesGenre.MOVIES)
        return TvSeries(
            id = id,
            title = title,
            genre = parsedGenre,
            year = 2026,
            ratingLabel = "Propia",
            creator = "Mi copia propia",
            synopsis = notes,
            posterResId = R.drawable.img_series_retro,
            bannerResId = R.drawable.img_hero_cosmos,
            episodesLoaded = true,
            countryCode = "all",
            episodes = listOf(
                Episode(
                    id = "${id}_ep_1",
                    seriesId = id,
                    season = 1,
                    episodeNumber = 1,
                    title = title,
                    description = notes,
                    durationLabel = "Propia",
                    durationSeconds = 3600L,
                    streamUrl = mediaUrl
                )
            )
        )
    }

    private fun recordMirrors(updates: Map<String, List<String>>) {
        if (updates.isEmpty()) return
        extraMirrorsByCanonicalNameFlow.update { existing ->
            val current = existing.toMutableMap()
            updates.forEach { (key, urls) ->
                if (current.size < 8_000 || current.containsKey(key)) {
                    val merged = ((current[key] ?: emptyList()) + urls).distinct().take(6)
                    current[key] = merged
                }
            }
            current
        }
    }

    private fun collectExistingChannelKeys(
        source: List<TvChannel>,
        existingIds: HashSet<String>,
        existingUrls: HashSet<String>,
        existingNames: HashSet<String>
    ) {
        for (channel in source) {
            existingIds.add(channel.id)
            val urlKey = ChannelDeduplicator.normalizeStreamUrl(channel.streamUrl)
            if (urlKey.isNotEmpty()) existingUrls.add(urlKey)
            val nameKey = ChannelDeduplicator.canonicalNameKey(channel.name)
            if (!ChannelDeduplicator.isGenericPlaceholderName(nameKey)) existingNames.add(nameKey)
        }
    }
}
