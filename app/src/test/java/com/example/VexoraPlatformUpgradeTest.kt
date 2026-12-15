package com.example

import com.example.data.AdminBootstrapConfig
import com.example.data.CatalogDataSource
import com.example.data.EpgAndSportsCatalog
import com.example.data.ParentalPinHasher
import com.example.model.ChannelCategory
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.UserPersonalizationSettings
import com.example.model.isMovieCatalogItem
import com.example.model.isSeriesCatalogItem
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
        assertEquals("arenalesmujluisalberto071@gmail.com", AdminBootstrapConfig.PRIMARY_ADMIN_EMAIL)
    }
}
