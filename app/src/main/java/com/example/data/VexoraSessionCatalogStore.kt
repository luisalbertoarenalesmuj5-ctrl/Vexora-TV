package com.example.data

import com.example.model.Episode
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.ui.PrecomputedChannelRails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import java.util.concurrent.ConcurrentHashMap

/**
 * Process-scoped reactive cache shared between the startup preloader and VexoraRepository
 * so channels, mirrors, precomputed category rails, and Archive.org movies/series loaded
 * during startup are instantly available in HomeScreen without duplicate Wi-Fi downloads
 * or main-thread UI stalls.
 */
object VexoraSessionCatalogStore {
    val stateMutationMutex = Mutex()
    val archiveSeriesFlow = MutableStateFlow<List<TvSeries>>(emptyList())
    val smartSearchSeriesFlow = MutableStateFlow<List<TvSeries>>(emptyList())
    val resolvedCuratedFlow = MutableStateFlow<Map<String, List<Episode>>>(emptyMap())
    val countryLiveChannelsFlow = MutableStateFlow<Map<String, List<TvChannel>>>(emptyMap())
    val preloadedPublicChannelsFlow = MutableStateFlow<List<TvChannel>>(emptyList())
    val extraMirrorsByCanonicalNameFlow = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val archiveTotalFlow = MutableStateFlow(23_600)

    val loadedFeedKeys: MutableSet<String> = ConcurrentHashMap.newKeySet()
    val removedDeadChannelIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    val precomputedChannelRailsFlow = MutableStateFlow<PrecomputedChannelRails?>(null)

    val tier1ChannelsLoaded = MutableStateFlow(false)
    val allPublicChannelsLoaded = MutableStateFlow(false)
    val archiveCoreLoaded = MutableStateFlow(false)

    fun reset() {
        archiveSeriesFlow.value = emptyList()
        smartSearchSeriesFlow.value = emptyList()
        resolvedCuratedFlow.value = emptyMap()
        countryLiveChannelsFlow.value = emptyMap()
        preloadedPublicChannelsFlow.value = emptyList()
        extraMirrorsByCanonicalNameFlow.value = emptyMap()
        archiveTotalFlow.value = 23_600
        loadedFeedKeys.clear()
        removedDeadChannelIdsFlow.value = emptySet()
        precomputedChannelRailsFlow.value = null
        tier1ChannelsLoaded.value = false
        allPublicChannelsLoaded.value = false
        archiveCoreLoaded.value = false
    }
}
