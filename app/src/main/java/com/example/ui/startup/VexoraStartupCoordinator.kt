package com.example.ui.startup

import android.content.Context
import androidx.annotation.VisibleForTesting
import com.example.data.CatalogDataSource
import com.example.data.StreamResilienceEngine
import com.example.data.VexoraNetworkTuning
import com.example.data.VexoraRepository
import com.example.data.VexoraSessionCatalogStore
import com.example.data.local.VexoraDatabase
import com.example.model.ChannelCategory
import com.example.model.SeriesGenre
import com.example.ui.VexoraChannelIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class VexoraStartupUiState(
    val progress: Float = 0f,
    val statusMessage: String = "Iniciando VEXORA TV...",
    val detailMessage: String = "Preparando motor de transmisión",
    val channelsLoaded: Int = 0,
    val mediaLoaded: Int = 0,
    val categoriesLoaded: Int = 0,
    val isError: Boolean = false,
    val errorTitle: String? = null,
    val errorMessage: String? = null,
    val isComplete: Boolean = false
) {
    val progressPercent: Int
        get() = (progress.coerceIn(0f, 1f) * 100f).toInt()
}

interface StartupCatalogBackend {
    fun hasInternetConnection(context: Context): Boolean
    suspend fun initializeLocalEngine(context: Context): StartupLocalSnapshot
    suspend fun checkServerConnectivity(context: Context): Boolean
    suspend fun loadChannelBatch(context: Context, batchIndex: Int, totalBatches: Int): StartupBatchOutcome
    suspend fun loadMediaGenreStep(context: Context, stepIndex: Int, totalSteps: Int): StartupMediaOutcome
    suspend fun prepareCategoriesAndContent(context: Context): Int
}

data class StartupLocalSnapshot(
    val localChannelsCount: Int,
    val localSeriesCount: Int
)

data class StartupBatchOutcome(
    val success: Boolean,
    val totalChannelsAvailable: Int
)

data class StartupMediaOutcome(
    val success: Boolean,
    val totalMediaAvailable: Int
)

object VexoraStartupCoordinator {

    @VisibleForTesting
    internal var backendOverride: StartupCatalogBackend? = null

    fun activeBackend(): StartupCatalogBackend = backendOverride ?: RealStartupCatalogBackend

    suspend fun runStartupSequence(
        context: Context,
        onStateUpdate: (VexoraStartupUiState) -> Unit,
        onReady: () -> Unit
    ) {
        val backend = activeBackend()
        val totalChannelBatches = 10
        val totalMediaSteps = 4

        onStateUpdate(
            VexoraStartupUiState(
                progress = 0.04f,
                statusMessage = "Iniciando VEXORA TV...",
                detailMessage = "Inicializando reproductor y base local"
            )
        )

        val localSnapshot = runCatching {
            backend.initializeLocalEngine(context)
        }.getOrElse {
            StartupLocalSnapshot(0, 0)
        }

        onStateUpdate(
            VexoraStartupUiState(
                progress = 0.14f,
                statusMessage = "Iniciando VEXORA TV...",
                detailMessage = "Verificando conexión a Internet",
                channelsLoaded = localSnapshot.localChannelsCount,
                mediaLoaded = localSnapshot.localSeriesCount
            )
        )

        // Real Internet Check #1
        if (!backend.hasInternetConnection(context)) {
            onStateUpdate(
                VexoraStartupUiState(
                    progress = 0.14f,
                    statusMessage = "Sin conexión a Internet",
                    detailMessage = "Comprueba tu red Wi-Fi o datos móviles",
                    channelsLoaded = 0,
                    mediaLoaded = localSnapshot.localSeriesCount,
                    isError = true,
                    errorTitle = "Sin conexión a Internet",
                    errorMessage = "VEXORA TV necesita conexión para cargar canales en vivo, películas y series. Revisa tu Wi-Fi o datos móviles e intenta de nuevo."
                )
            )
            return
        }

        onStateUpdate(
            VexoraStartupUiState(
                progress = 0.22f,
                statusMessage = "Conectando con el servidor...",
                detailMessage = "Estableciendo enlace seguro de señales",
                channelsLoaded = localSnapshot.localChannelsCount,
                mediaLoaded = localSnapshot.localSeriesCount
            )
        )

        val serverReachable = runCatching {
            backend.checkServerConnectivity(context)
        }.getOrDefault(false)

        if (!serverReachable) {
            onStateUpdate(
                VexoraStartupUiState(
                    progress = 0.22f,
                    statusMessage = "Error de conexión",
                    detailMessage = "El servidor no respondió a tiempo",
                    channelsLoaded = 0,
                    mediaLoaded = localSnapshot.localSeriesCount,
                    isError = true,
                    errorTitle = "No se pudo conectar con el servidor",
                    errorMessage = "Tu red no responde o no tiene acceso estable a Internet. Comprueba la señal Wi-Fi y presiona Reintentar."
                )
            )
            return
        }

        onStateUpdate(
            VexoraStartupUiState(
                progress = 0.28f,
                statusMessage = "Cargando canales...",
                detailMessage = "Conectado • descargando listas en vivo",
                channelsLoaded = localSnapshot.localChannelsCount,
                mediaLoaded = localSnapshot.localSeriesCount
            )
        )

        var successfulChannelBatches = 0
        var latestChannelsCount = localSnapshot.localChannelsCount

        for (batchIdx in 0 until totalChannelBatches) {
            if (!backend.hasInternetConnection(context)) {
                onStateUpdate(
                    VexoraStartupUiState(
                        progress = 0.28f + (0.44f * (batchIdx.toFloat() / totalChannelBatches)),
                        statusMessage = "Conexión interrumpida",
                        detailMessage = "Se perdió el acceso a Internet durante la carga",
                        channelsLoaded = 0,
                        mediaLoaded = localSnapshot.localSeriesCount,
                        isError = true,
                        errorTitle = "Se perdió la conexión a Internet",
                        errorMessage = "La conexión Wi-Fi o de datos se desconectó antes de terminar de cargar los canales. Revisa tu red y reintenta."
                    )
                )
                return
            }

            val outcome = runCatching {
                backend.loadChannelBatch(context, batchIdx, totalChannelBatches)
            }.getOrElse {
                StartupBatchOutcome(success = false, totalChannelsAvailable = latestChannelsCount)
            }

            if (outcome.success) {
                successfulChannelBatches++
            }
            latestChannelsCount = outcome.totalChannelsAvailable

            val fraction = (batchIdx + 1).toFloat() / totalChannelBatches.toFloat()
            val realProgress = 0.28f + (0.44f * fraction) // 0.28 -> 0.72

            onStateUpdate(
                VexoraStartupUiState(
                    progress = realProgress,
                    statusMessage = "Cargando canales...",
                    detailMessage = if (latestChannelsCount > 0 && successfulChannelBatches > 0) {
                        "$latestChannelsCount canales sincronizados (${batchIdx + 1}/$totalChannelBatches)"
                    } else {
                        "Sincronizando bloque ${batchIdx + 1} de $totalChannelBatches"
                    },
                    channelsLoaded = latestChannelsCount,
                    mediaLoaded = localSnapshot.localSeriesCount
                )
            )
        }

        onStateUpdate(
            VexoraStartupUiState(
                progress = 0.72f,
                statusMessage = "Preparando películas y series...",
                detailMessage = "Cargando catálogo bajo demanda",
                channelsLoaded = latestChannelsCount,
                mediaLoaded = localSnapshot.localSeriesCount
            )
        )

        var successfulMediaSteps = 0
        var latestMediaCount = localSnapshot.localSeriesCount

        for (stepIdx in 0 until totalMediaSteps) {
            if (!backend.hasInternetConnection(context)) {
                onStateUpdate(
                    VexoraStartupUiState(
                        progress = 0.72f + (0.18f * (stepIdx.toFloat() / totalMediaSteps)),
                        statusMessage = "Conexión interrumpida",
                        detailMessage = "No hay Internet para completar películas y series",
                        channelsLoaded = latestChannelsCount,
                        mediaLoaded = latestMediaCount,
                        isError = true,
                        errorTitle = "Sin conexión a Internet",
                        errorMessage = "Se perdió la conexión mientras se preparaban las películas y series. Toca Reintentar cuando vuelva Internet."
                    )
                )
                return
            }

            val mediaOutcome = runCatching {
                backend.loadMediaGenreStep(context, stepIdx, totalMediaSteps)
            }.getOrElse {
                StartupMediaOutcome(success = false, totalMediaAvailable = latestMediaCount)
            }

            if (mediaOutcome.success) {
                successfulMediaSteps++
            }
            latestMediaCount = mediaOutcome.totalMediaAvailable

            val mediaFraction = (stepIdx + 1).toFloat() / totalMediaSteps.toFloat()
            val realProgress = 0.72f + (0.18f * mediaFraction) // 0.72 -> 0.90

            onStateUpdate(
                VexoraStartupUiState(
                    progress = realProgress,
                    statusMessage = "Preparando películas y series...",
                    detailMessage = "$latestMediaCount títulos preparados (${stepIdx + 1}/$totalMediaSteps)",
                    channelsLoaded = latestChannelsCount,
                    mediaLoaded = latestMediaCount
                )
            )
        }

        // Strict truthfulness guard: never claim channels & content loaded if remote network failed completely
        if (successfulChannelBatches == 0 && successfulMediaSteps == 0) {
            onStateUpdate(
                VexoraStartupUiState(
                    progress = 0.72f,
                    statusMessage = "No se pudieron cargar los canales",
                    detailMessage = "Sin respuesta de los servidores de transmisión",
                    channelsLoaded = 0,
                    mediaLoaded = localSnapshot.localSeriesCount,
                    isError = true,
                    errorTitle = "Error al cargar canales y contenido",
                    errorMessage = "Los servidores no respondieron y no fue posible confirmar canales en vivo disponibles. Revisa tu conexión a Internet y presiona Reintentar."
                )
            )
            return
        }

        onStateUpdate(
            VexoraStartupUiState(
                progress = 0.93f,
                statusMessage = "Cargando categorías y contenido...",
                detailMessage = "Organizando canales, terror, acción y deportes",
                channelsLoaded = latestChannelsCount,
                mediaLoaded = latestMediaCount
            )
        )

        val categoriesCount = runCatching {
            backend.prepareCategoriesAndContent(context)
        }.getOrDefault(ChannelCategory.entries.size + SeriesGenre.entries.size)

        onStateUpdate(
            VexoraStartupUiState(
                progress = 1.0f,
                statusMessage = "¡VEXORA TV está lista!",
                detailMessage = "$latestChannelsCount canales • $latestMediaCount películas y series",
                channelsLoaded = latestChannelsCount,
                mediaLoaded = latestMediaCount,
                categoriesLoaded = categoriesCount,
                isComplete = true
            )
        )

        delay(450L)
        onReady()
    }
}

private object RealStartupCatalogBackend : StartupCatalogBackend {

    @Volatile
    private var cachedRepo: VexoraRepository? = null

    private fun getRepository(context: Context): VexoraRepository {
        return cachedRepo ?: synchronized(this) {
            cachedRepo ?: VexoraRepository(
                dao = VexoraDatabase.getInstance(context.applicationContext).vexoraDao(),
                cloudSync = null,
                currentUserId = null
            ).also { cachedRepo = it }
        }
    }

    override fun hasInternetConnection(context: Context): Boolean =
        StreamResilienceEngine.hasNetworkConnection(context)

    override suspend fun initializeLocalEngine(context: Context): StartupLocalSnapshot =
        withContext(Dispatchers.IO) {
            val repo = getRepository(context)
            runCatching { repo.customMedia.first() }
            val currentChannels = CatalogDataSource.curatedChannels.size +
                VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.size
            val currentMedia = CatalogDataSource.curatedSeries.size +
                VexoraSessionCatalogStore.archiveSeriesFlow.value.size
            StartupLocalSnapshot(
                localChannelsCount = currentChannels,
                localSeriesCount = currentMedia
            )
        }

    private val connectivityClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        OkHttpClient.Builder()
            .dns(VexoraNetworkTuning.ipv4FirstDns)
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .callTimeout(6, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    override suspend fun checkServerConnectivity(context: Context): Boolean =
        withContext(Dispatchers.IO) {
            if (!hasInternetConnection(context)) return@withContext false
            val probeUrls = listOf(
                CatalogDataSource.PUBLIC_GUATEMALA_M3U_URL,
                CatalogDataSource.PUBLIC_SPORTS_M3U_URL
            )
            probeUrls.any { url ->
                runCatching {
                    val req = Request.Builder()
                        .url(url)
                        .head()
                        .header("User-Agent", "VexoraTV/1.0 Android")
                        .build()
                    connectivityClient.newCall(req).execute().use { resp ->
                        resp.isSuccessful || resp.code in 200..399
                    }
                }.getOrDefault(false)
            }
        }

    private val allFeedBatches: List<List<VexoraRepository.PublicFeedBatchItem>> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        val allFeeds = CatalogDataSource.allPublicIptvFeeds
        val indexFeeds = allFeeds.filter { it.maxChannels >= 10_000 && it.feedKey != "aciptv" }
        val indexSet = indexFeeds.map { it.feedKey }.toSet()
        val standardFeeds = allFeeds.filter { it.feedKey !in indexSet }
        val targetStandardBatches = 9
        val chunkSize = ((standardFeeds.size + targetStandardBatches - 1) / targetStandardBatches).coerceAtLeast(1)
        val chunks = standardFeeds.chunked(chunkSize).toMutableList()
        while (chunks.size < targetStandardBatches) {
            chunks.add(emptyList())
        }
        if (chunks.size > targetStandardBatches) {
            val overflow = chunks.drop(targetStandardBatches).flatten()
            chunks[targetStandardBatches - 1] = chunks[targetStandardBatches - 1] + overflow
            while (chunks.size > targetStandardBatches) {
                chunks.removeAt(chunks.lastIndex)
            }
        }
        chunks.add(indexFeeds)
        chunks
    }

    override suspend fun loadChannelBatch(
        context: Context,
        batchIndex: Int,
        totalBatches: Int
    ): StartupBatchOutcome = withContext(Dispatchers.IO) {
        val repo = getRepository(context)
        val batch = allFeedBatches.getOrNull(batchIndex).orEmpty()
        var success = false
        if (batch.isEmpty()) {
            success = VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.isNotEmpty()
        } else {
            val allAlreadyDone = batch.all { it.feedKey in VexoraSessionCatalogStore.loadedFeedKeys }
            if (allAlreadyDone && VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.isNotEmpty()) {
                success = true
            } else {
                val preloadCap = if (StreamResilienceEngine.isLowRamDevice(context)) 3_500 else 8_000
                val added = runCatching {
                    repo.loadPublicChannelFeedsBatch(batch, maxPreloadedTotal = preloadCap)
                }.getOrDefault(-1)
                success = added >= 0 && VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.isNotEmpty()
            }
        }
        val totalChannels = CatalogDataSource.curatedChannels.size +
            VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.size
        StartupBatchOutcome(
            success = success,
            totalChannelsAvailable = totalChannels
        )
    }

    override suspend fun loadMediaGenreStep(
        context: Context,
        stepIndex: Int,
        totalSteps: Int
    ): StartupMediaOutcome = withContext(Dispatchers.IO) {
        val repo = getRepository(context)
        val coreGenres = listOf(
            SeriesGenre.HORROR,
            SeriesGenre.ACTION,
            SeriesGenre.MOVIES,
            SeriesGenre.THRILLER
        )
        val targetGenre = coreGenres.getOrNull(stepIndex) ?: SeriesGenre.MOVIES
        val result = repo.loadArchiveSeriesPage(page = 1, genre = targetGenre, rows = 30)
        val totalMedia = CatalogDataSource.curatedSeries.size +
            VexoraSessionCatalogStore.archiveSeriesFlow.value.size
        StartupMediaOutcome(
            success = result.isSuccess,
            totalMediaAvailable = totalMedia
        )
    }

    override suspend fun prepareCategoriesAndContent(context: Context): Int =
        withContext(Dispatchers.Default) {
            val repo = getRepository(context)
            val snapshot = repo.getCurrentChannelsSnapshot()
            VexoraSessionCatalogStore.precomputedChannelRailsFlow.value =
                VexoraChannelIndex.computeChannelRails(snapshot)

            if (VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.isNotEmpty()) {
                VexoraSessionCatalogStore.tier1ChannelsLoaded.value = true
                VexoraSessionCatalogStore.allPublicChannelsLoaded.value = true
            }
            if (VexoraSessionCatalogStore.archiveSeriesFlow.value.isNotEmpty()) {
                VexoraSessionCatalogStore.archiveCoreLoaded.value = true
            }
            ChannelCategory.entries.size + SeriesGenre.entries.size
        }
}
