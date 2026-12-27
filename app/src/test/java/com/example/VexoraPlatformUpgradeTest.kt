package com.example

import com.example.data.AdminBootstrapConfig
import com.example.data.CatalogDataSource
import com.example.data.ChannelBrandBadgeSpec
import com.example.data.ChannelLogoResolver
import com.example.data.EpgAndSportsCatalog
import com.example.data.ParentalPinHasher
import com.example.model.CatalogSortMode
import com.example.model.CatalogYearFilter
import com.example.model.ChannelCategory
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.UserPersonalizationSettings
import com.example.model.WatchProgress
import com.example.model.isCompletedVod
import com.example.model.isMovieCatalogItem
import com.example.model.isSeriesCatalogItem
import com.example.model.progressFraction
import com.example.model.resumablePositionMs
import com.example.model.seasonNumbers
import com.example.ui.VexoraUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VexoraPlatformUpgradeTest {

    @Test
    fun buildEpgForChannel_returnsFourSlotsWithSingleLiveSlotAndBoundedProgress() {
        val sampleChannel = TvChannel(
            id = "ch_test_espn",
            number = "101",
            name = "Deportes Test HD",
            category = ChannelCategory.SPORTS,
            country = "Internacional",
            language = "Español",
            streamUrl = "https://example.com/live.m3u8",
            currentProgram = "Jornada en Directo"
        )
        val slots = EpgAndSportsCatalog.buildEpgForChannel(
            channel = sampleChannel,
            nowMillis = 1_700_000_000_000L
        )
        assertEquals(4, slots.size)
        val liveSlots = slots.filter { it.isLiveNow }
        assertEquals(1, liveSlots.size)
        val liveSlot = liveSlots.first()
        assertEquals("Jornada en Directo", liveSlot.title)
        assertTrue(liveSlot.progressFraction in 0.08f..0.94f)
        assertTrue(slots.all { it.timeRangeLabel.contains(" - ") })
    }

    @Test
    fun tvSeriesExtensions_classifyMoviesSeriesAndSeasonNumbersAccurately() {
        val movie = TvSeries(
            id = "mov_test_film",
            title = "Película Test",
            genre = SeriesGenre.ACTION,
            year = 2025,
            ratingLabel = "13+",
            creator = "Estudio Test",
            synopsis = "Sinopsis de prueba",
            posterResId = R.drawable.vexora_ultra_pro_icon,
            bannerResId = R.drawable.vexora_ultra_pro_icon,
            episodes = listOf(
                Episode(
                    id = "ep_m1",
                    seriesId = "mov_test_film",
                    season = 1,
                    episodeNumber = 1,
                    title = "Película Completa",
                    description = "Largometraje completo",
                    durationLabel = "1h 55m",
                    durationSeconds = 6900L,
                    streamUrl = "https://example.com/movie.mp4"
                )
            )
        )
        val multiSeasonSeries = TvSeries(
            id = "ser_test_multi",
            title = "Serie Multi Temporada",
            genre = SeriesGenre.SCI_FI,
            year = 2026,
            ratingLabel = "16+",
            creator = "Vexora Originals",
            synopsis = "Sinopsis multi temporada",
            posterResId = R.drawable.vexora_ultra_pro_icon,
            bannerResId = R.drawable.vexora_ultra_pro_icon,
            episodes = listOf(
                Episode("ep_s1_1", "ser_test_multi", season = 1, episodeNumber = 1, title = "Ep 1", description = "D1", durationLabel = "45m", durationSeconds = 2700L, streamUrl = "https://example.com/1.mp4"),
                Episode("ep_s2_1", "ser_test_multi", season = 2, episodeNumber = 1, title = "Ep 2", description = "D2", durationLabel = "48m", durationSeconds = 2880L, streamUrl = "https://example.com/2.mp4"),
                Episode("ep_s3_1", "ser_test_multi", season = 3, episodeNumber = 1, title = "Ep 3", description = "D3", durationLabel = "50m", durationSeconds = 3000L, streamUrl = "https://example.com/3.mp4")
            )
        )

        assertTrue(movie.isMovieCatalogItem)
        assertFalse(multiSeasonSeries.isMovieCatalogItem)
        assertTrue(multiSeasonSeries.isSeriesCatalogItem)
        assertEquals(listOf(1, 2, 3), multiSeasonSeries.seasonNumbers)
    }

    @Test
    fun parentalPinHasher_isDeterministicAndDoesNotReturnRawPin() {
        val rawPin = "4829"
        val hash1 = ParentalPinHasher.sha256(rawPin)
        val hash2 = ParentalPinHasher.sha256(" 4829 ")
        assertTrue(hash1.isNotBlank())
        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
        assertNotEquals(rawPin, hash1)
        assertEquals("", ParentalPinHasher.sha256("   "))
    }

    @Test
    fun vexoraUiState_parentalControlHidesHorrorUntilUnlocked() {
        val horrorChannel = CatalogDataSource.curatedChannels.firstOrNull { it.category == ChannelCategory.HORROR }
            ?: TvChannel(
                id = "ch_horror_test",
                number = "666",
                name = "Horror Test",
                category = ChannelCategory.HORROR,
                country = "Internacional",
                language = "Español",
                streamUrl = "https://example.com/horror.m3u8",
                currentProgram = "Cine de Terror"
            )
        val safeChannel = CatalogDataSource.curatedChannels.first { it.category != ChannelCategory.HORROR }

        val horrorSeries = CatalogDataSource.curatedSeries.firstOrNull { it.genre == SeriesGenre.HORROR }
            ?: TvSeries(
                id = "mov_horror_test",
                title = "Terror Test",
                genre = SeriesGenre.HORROR,
                year = 2024,
                ratingLabel = "18+",
                creator = "Archivo Cine",
                synopsis = "Miedo",
                posterResId = R.drawable.vexora_ultra_pro_icon,
                bannerResId = R.drawable.vexora_ultra_pro_icon,
                episodes = emptyList()
            )
        val safeSeries = CatalogDataSource.curatedSeries.first {
            it.genre != SeriesGenre.HORROR && !it.ratingLabel.contains("18+", ignoreCase = true)
        }

        val lockedState = VexoraUiState(
            channels = listOf(horrorChannel, safeChannel),
            series = listOf(horrorSeries, safeSeries),
            personalization = UserPersonalizationSettings(
                parentalControlEnabled = true,
                parentalPinHash = ParentalPinHasher.sha256("1234"),
                parentalSessionUnlocked = false
            )
        )

        assertFalse(lockedState.countryChannels.any { it.id == horrorChannel.id })
        assertTrue(lockedState.countryChannels.any { it.id == safeChannel.id })
        assertFalse(lockedState.countrySeries.any { it.id == horrorSeries.id })
        assertTrue(lockedState.countrySeries.any { it.id == safeSeries.id })

        val unlockedState = lockedState.copy(
            personalization = lockedState.personalization.copy(parentalSessionUnlocked = true)
        )
        assertTrue(unlockedState.countryChannels.any { it.id == horrorChannel.id })
        assertTrue(unlockedState.countrySeries.any { it.id == horrorSeries.id })
    }

    @Test
    fun sportsCatalogBannersAnnouncementsAndAdminBootstrap_arePopulated() {
        assertTrue(EpgAndSportsCatalog.curatedSportsEvents.isNotEmpty())
        assertTrue(EpgAndSportsCatalog.curatedSportsEvents.any { it.isLiveNow })
        assertTrue(EpgAndSportsCatalog.defaultAnnouncements.isNotEmpty())
        assertTrue(EpgAndSportsCatalog.defaultBanners.isNotEmpty())
        assertTrue(AdminBootstrapConfig.isOfficialStudioAdminEmail("mguate764@gmail.com"))
        assertTrue(AdminBootstrapConfig.isOfficialStudioAdminEmail("Luisalbertoarenalesmuj5@gmail.com"))
        assertEquals(2, AdminBootstrapConfig.OFFICIAL_ADMIN_EMAILS.size)
    }

    @Test
    fun catalogYearFilter_matchesAllYearBucketsCorrectly() {
        assertTrue(CatalogYearFilter.ALL.matchesYear(1968))
        assertTrue(CatalogYearFilter.ALL.matchesYear(2026))
        assertTrue(CatalogYearFilter.RECENT_2020_PLUS.matchesYear(2020))
        assertTrue(CatalogYearFilter.RECENT_2020_PLUS.matchesYear(2026))
        assertFalse(CatalogYearFilter.RECENT_2020_PLUS.matchesYear(2019))
        assertTrue(CatalogYearFilter.ERA_2000_2019.matchesYear(2005))
        assertFalse(CatalogYearFilter.ERA_2000_2019.matchesYear(2020))
        assertTrue(CatalogYearFilter.ERA_1980_1999.matchesYear(1994))
        assertFalse(CatalogYearFilter.ERA_1980_1999.matchesYear(1979))
        assertTrue(CatalogYearFilter.CLASSIC_PRE_1980.matchesYear(1968))
        assertFalse(CatalogYearFilter.CLASSIC_PRE_1980.matchesYear(1980))
    }

    @Test
    fun watchProgress_resumeAndCompletionThresholdsWorkAccurately() {
        val channelProgress = WatchProgress(
            itemId = "ch_1",
            itemType = "CHANNEL",
            seriesId = null,
            title = "ESPN HD",
            subtitle = "En vivo",
            streamUrl = "https://example.com/live.m3u8",
            positionMs = 45_000L,
            durationMs = 0L,
            lastWatchedAt = 100L
        )
        assertEquals(0L, channelProgress.resumablePositionMs)
        assertFalse(channelProgress.isCompletedVod)

        val tooShortStart = WatchProgress(
            itemId = "ep_1",
            itemType = "EPISODE",
            seriesId = "ser_1",
            title = "Ep 1",
            subtitle = "Serie",
            streamUrl = "https://example.com/1.mp4",
            positionMs = 2_000L,
            durationMs = 600_000L,
            lastWatchedAt = 200L
        )
        assertEquals(0L, tooShortStart.resumablePositionMs)

        val midStream = tooShortStart.copy(positionMs = 150_000L)
        assertEquals(150_000L, midStream.resumablePositionMs)
        assertFalse(midStream.isCompletedVod)
        assertEquals(0.25f, midStream.progressFraction, 0.001f)

        val finished = tooShortStart.copy(positionMs = 580_000L)
        assertTrue(finished.isCompletedVod)
        assertEquals(0L, finished.resumablePositionMs)
    }

    @Test
    fun channelLogoResolver_cleansTagsAndComputesContrastPlateCorrectly() {
        assertEquals("ESPN Deportes", ChannelLogoResolver.cleanDisplayName("ESPN Deportes (1080p) [Geo-blocked]"))
        assertEquals("Pluto Cine Acción", ChannelLogoResolver.cleanDisplayName("Pluto Cine Acción [HD] (Not 24/7)"))

        val channel = TvChannel(
            id = "ch_test",
            number = "55",
            name = "FloRacing",
            category = ChannelCategory.SPORTS,
            country = "USA",
            language = "Inglés",
            streamUrl = "https://example.com/flo.m3u8",
            currentProgram = "Racing"
        )
        val lightSpec = ChannelBrandBadgeSpec("FLO", "RACING", 0xFF111827, 0xFFEF4444, lightPlateBackground = true)
        assertTrue(
            ChannelLogoResolver.shouldUseDarkLogoPlate(
                channel,
                "https://images.fubo.tv/channel-config-ui/station-logos/on-dark/floracing-white.png",
                lightSpec
            )
        )
        assertFalse(
            ChannelLogoResolver.shouldUseDarkLogoPlate(
                channel,
                "https://upload.wikimedia.org/wikipedia/commons/logo.png",
                lightSpec
            )
        )
    }

    @Test
    fun epgGrid_returnsMoreThanFiveChannelsAndFiltersByQuery() {
        val allSportsChannels = (1..12).map { idx ->
            TvChannel(
                id = "ch_epg_$idx",
                number = "${100 + idx}",
                name = if (idx == 9) "Teledeporte Special" else "Sport Canal $idx",
                category = ChannelCategory.SPORTS,
                country = "España",
                language = "Español",
                streamUrl = "https://example.com/$idx.m3u8",
                currentProgram = "Partido $idx"
            )
        }
        val fullGrid = EpgAndSportsCatalog.buildCategoryEpgGrid(allSportsChannels, query = "", limit = 80, nowMillis = 1_700_000_000_000L)
        assertEquals(12, fullGrid.size)
        assertTrue(fullGrid.all { (_, slots) -> slots.size == 4 })

        val filteredGrid = EpgAndSportsCatalog.buildCategoryEpgGrid(allSportsChannels, query = "Teledeporte", limit = 80, nowMillis = 1_700_000_000_000L)
        assertEquals(1, filteredGrid.size)
        assertEquals("ch_epg_9", filteredGrid.first().first.id)
    }

    @Test
    fun vexoraUiState_separatesMoviesAndSeriesSearchAndContinueWatching() {
        val movie = TvSeries(
            id = "mov_galaxy_run",
            title = "Galaxy Run",
            genre = SeriesGenre.ACTION,
            year = 2024,
            ratingLabel = "PG-13",
            creator = "Cine Studio",
            synopsis = "Misión de acción",
            posterResId = R.drawable.vexora_ultra_pro_icon,
            bannerResId = R.drawable.vexora_ultra_pro_icon,
            episodes = listOf(Episode("ep_mov_1", "mov_galaxy_run", 1, 1, "Completa", "Film", "1h 45m", 6300L, "https://example.com/m.mp4"))
        )
        val series = TvSeries(
            id = "ser_galaxy_chronicles",
            title = "Galaxy Chronicles",
            genre = SeriesGenre.SCI_FI,
            year = 1998,
            ratingLabel = "TV-14",
            creator = "Vexora Series",
            synopsis = "Crónicas espaciales",
            posterResId = R.drawable.vexora_ultra_pro_icon,
            bannerResId = R.drawable.vexora_ultra_pro_icon,
            episodes = listOf(
                Episode("ep_s1", "ser_galaxy_chronicles", 1, 1, "Piloto", "Ep 1", "45m", 2700L, "https://example.com/s1.mp4"),
                Episode("ep_s2", "ser_galaxy_chronicles", 1, 2, "Órbita", "Ep 2", "45m", 2700L, "https://example.com/s2.mp4")
            )
        )
        val vodInProgress = WatchProgress(
            itemId = "ep_s1",
            itemType = "EPISODE",
            seriesId = "ser_galaxy_chronicles",
            title = "Piloto",
            subtitle = "Galaxy Chronicles",
            streamUrl = "https://example.com/s1.mp4",
            positionMs = 120_000L,
            durationMs = 2_700_000L,
            lastWatchedAt = 500L
        )
        val finishedVod = vodInProgress.copy(itemId = "ep_mov_1", seriesId = "mov_galaxy_run", positionMs = 6_200_000L, durationMs = 6_300_000L)

        val state = VexoraUiState(
            series = listOf(movie, series),
            searchQuery = "Galaxy",
            searchYearFilter = CatalogYearFilter.RECENT_2020_PLUS,
            searchSortMode = CatalogSortMode.NEWEST,
            watchHistory = listOf(vodInProgress, finishedVod)
        )

        assertEquals(listOf("mov_galaxy_run"), state.searchMatchingMovies.map { it.id })
        assertTrue(state.searchMatchingSeriesOnly.isEmpty())

        val stateAllYears = state.copy(searchYearFilter = CatalogYearFilter.ALL)
        assertEquals(listOf("mov_galaxy_run"), stateAllYears.searchMatchingMovies.map { it.id })
        assertEquals(listOf("ser_galaxy_chronicles"), stateAllYears.searchMatchingSeriesOnly.map { it.id })

        assertEquals(listOf("ep_s1"), state.continueWatchingVod.map { it.itemId })
    }
}
