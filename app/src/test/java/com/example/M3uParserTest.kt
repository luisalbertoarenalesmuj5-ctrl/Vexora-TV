package com.example

import com.example.data.CatalogDataSource
import com.example.data.M3uPlaylistFetcher
import com.example.model.ChannelCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class M3uParserTest {

    @Test
    fun parseM3uContent_extractsChannelsAndCategories() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="dw.es" tvg-logo="https://example.com/dw.png" group-title="News",DW Español
            https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8
            #EXTINF:-1 group-title="Cine",Cine Abierto HD
            https://example.com/cine.m3u8
        """.trimIndent()

        val fetcher = M3uPlaylistFetcher()
        val channels = fetcher.parseM3uContent("test_pl", sampleM3u)

        assertEquals(2, channels.size)
        assertEquals("DW Español", channels[0].name)
        assertEquals(ChannelCategory.NEWS.name, channels[0].categoryName)
        assertEquals("https://example.com/dw.png", channels[0].logoUrl)
        assertEquals("Cine Abierto HD", channels[1].name)
        assertEquals(ChannelCategory.MOVIES.name, channels[1].categoryName)
    }

    @Test
    fun curatedCatalog_hasValidStreamsAndEpisodes() {
        assertTrue(CatalogDataSource.curatedChannels.size >= 10)
        assertTrue(CatalogDataSource.curatedSeries.size >= 60)
        val totalEpisodes = CatalogDataSource.curatedSeries.sumOf { it.episodes.size }
        assertTrue("Expected at least 250 curated episodes/movies, got $totalEpisodes", totalEpisodes >= 250)
        CatalogDataSource.curatedSeries.forEach { series ->
            assertTrue(series.episodes.isNotEmpty())
            assertTrue(series.creator.isNotBlank())
            series.episodes.forEach { ep ->
                assertTrue(ep.streamUrl.startsWith("https://"))
            }
        }
    }

    @Test
    fun voiceLanguageSettings_tracksPerLanguagePreset() {
        val settings = com.example.model.VoiceLanguageSettings(
            selectedLanguage = com.example.model.AudioLanguageOption.SPANISH,
            voiceByLanguage = mapOf(
                "es" to com.example.model.VoicePreset.CINEMA_DEEP,
                "en" to com.example.model.VoicePreset.CLEAR_BRIGHT
            )
        )
        assertEquals(
            com.example.model.VoicePreset.CINEMA_DEEP,
            settings.activeVoicePreset(com.example.model.AudioLanguageOption.SPANISH)
        )
        assertEquals(
            com.example.model.VoicePreset.CLEAR_BRIGHT,
            settings.activeVoicePreset(com.example.model.AudioLanguageOption.ENGLISH)
        )
        assertEquals(
            com.example.model.VoicePreset.ORIGINAL,
            settings.activeVoicePreset(com.example.model.AudioLanguageOption.FRENCH)
        )
    }

    @Test
    fun curatedCatalog_mapsCountriesToChannelsAndSeries() {
        val channelCountries = CatalogDataSource.curatedChannels.map { it.countryCode }.toSet()
        assertTrue(channelCountries.contains("es"))
        assertTrue(channelCountries.contains("mx"))
        assertTrue(channelCountries.contains("ar"))
        assertTrue(channelCountries.contains("us"))
        assertTrue(channelCountries.contains("de"))

        val seriesCountries = CatalogDataSource.curatedSeries.map { it.countryCode }.toSet()
        assertTrue(seriesCountries.contains("es"))
        assertTrue(seriesCountries.contains("mx"))
        assertTrue(seriesCountries.contains("uk"))
        assertTrue(seriesCountries.contains("de"))
        assertTrue(seriesCountries.contains("us"))
        assertTrue(
            "Expected at least 35 curated channels, got ${CatalogDataSource.curatedChannels.size}",
            CatalogDataSource.curatedChannels.size >= 35
        )
    }

    @Test
    fun parseM3uContent_skipsGeoBlockedAndInfersCountry() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="Blocked.es@SD" group-title="General",Canal Bloqueado [Geo-blocked]
            https://example.com/blocked.m3u8
            #EXTINF:-1 tvg-id="Abierto.mx@SD" group-title="Movies",Canal Abierto México [Not 24/7]
            https://example.com/mexico.m3u8
            #EXTINF:-1 tvg-id="AbiertoDup.mx@SD" group-title="Movies",Duplicado
            https://example.com/mexico.m3u8
        """.trimIndent()

        val fetcher = M3uPlaylistFetcher()
        val channels = fetcher.parseM3uContent("pub_test", sampleM3u, skipGeoBlocked = true)

        assertEquals(1, channels.size)
        assertEquals("Canal Abierto México", channels[0].name)
        assertEquals("México", channels[0].country)
    }

    @Test
    fun parseM3uContent_prioritizesSportsChannelsForIptvOrg() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 group-title="News",Canal Noticias Global
            https://example.com/news.m3u8
            #EXTINF:-1 group-title="Entertainment",Entretenimiento 24h
            https://example.com/ent.m3u8
            #EXTINF:-1 tvg-id="RealMadridTV.es@SD" group-title="Sports",Real Madrid TV LaLiga
            https://example.com/rmtv.m3u8
            #EXTINF:-1 group-title="Football",UEFA Champions Highlights
            https://example.com/ucl.m3u8
        """.trimIndent()

        val fetcher = M3uPlaylistFetcher()
        val parsed = fetcher.parseM3uContent(
            playlistId = "iptv_org_index",
            content = sampleM3u,
            maxChannels = 2,
            prioritizeSports = true
        )

        assertEquals(2, parsed.size)
        assertEquals(ChannelCategory.SPORTS.name, parsed[0].categoryName)
        assertEquals(ChannelCategory.SPORTS.name, parsed[1].categoryName)
        assertTrue(parsed.any { it.name.contains("Real Madrid TV") })
        assertEquals("https://iptv-org.github.io/iptv/index.m3u", CatalogDataSource.IPTV_ORG_INDEX_M3U_URL)
    }

    @Test
    fun curatedCatalog_coversAllRequestedFootballLeagues() {
        val channelCountries = CatalogDataSource.curatedChannels.map { it.countryCode }.toSet()
        listOf("es", "uk", "de", "it", "fr", "mx").forEach { code ->
            assertTrue("Expected curated football/TV channel for $code", channelCountries.contains(code))
        }
        val sportsText = CatalogDataSource.curatedChannels
            .filter { it.category == ChannelCategory.SPORTS || it.category == ChannelCategory.SPANISH_LEAGUE }
            .joinToString(" ") { "${it.name} ${it.currentProgram}".lowercase() }

        listOf("laliga", "champions", "premier", "bundesliga", "serie a", "ligue 1", "liga mx").forEach { league ->
            assertTrue("Expected curated coverage for $league", sportsText.contains(league))
        }
    }
}
